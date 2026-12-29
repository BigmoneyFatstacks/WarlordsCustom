package com.ebicep.warlords.simulacra.game;

import com.ebicep.warlords.Warlords;
import com.ebicep.warlords.game.Game;
import com.ebicep.warlords.game.Team;
import com.ebicep.warlords.game.maps.TheRift;
import com.ebicep.warlords.game.option.SpawnpointOption;
import com.ebicep.warlords.player.general.Specializations;
import com.ebicep.warlords.simulacra.Simulacrum;
import org.bukkit.Location;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public final class SimulacraManager {
    private static final Set<Simulacrum> BOTS = Collections.newSetFromMap(new ConcurrentHashMap<>());
    private static final Map<Game, SimulacraGameAI> CONTROLLERS = new HashMap<>();
    private static final Map<Game, PendingLineup> PENDING =
            new ConcurrentHashMap<>();

    private SimulacraManager() {
    }

    public static Simulacrum spawn(Game game, Team team, Location location, Specializations specialization) {
        Simulacrum bot = Simulacrum.spawn(game, team, location, specialization);
        game.addNPC(bot);
        BOTS.add(bot);
        //refresh(game); < commented out cause its dumb to do here since it rebuilds the network every single time. Now that I have /simcomp I can also just refresh once per batch/game
        return bot;
    }

    static boolean isBot(Simulacrum bot) {
        return BOTS.contains(bot);
    }

    public static boolean remove(Simulacrum bot) {
        return BOTS.remove(bot);
    }

    /** Rebuilds the whole Link because its player IDs and team arrays are fixed at construction. */
    public static void refresh(Game game) {
        SimulacraGameAI old = CONTROLLERS.remove(game);
        if (old != null) {
            old.stop();
        }

        if (game.isClosed() || BOTS.stream().noneMatch(bot -> bot.getGame() == game)) {
            return;
        }

        // warlords-sim's Grid, flags, spawns and navigation are specifically modeled on The Rift.
        // Rift2/3/4 have altered flag positions and/or geometry and must not silently use this model.
        if (!(game.getMap() instanceof TheRift)) {
            Warlords.getInstance().getLogger().warning(
                    "Simulacra AI currently supports The Rift only; not starting AI for " + game.getMap().getMapName()
            );
            return;
        }

        try {
            SimulacraGameAI controller = new SimulacraGameAI(game);
            CONTROLLERS.put(game, controller);
        } catch (IllegalStateException exception) {
            Warlords.getInstance().getLogger().severe("Could not start Simulacra AI: " + exception.getMessage());
        }
    }

    static void controllerStopped(Game game, SimulacraGameAI controller) {
        if (CONTROLLERS.get(game) == controller) {
            CONTROLLERS.remove(game);
        }
    }

    public static void removeAll(Game game) {
        BOTS.stream()
                .filter(bot -> bot.getGame() == game)
                .toList()
                .forEach(Simulacrum::removeBot);
        refresh(game);
    }


    public static void setPendingLineup(
            Game game,
            int size,
            List<Specializations> composition
    ) {
        PENDING.put(game, new PendingLineup(size, List.copyOf(composition)));
    }

    public static void spawnPendingLineup(Game game) {
        PendingLineup pending = PENDING.remove(game);
        if (pending == null) {
            return;
        }

        try {
            spawnLineup(game, pending.size(), pending.lineup());
        } catch (Exception e) {
            removeAll(game);
            throw e;
        }
    }

    private record PendingLineup(
            int size,
            List<Specializations> lineup
    ) {}

    private static void spawnLineup(
            Game game,
            int size,
            List<Specializations> lineup
    ) {
        SpawnpointOption redSpawn = game.getOption(SpawnpointOption.class).stream()
                .filter(option -> option.getTeam() == Team.RED)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Couldn't find the RED spawnpoint."));

        SpawnpointOption blueSpawn = game.getOption(SpawnpointOption.class).stream()
                .filter(option -> option.getTeam() == Team.BLUE)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Couldn't find the BLUE spawnpoint."));

        Location redLocation = redSpawn.getLocation().clone();
        Location blueLocation = blueSpawn.getLocation().clone();

        for (Specializations spec : lineup) {
            spawn(game, Team.RED, redLocation.clone(), spec);
            spawn(game, Team.BLUE, blueLocation.clone(), spec);
        }

        refresh(game);
    }

    public static void clearPendingLineup(Game game) {
        PENDING.remove(game);
    }

}
