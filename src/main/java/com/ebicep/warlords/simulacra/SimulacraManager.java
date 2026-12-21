package com.ebicep.warlords.simulacra;

import com.ebicep.warlords.game.Game;
import com.ebicep.warlords.game.Team;
import com.ebicep.warlords.player.general.Specializations;
import org.bukkit.Location;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class SimulacraManager {
    private static final Set<Simulacrum> BOTS = Collections.newSetFromMap(new ConcurrentHashMap<>());

    private SimulacraManager() {
    }

    public static Simulacrum spawn(Game game, Team team, Location location, Specializations specialization) {
        Simulacrum bot = Simulacrum.spawn(game, team, location, specialization);
        game.addNPC(bot);
        BOTS.add(bot);
        new SimAI(game, bot).runTaskTimer(1, 20);
        return bot;
    }

    public static boolean remove(Simulacrum bot) {
        return BOTS.remove(bot);
    }

    public static void removeAll(Game game) {
        BOTS.stream().filter(bot -> bot.getGame() == game).toList().forEach(Simulacrum::removeBot);
    }
}
