package com.ebicep.warlords.simulacra;

import com.ebicep.customentities.npc.NPCManager;
import com.ebicep.warlords.Warlords;
import com.ebicep.warlords.game.Game;
import com.ebicep.warlords.game.Team;
import com.ebicep.warlords.player.general.*;
import com.ebicep.warlords.player.ingame.WarlordsEntityFlag;
import com.ebicep.warlords.player.ingame.WarlordsNPC;
import com.ebicep.warlords.pve.mobs.CustomAttackStrategy;
import com.ebicep.warlords.simulacra.identity.RandomNameGenerator;
import com.ebicep.warlords.simulacra.identity.SkinDB;
import net.citizensnpcs.api.npc.NPC;
import net.citizensnpcs.api.ai.NavigatorParameters;
import net.citizensnpcs.api.trait.trait.Equipment;
import net.citizensnpcs.trait.SkinTrait;
import org.bukkit.Location;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Arrays;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public class Simulacrum extends WarlordsNPC {

    private final String generatedName;

    private Simulacrum(String name, NPC npc, Game game, Team team, Specializations specialization, AbstractPlayerClass playerClass) {
        super(name, npc, game, team, playerClass.getMaxHealth(), 0.4f,
                132, 179, 25, 200,
                null, playerClass, null
        );
        this.specClass = specialization;
        specialization.init(this);
        equipDefaultArmor(npc, team, playerClass);
        setSpawnGrave(true);
        setTakeDamage(true);
        this.generatedName = name;
    }

    public static Simulacrum spawn(Game game, Team team, Location location, Specializations specialization) {
        String name = RandomNameGenerator.generateUnique();
        NPC npc = NPCManager.NPC_REGISTRY.createNPC(EntityType.PLAYER, name);
        npc.setProtected(false);
        npc.data().set(NPC.Metadata.COLLIDABLE, false);
        npc.data().set(NPC.Metadata.NAMEPLATE_VISIBLE, false);
        npc.data().set(NPC.Metadata.KEEP_CHUNK_LOADED, true);
        npc.data().set(NPC.Metadata.RESET_PITCH_ON_TICK, true);
        npc.data().set(NPC.Metadata.REMOVE_FROM_TABLIST, false);
        NavigatorParameters navigatorParameters = npc.getNavigator().getDefaultParameters();
        navigatorParameters.attackStrategy(CustomAttackStrategy.ATTACK_STRATEGY);
        navigatorParameters.attackRange(3)
                .stuckAction(null)
                .updatePathRate(6)
                .distanceMargin(0.5)
                .speedModifier(0.9f)
                .range(100);
        navigatorParameters.straightLineTargetingDistance(100);

        SkinDB.Skin skin = SkinDB.getRandomSkin();
        if(skin!=null){
            SkinTrait s = npc.getOrAddTrait(SkinTrait.class);
            s.setFetchDefaultSkin(false);
            s.setSkinPersistent(skin.name(), skin.signature(), skin.texture());
            Warlords.getInstance().getLogger().info(
                    "Assigned skin " + skin.name()
            );
            Warlords.getInstance().getLogger().info("Skin name: " + s.getSkinName());
            Warlords.getInstance().getLogger().info("Texture present: " + (s.getTexture() != null));
            Warlords.getInstance().getLogger().info("Signature present: " + (s.getSignature() != null));
            Warlords.getInstance().getLogger().info("Default fetch: " + s.fetchDefaultSkin());
        } else {
            Warlords.getInstance().getLogger().info(
                    "No skin assigned for simulacrum " + name
            );
        }

        equipRandomWeapon(npc);
        npc.spawn(location);

        if(npc.getEntity() instanceof LivingEntity le){
            le.setCollidable(false);
        }
        if(npc.getEntity() instanceof Player player){
            player.setCustomNameVisible(false);
        }

        AbstractPlayerClass playerClass = specialization.create(game.getNamespace());
        Simulacrum bot = new Simulacrum(name, npc, game, team, specialization, playerClass);
        bot.updateHealth();
        //bot.setFlag(WarlordsEntityFlag.GAIN_ENERGY, true);
        return bot;
    }

    @Override
    public ItemStack getHead() {
        return null;
    }

    @Override
    protected boolean shouldCleanUpOnDeath() {
        return false;
    }

    public void removeBot() {
        if(!SimulacraManager.remove(this)){return;}
        game.getPlayers().remove(getUuid());
        Warlords.removePlayer(getUuid());
        if(getEntity() instanceof Player player){
            SimulacraTabListener.forget(player.getUniqueId());
        }
        RandomNameGenerator.release(generatedName);
        cleanup();
    }

    private static void equipDefaultArmor(NPC npc, Team team, AbstractPlayerClass playerClass) {
        if (!(npc.getEntity() instanceof Player npcPlayer)) {
            return;
        }

        Classes playerClasses = Classes.getClassFromName(playerClass.getClassName());

        if (playerClasses == null) {
            throw new IllegalStateException(
                    "Unknown class for simulacrum: " + playerClass.getClassName()
            );
        }

        ArmorManager.Helmets helmet = null;

        for (ArmorManager.Helmets candidate : ArmorManager.Helmets.VALUES) {
            if (candidate.classes == playerClasses && candidate.name.startsWith("Simple")) {
                helmet = candidate;
                break;
            }
        }

        if (helmet == null) {
            throw new IllegalStateException(
                    "No default helmet found for " + playerClasses.name
            );
        }

        npcPlayer.getInventory().setArmorContents(
                ArmorManager.getArmor(
                        helmet,
                        ArmorManager.ArmorSets.SIMPLE_CHESTPLATE,
                        team
                )
        );
    }

    private static void equipRandomWeapon(NPC npc) {
        Weapons[] availableWeapons = Arrays.stream(Weapons.VALUES)
                .toArray(Weapons[]::new);

        Weapons selectedWeapon = availableWeapons[
                ThreadLocalRandom.current().nextInt(availableWeapons.length)
                ];

        npc.getOrAddTrait(Equipment.class).set(
                Equipment.EquipmentSlot.HAND,
                selectedWeapon.getItem().clone()
        );
    }

    public void useAbility(int slot) {
        if (!(getEntity() instanceof Player player)) {return;}

        syncEnergy();
        getSpec().onRightClick(this, player, slot, false);
        syncEnergy();
    }

    public void syncEnergy() {
        // if entity not player
        if (!(getEntity() instanceof Player player)) {
            return;
        }

        player.setLevel((int) getCurrentEnergy());
    }

}