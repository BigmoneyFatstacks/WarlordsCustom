package com.ebicep.warlords.commands.debugcommands.ingame;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.*;
import com.ebicep.warlords.Warlords;
import com.ebicep.warlords.game.Game;
import com.ebicep.warlords.game.GameAddon;
import com.ebicep.warlords.game.GameMode;
import com.ebicep.warlords.game.Team;
import com.ebicep.warlords.game.option.SpawnpointOption;
import com.ebicep.warlords.game.maps.TheRift;
import com.ebicep.warlords.game.option.marker.LobbyLocationMarker;
import com.ebicep.warlords.player.general.Specializations;
import com.ebicep.warlords.player.ingame.WarlordsEntity;
import com.ebicep.warlords.player.ingame.WarlordsPlayer;
import com.ebicep.warlords.simulacra.game.SimulacraManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.*;

@CommandAlias("simcomp|compsim")
@CommandPermission("warlords.game.spawnbot")
public class SimCompCommand extends BaseCommand {

    private static final List<Specializations> ALLOWED_SPECS =
            Arrays.stream(Specializations.values())
                    .filter(spec -> spec != Specializations.SPIRITGUARD
                            && spec != Specializations.SUMMONER
                            && spec != Specializations.ILLUSIONER
                            && spec != Specializations.DIVINER)
                    .toList();

    @Default
    @Description("Fills both teams with a preset Simulacra composition")
    public void simcomp(
            @Conditions("requireGame:withAddon=PRIVATE_GAME") WarlordsPlayer warlordsPlayer,
            int size
    ) {
        Player player = (Player) warlordsPlayer.getEntity();
        Game game = warlordsPlayer.getGame();

        if (GameMode.isPvE(game.getGameMode())) {
            player.sendMessage(Component.text("Simulacra can only be spawned in PvP gamemodes!", NamedTextColor.RED));
            return;
        }

        // CUSTOM GAME prevents the game stats from counting towards statistics, so require that the game be custom
        if(!(game.getAddons().contains(GameAddon.CUSTOM_GAME))) {
            player.sendMessage(Component.text("You can only summon simulacra in custom games", NamedTextColor.RED));
            return;
        }

        /*if (size < 6 || size > 14) {
            fail(player, "Team size must be between 6 and 14.");
            return;
        }*/

        if (!(game.getMap() instanceof TheRift)) {
            fail(player, "Simulacra comps are currently only supported on The Rift.");
            return;
        }

        LobbyLocationMarker blueSpawn = game.getMarkers(LobbyLocationMarker.class).stream()
                .filter(marker -> marker.matchesTeam(Team.BLUE))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Couldn't find the BLUE base location."));

        LobbyLocationMarker redSpawn = game.getMarkers(LobbyLocationMarker.class).stream()
                .filter(marker -> marker.matchesTeam(Team.RED))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Couldn't find the RED base location."));

        if (redSpawn == null || blueSpawn == null) {
            fail(player, "Couldn't find both spawnpoints.");
            return;
        }

        Map<Team, Set<Specializations>> existingSpecs = new EnumMap<>(Team.class);
        Map<Team, Integer> teamCounts = new EnumMap<>(Team.class);

        existingSpecs.put(Team.RED, EnumSet.noneOf(Specializations.class));
        existingSpecs.put(Team.BLUE, EnumSet.noneOf(Specializations.class));
        teamCounts.put(Team.RED, 0);
        teamCounts.put(Team.BLUE, 0);

        for (Map.Entry<UUID, Team> entry : game.getPlayers().entrySet()) {
            Team team = entry.getValue();

            if (team != Team.RED && team != Team.BLUE) {
                continue;
            }

            WarlordsEntity entity = Warlords.getPlayer(entry.getKey());
            if (entity == null) {
                fail(player, "Couldn't resolve an existing player on " + team + ".");
                return;
            }

            Specializations spec = entity.getSpecClass();
            if (spec == null) {
                fail(player, entity.getName() + " does not have a specialization assigned.");
                return;
            }

            teamCounts.put(team, teamCounts.get(team) + 1);

            if (!existingSpecs.get(team).add(spec)) {
                fail(player, "Two players on " + team + " have the same specialization: " + spec.name() + ".");
                return;
            }
        }

        for (Team team : List.of(Team.RED, Team.BLUE)) {
            if (teamCounts.get(team) > size) {
                fail(player, team + " already has more than " + size + " players.");
                return;
            }
        }

        Set<Specializations> requiredSpecs = EnumSet.noneOf(Specializations.class);
        requiredSpecs.addAll(existingSpecs.get(Team.RED));
        requiredSpecs.addAll(existingSpecs.get(Team.BLUE));

        List<Specializations> composition = findComposition(size, requiredSpecs);
        if (composition == null) {
            fail(player, "The existing player specializations cannot fit the " + size + "-player preset. "
                    + "Change specs and try again.");
            return;
        }

        // All validation is complete. Fill both teams with the same composition.
        for (Team team : List.of(Team.RED, Team.BLUE)) {
            Location spawnLocation = (team == Team.RED ? redSpawn : blueSpawn)
                    .getLocation()
                    .clone();

            for (Specializations spec : composition) {
                if (!existingSpecs.get(team).contains(spec)) {
                    SimulacraManager.spawn(game, team, spawnLocation.clone(), spec);
                }
            }
        }

        SimulacraManager.refresh(game);

        player.sendMessage(Component.text(
                "Filled both teams in accordance with the " + size + "v" + size + " template.",
                NamedTextColor.GREEN
        ));
    }

    public static List<Specializations> findComposition(
            int size,
            Set<Specializations> requiredSpecs
    ) {
        int[] roleCounts = getRoleCounts(size);

        if (requiredSpecs.size() > size) {
            return null;
        }

        for (Specializations spec : requiredSpecs) {
            if (!ALLOWED_SPECS.contains(spec)) {
                return null;
            }
        }

        return findCompositionRecursive(
                size,
                requiredSpecs,
                roleCounts,
                0,
                new ArrayList<>()
        );
    }

    private static List<Specializations> findCompositionRecursive(
            int size,
            Set<Specializations> requiredSpecs,
            int[] roleCounts,
            int index,
            List<Specializations> selected
    ) {
        if (selected.size() == size) {
            if (!selected.containsAll(requiredSpecs)) {
                return null;
            }

            return isValidComposition(size, selected, roleCounts)
                    ? new ArrayList<>(selected)
                    : null;
        }

        if (index >= ALLOWED_SPECS.size()) {
            return null;
        }

        int remaining = size - selected.size();
        if (ALLOWED_SPECS.size() - index < remaining) {
            return null;
        }

        Specializations current = ALLOWED_SPECS.get(index);

        selected.add(current);
        List<Specializations> result = findCompositionRecursive(
                size, requiredSpecs, roleCounts, index + 1, selected
        );
        selected.remove(selected.size() - 1);

        if (result != null) {
            return result;
        }

        return findCompositionRecursive(
                size, requiredSpecs, roleCounts, index + 1, selected
        );
    }

    private static boolean isValidComposition(
            int size,
            List<Specializations> specs,
            int[] roleCounts
    ) {
        int damage = 0;
        int tank = 0;
        int healer = 0;
        int knockback = 0;

        for (Specializations spec : specs) {
            switch (spec.specType) {
                case DAMAGE -> damage++;
                case TANK -> tank++;
                case HEALER -> healer++;
            }

            knockback += switch (spec) {
                case BERSERKER, REVENANT, EARTHWARDEN -> 3;
                case PYROMANCER, CRUSADER, THUNDERLORD -> 2;
                default -> 0;
            };
        }

        if (damage != roleCounts[0]
                || tank != roleCounts[1]
                || healer != roleCounts[2]) {
            return false;
        }

        // At least one Avenger or Assassin.
        if (!specs.contains(Specializations.AVENGER)
                && !specs.contains(Specializations.ASSASSIN)) {
            return false;
        }

        // For 7- and 8-player teams, never include both.
        if ((size == 7 || size == 8)
                && specs.contains(Specializations.AVENGER)
                && specs.contains(Specializations.ASSASSIN)) {
            return false;
        }

        // Smaller teams need at least one Aquamancer or Luminary.
        if (size <= 9
                && !specs.contains(Specializations.AQUAMANCER)
                && !specs.contains(Specializations.LUMINARY)) {
            return false;
        }

        // Mandatory preset specializations.
        switch (size) {
            case 6 -> {
                if (Collections.disjoint(specs, List.of(
                        Specializations.CRYOMANCER,
                        Specializations.VINDICATOR,
                        Specializations.CRUSADER
                ))) {
                    return false;
                }
            }
            case 7 -> {
                long count = specs.stream()
                        .filter(spec -> spec == Specializations.CRYOMANCER
                                || spec == Specializations.VINDICATOR
                                || spec == Specializations.CRUSADER)
                        .count();

                if (count < 2) {
                    return false;
                }
            }
            case 8, 9 -> {
                if (!specs.contains(Specializations.DEFENDER)) {
                    return false;
                }
            }
            case 10, 11 -> {
                if (!specs.contains(Specializations.DEFENDER)
                        || !specs.contains(Specializations.AQUAMANCER)) {
                    return false;
                }
            }
            case 12 -> {
                if (!specs.contains(Specializations.DEFENDER)
                        || !specs.contains(Specializations.AQUAMANCER)
                        || !specs.contains(Specializations.EARTHWARDEN)) {
                    return false;
                }
            }
            case 13 -> {
                if (!specs.contains(Specializations.DEFENDER)
                        || !specs.contains(Specializations.AQUAMANCER)) {
                    return false;
                }
            }
            case 14 -> {
                if (!specs.contains(Specializations.DEFENDER)
                        || !specs.contains(Specializations.AQUAMANCER)
                        || !specs.contains(Specializations.LUMINARY)) {
                    return false;
                }
            }
        }

        return knockback <= size;
    }

    private static int[] getRoleCounts(int size) {
        return switch (size) {
            case 6 -> new int[]{3, 1, 2};
            case 7 -> new int[]{3, 2, 2};
            case 8 -> new int[]{3, 3, 2};
            case 9 -> new int[]{3, 3, 3};
            case 10 -> new int[]{4, 3, 3};
            case 11 -> new int[]{4, 4, 3};
            case 12 -> new int[]{4, 4, 4};
            case 13 -> new int[]{5, 4, 4};
            case 14 -> new int[]{5, 5, 4};
            default -> throw new IllegalArgumentException("Invalid team size: " + size);
        };
    }

    private static void fail(Player player, String message) {
        player.sendMessage(Component.text(message, NamedTextColor.RED));
    }

}