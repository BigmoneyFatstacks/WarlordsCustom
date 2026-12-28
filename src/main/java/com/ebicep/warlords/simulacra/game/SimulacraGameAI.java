package com.ebicep.warlords.simulacra.game;

import com.ebicep.warlords.Warlords;
import com.ebicep.warlords.abilities.internal.AbstractAbility;
import com.ebicep.warlords.events.player.ingame.WarlordsAddVelocityEvent;
import com.ebicep.warlords.game.Game;
import com.ebicep.warlords.game.Team;
import com.ebicep.warlords.game.flags.*;
import com.ebicep.warlords.game.option.Option;
import com.ebicep.warlords.game.option.marker.FlagHolder;
import com.ebicep.warlords.game.option.pvp.MountOption;
import com.ebicep.warlords.player.ingame.WarlordsEntity;
import com.ebicep.warlords.pve.mobs.CustomAttackStrategy;
import com.ebicep.warlords.simulacra.Simulacrum;
import com.ebicep.warlords.util.bukkit.LocationUtils;
import com.ebicep.warlords.util.warlords.GameRunnable;
import net.citizensnpcs.util.NMS;
import net.citizensnpcs.util.PlayerAnimation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec3;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.block.BlockFace;
import org.bukkit.util.Vector;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import wl.Flag;
import wl.Link;

import java.util.*;

/** One warlords-sim Link for the complete Rift match. Runs synchronously on the server thread. */
public final class SimulacraGameAI extends GameRunnable implements Listener {
    private static final String MOVEMENT_SOURCE = "SimulacraGameAI";
    private static final int KNOCKBACK_GRACE_TICKS = 4;

    private final Game game;
    private final Location origin;
    private final List<WarlordsEntity> playersById;
    private final Map<UUID, Integer> idByUuid;
    private final Map<Integer, Simulacrum> botsById;
    private final Set<UUID> botUuids;
    private final Link link;
    private final Map<UUID, Integer> knockbackUntil = new HashMap<>();
    private final Set<UUID> failed = new HashSet<>();
    private final Map<UUID, Vector> riding = new HashMap<>();   // how fast each bot's horse is going
    private int tick;
    private boolean stopped;

    SimulacraGameAI(Game game) {
        super(game);
        this.game = game;
        this.origin = game.getLocations().getBaseLocation().clone();

        List<WarlordsEntity> red = new ArrayList<>();
        List<WarlordsEntity> blue = new ArrayList<>();
        for (Map.Entry<UUID, Team> entry : game.getPlayers().entrySet()) {
            Team team = entry.getValue();
            if (team != Team.RED && team != Team.BLUE) {
                continue;
            }
            WarlordsEntity entity = Warlords.getPlayer(entry.getKey());
            if (entity == null) {
                // A disconnected player can remain in Game#getPlayers briefly during quit cleanup.
                continue;
            }
            if (entity.getSpecClass() == null) {
                throw new IllegalStateException("Player " + entity.getName() + " has no specialization");
            }
            (team == Team.RED ? red : blue).add(entity);
        }

        Comparator<WarlordsEntity> byUuid = Comparator.comparing(entity -> entity.getUuid().toString());
        red.sort(byUuid);
        blue.sort(byUuid);
        if (red.isEmpty() || blue.isEmpty()) {
            throw new IllegalStateException("Both red and blue teams need at least one player");
        }

        this.playersById = new ArrayList<>(red.size() + blue.size());
        this.playersById.addAll(red);
        this.playersById.addAll(blue);
        this.idByUuid = new HashMap<>();
        this.botsById = new HashMap<>();
        this.botUuids = new HashSet<>();

        int[] redSpecs = specs(red);
        int[] blueSpecs = specs(blue);
        for (int id = 0; id < playersById.size(); id++) {
            WarlordsEntity entity = playersById.get(id);
            idByUuid.put(entity.getUuid(), id);
            if (entity instanceof Simulacrum simulacrum && SimulacraManager.isBot(simulacrum)) {
                botsById.put(id, simulacrum);
                botUuids.add(entity.getUuid());
            }
        }

        long seed = game.getGameId().getMostSignificantBits() ^ game.getGameId().getLeastSignificantBits();
        // -1 for a person on a spec the bots have no rules for: Link treats him as a plain fighter
        this.link = new Link(seed, redSpecs, blueSpecs);

        Bukkit.getPluginManager().registerEvents(this, Warlords.getInstance());
        runTaskTimer(1, 1);
    }

    private static int[] specs(List<WarlordsEntity> players) {
        int[] result = new int[players.size()];
        for (int i = 0; i < players.size(); i++) {
            String specialization = players.get(i).getSpecClass().name();
            int spec = Link.spec(specialization);
            if (spec < 0 && players.get(i) instanceof Simulacrum) {   // a person may play it
                throw new IllegalStateException("warlords-sim does not recognize specialization " + specialization);
            }
            result[i] = spec;
        }
        return result;
    }

    @Override
    public void run() {
        if (stopped) {
            return;
        }
        if (game.isClosed()) {
            stop();
            return;
        }
        if (!rosterStillMatches()) {
            SimulacraManager.refresh(game);
            return;
        }

        tick++;
        writePlayers();
        writeFlagsAndScore();
        link.tick();

        for (Map.Entry<Integer, Simulacrum> entry : botsById.entrySet()) {
            Simulacrum bot = entry.getValue();
            Entity entity = bot.getEntity();
            if (entity == null || !entity.isValid() || bot.isDead()) {
                continue;
            }
            bot.syncEnergy();
            try {
                apply(bot, link.act(entry.getKey()));
            } catch (RuntimeException exception) { // one bot's error must not stop the others
                if (failed.add(bot.getUuid())) {
                    Warlords.getInstance().getLogger().log(java.util.logging.Level.SEVERE, "Simulacrum " + bot.getName() + " failed (shown once)", exception);
                }
            }
        }
    }

    private boolean rosterStillMatches() {
        Set<UUID> current = new HashSet<>();
        Set<UUID> currentBots = new HashSet<>();
        for (Map.Entry<UUID, Team> entry : game.getPlayers().entrySet()) {
            if (entry.getValue() != Team.RED && entry.getValue() != Team.BLUE) {
                continue;
            }
            WarlordsEntity entity = Warlords.getPlayer(entry.getKey());
            if (entity != null) {
                current.add(entry.getKey());
                if (entity instanceof Simulacrum simulacrum && SimulacraManager.isBot(simulacrum)) {
                    currentBots.add(entry.getKey());
                }
            }
        }
        return current.equals(idByUuid.keySet()) && currentBots.equals(botUuids);
    }

    private void writePlayers() {
        MountOption mounts = null;
        for (Option option : game.getOptions()) {
            if (option instanceof MountOption mountOption) {
                mounts = mountOption;
            }
        }
        for (int id = 0; id < playersById.size(); id++) {
            WarlordsEntity entity = playersById.get(id);
            Entity bukkitEntity = entity.getEntity();
            boolean dead = entity.isDead() || bukkitEntity == null || !bukkitEntity.isValid();
            link.dead(id, dead, entity.getRespawnTickTimer());
            if (dead) {
                continue;
            }
            Location location = entity.getLocation();
            Vector direction = location.getDirection();
            link.seen(
                    id,
                    location.getX() - origin.getX(),
                    location.getY() - origin.getY(),
                    location.getZ() - origin.getZ(),
                    direction.getX(),
                    direction.getZ(),
                    entity.getCurrentHealth(),
                    entity.getMaxHealth(),
                    entity.getCurrentEnergy(),
                    entity.getMaxEnergy(),
                    entity.onHorse()
            );

            if (mounts != null && botsById.containsKey(id)) {
                link.mountCooldown(id, mounts.getMountForPlayer(entity).getCurrentCooldown());
            }

            List<AbstractAbility> abilities = entity.getSpec().getAbilities();
            for (int slot = 0; slot < 5; slot++) {
                double seconds = slot < abilities.size() && abilities.get(slot) != null
                        ? abilities.get(slot).getCurrentCooldown()
                        : 0;
                link.cooldown(id, slot, seconds);
            }
        }
    }

    private void writeFlagsAndScore() {
        boolean redSeen = false;
        boolean blueSeen = false;
        for (FlagHolder holder : game.getMarkers(FlagHolder.class)) {
            int team = holder.getTeam() == Team.RED ? 0 : holder.getTeam() == Team.BLUE ? 1 : -1;
            if (team < 0) {
                continue;
            }
            FlagLocation flagLocation = holder.getFlag();
            int state;
            int carrier = -1;
            int percent = 0;
            if (flagLocation instanceof SpawnFlagLocation spawn) {
                state = Flag.BASE;
                percent = spawn.getFlagMultiplier();
            } else if (flagLocation instanceof PlayerFlagLocation carried) {
                state = Flag.CARRIED;
                carrier = idByUuid.getOrDefault(carried.getPlayer().getUuid(), -1);
                percent = carried.getFlagMultiplier();
            } else if (flagLocation instanceof GroundFlagLocation ground) {
                state = Flag.GROUND;
                percent = ground.getFlagMultiplier();
            } else if (flagLocation instanceof WaitingFlagLocation) {
                state = Flag.WAITING;
            } else {
                continue;
            }

            Location location = flagLocation.getLocation();
            link.flag(team, state, location.getX() - origin.getX(), location.getZ() - origin.getZ(), carrier, percent);
            if (team == 0) redSeen = true;
            else blueSeen = true;
        }
        if (!redSeen || !blueSeen) {
            Warlords.getInstance().getLogger().warning("Simulacra AI could not find both CTF flags for game " + game.getGameId());
        }
        link.score(game.getPoints(Team.RED), game.getPoints(Team.BLUE));
    }

    private void apply(Simulacrum bot, wl.Action action) {
        if (!(bot.getEntity() instanceof Player player) || !player.isValid()) {
            return;
        }

        Vector look = new Vector(action.dx, action.dy, action.dz);
        // target only says whom an ability is meant for. He may run away from him at the same time, so he turns to him just for the click.
        if (action.ability >= 0 && action.target >= 0 && action.target < playersById.size()
                && (action.dy == 0 || playersById.get(action.target).getTeam() == bot.getTeam())) {
            // dy is set when he has aimed a shot at an enemy himself
            WarlordsEntity target = playersById.get(action.target);
            if (target != bot && target.getEntity() != null && target.getEntity().isValid()) {
                Location targetLocation = target.getLocation().add(0, target.getEntity() instanceof org.bukkit.entity.LivingEntity living ? living.getHeight() * 0.65 : 1, 0);
                look = targetLocation.toVector().subtract(player.getEyeLocation().toVector());
            }
        }
        face(player, look);
        applyMovement(bot, player, action, look);

        if (action.ability >= 0 && action.ability <= 4) {
            bot.useAbility(action.ability);
        }
        //&& action.target >= 0 && action.target < playersById.size()
        if (action.melee && action.whiff) {
            //
            PlayerAnimation.ARM_SWING.play(player);
        } else if (action.melee) {
            //attackTarget(bot, playersById.get(action.target));
            attackClosestEnemy(bot, player);
        }
        if (action.interact) {
            // the game only counts a click on the flag he looks at: turn to it for the click, then back
            Location before = player.getLocation();
            FlagLocation flag = flagInReach(bot, player);
            if (flag != null) {
                face(player, flag.getLocation().toVector().add(new Vector(0, 1, 0)).subtract(player.getEyeLocation().toVector()));
            }
            //
            Bukkit.getPluginManager().callEvent(new PlayerInteractEvent(
                    player,
                    Action.LEFT_CLICK_AIR,
                    player.getInventory().getItemInMainHand(),
                    null,
                    BlockFace.SELF,
                    EquipmentSlot.HAND
            ));
            player.setRotation(before.getYaw(), before.getPitch());
        }
        if (action.drop) {
            FlagHolder.dropFlagForPlayer(bot, true, true);
        }
        if (action.dismount && player.isInsideVehicle()) {
            player.leaveVehicle();
        } else if (action.mount && canMount(bot, player)) {
            MountOption.activateMountForPlayer(bot, true);
        }
    }

    /** The same conditions as for a player who clicks with the mount item (MountOption). */
    private static boolean canMount(Simulacrum bot, Player player) {
        Location location = player.getLocation();
        return !player.isInsideVehicle() && bot.getCarriedFlag() == null && LocationUtils.isMountableZone(location) &&
                !LocationUtils.blocksInFrontOfLocation(location) && LocationUtils.getDistance(player, .25) < 2;
    }

    /** A horse is normally moved by its rider's own game. A fake player has none, so the server moves it: the same push and friction as in the simulator, and Minecraft's own collisions. */
    private void ride(Simulacrum bot, Entity vehicle, wl.Action action) {
        net.minecraft.world.entity.Entity horse = CustomAttackStrategy.getHandle(vehicle);
        Vector speed = riding.computeIfAbsent(bot.getUuid(), k -> new Vector());
        double length = Math.max(1, Math.hypot(action.mx, action.mz));
        boolean onGround = horse.onGround();
        double push = wl.Rules.HORSE * wl.Rules.INPUT * (onGround ? 1 : wl.Rules.HORSE_AIR) / length;
        double x = speed.getX() + action.mx * push;
        double z = speed.getZ() + action.mz * push;
        double y = (onGround ? 0 : speed.getY()) - .08;   // always a little down, so that it notices the ground
        Vec3 before = horse.position();
        horse.resetFallDistance();   // no fall damage on a horse
        horse.move(MoverType.SELF, new Vec3(x, y, z));
        horse.resetFallDistance();
        Vec3 moved = horse.position().subtract(before);   // less than wanted when something is in the way
        double drag = onGround ? wl.Rules.GROUND : wl.Rules.AIR;
        speed.setX(moved.x * drag).setZ(moved.z * drag).setY(horse.onGround() ? 0 : y * .98);
        if (Math.hypot(action.mx, action.mz) > .1) {
            vehicle.setRotation((float) Math.toDegrees(Math.atan2(-action.mx, action.mz)), 0);
        }
    }

    /** The nearest flag he can do something with: theirs on its stand or on the ground, his own only on the ground. */
    private FlagLocation flagInReach(Simulacrum bot, Player player) {
        FlagLocation best = null;
        double bestDistance = 5 * 5;
        for (FlagHolder holder : game.getMarkers(FlagHolder.class)) {
            FlagLocation flag = holder.getFlag();
            boolean own = holder.getTeam() == bot.getTeam();
            if (!(flag instanceof GroundFlagLocation) && (own || !(flag instanceof SpawnFlagLocation))) {
                continue;
            }
            if (flag.getLocation().getWorld() != player.getWorld()) {
                continue;
            }
            double distance = flag.getLocation().distanceSquared(player.getEyeLocation());
            if (distance < bestDistance) {
                bestDistance = distance;
                best = flag;
            }
        }
        return best;
    }

    private void applyMovement(Simulacrum bot, Player player, wl.Action action, Vector look) {
        Entity vehicle = player.getVehicle();
        if (MountOption.isMount(vehicle)) {
            ride(bot, vehicle, action);
            return;
        }
        riding.remove(bot.getUuid());
        if (tick < knockbackUntil.getOrDefault(bot.getUuid(), -1)) {
            return;
        }
        Vector input = new Vector(action.mx, 0, action.mz);
        double length = input.length();
        if (length < 1.0E-6 && !action.jump) {
            return;
        }
        if (length > 1) {
            input.multiply(1 / length);
            length = 1;
        }

        Vector velocity = player.getVelocity();
        boolean onGround = player.isOnGround();
        Vector horizontalLook = new Vector(look.getX(), 0, look.getZ());
        if (horizontalLook.lengthSquared() > 1.0E-6) {
            horizontalLook.normalize();
        }
        boolean sprinting = !bot.onHorse() && length > .8 &&
                (input.getX() * horizontalLook.getX() + input.getZ() * horizontalLook.getZ()) / Math.max(length, 1.0E-6) > .64;

        if (onGround) {
            double walkSpeed = bot.getSpeed().getLastValue();
            if (walkSpeed <= 0) {
                walkSpeed = .2825; // .25 base Warlords walk speed with the standard +13% modifier.
            }
            double push = walkSpeed / 2.0 * (sprinting ? 1.3 : 1.0) * .98;
            velocity.setX(velocity.getX() + input.getX() * push);
            velocity.setZ(velocity.getZ() + input.getZ() * push);
        } else {
            double push = (sprinting ? .026 : .02) * .98;
            velocity.setX(velocity.getX() + input.getX() * push);
            velocity.setZ(velocity.getZ() + input.getZ() * push);
        }

        if (action.jump && onGround && !bot.onHorse()) {
            velocity.setY(.42);
            if (sprinting) {
                if (horizontalLook.lengthSquared() > 1.0E-6) {
                    Vector jumpPush = horizontalLook.clone().multiply(.2);
                    velocity.setX(velocity.getX() + jumpPush.getX());
                    velocity.setZ(velocity.getZ() + jumpPush.getZ());
                }
            }
        }
        bot.setVelocity(MOVEMENT_SOURCE, velocity, true);
    }

    private static void face(Player player, Vector direction) {
        if (direction.lengthSquared() < 1.0E-8) {
            return;
        }
        direction.normalize();
        float yaw = (float) Math.toDegrees(Math.atan2(-direction.getX(), direction.getZ()));
        float pitch = (float) -Math.toDegrees(Math.asin(Math.max(-1, Math.min(1, direction.getY()))));
        player.setRotation(yaw, pitch);
    }

    private void attackClosestEnemy(Simulacrum attacker, Player attackerPlayer) {
        WarlordsEntity target = playersById.stream()
                .filter(candidate -> candidate != attacker && candidate.isAlive() && candidate.getTeam() != attacker.getTeam())
                .filter(candidate -> candidate.getEntity() instanceof org.bukkit.entity.LivingEntity living &&
                        living.isValid() && living.getWorld() == attackerPlayer.getWorld() &&
                        living.getLocation().distanceSquared(attackerPlayer.getLocation()) <= 3.3 * 3.3 &&
                        attackerPlayer.hasLineOfSight(living))
                .min(Comparator.comparingDouble(candidate -> candidate.getLocation().distanceSquared(attackerPlayer.getLocation())))
                .orElse(null);
        if (target == null || !(target.getEntity() instanceof org.bukkit.entity.LivingEntity)) {
            return;
        }
        net.minecraft.world.entity.Entity nmsTarget = CustomAttackStrategy.getHandle(target.getEntity());
        if (!(nmsTarget instanceof LivingEntity livingTarget)) {
            return;
        }
        ServerPlayer nmsAttacker = ((CraftPlayer) attackerPlayer).getHandle();
        nmsAttacker.attack(livingTarget);
        PlayerAnimation.ARM_SWING.play(attackerPlayer);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onExternalVelocity(WarlordsAddVelocityEvent event) {
        if (MOVEMENT_SOURCE.equals(event.getFrom())) {
            return;
        }
        WarlordsEntity entity = event.getWarlordsEntity();
        if (entity instanceof Simulacrum simulacrum && botsById.containsValue(simulacrum)) {
            knockbackUntil.put(entity.getUuid(), tick + KNOCKBACK_GRACE_TICKS);
        }
    }

    void stop() {
        if (stopped) {
            return;
        }
        stopped = true;
        HandlerList.unregisterAll(this);
        try {
            cancel();
        } catch (IllegalStateException ignored) {
            // Not scheduled yet.
        }
        SimulacraManager.controllerStopped(game, this);
    }

    private void attackTarget(Simulacrum attacker, WarlordsEntity target) {
        if (target == null || !target.isAlive()) {
            return;
        }

        if (!(attacker.getEntity() instanceof org.bukkit.entity.LivingEntity attackerEntity)) {
            return;
        }

        if (!(target.getEntity() instanceof org.bukkit.entity.LivingEntity targetEntity)) {
            return;
        }

        if (!targetEntity.isValid()
                || targetEntity.getWorld() != attackerEntity.getWorld()
                || attackerEntity.getLocation().distanceSquared(
                targetEntity.getLocation()
        ) > 3.3 * 3.3
                || !attackerEntity.hasLineOfSight(targetEntity)) {
            return;
        }

        NMS.attack(attackerEntity, targetEntity);
    }
}
