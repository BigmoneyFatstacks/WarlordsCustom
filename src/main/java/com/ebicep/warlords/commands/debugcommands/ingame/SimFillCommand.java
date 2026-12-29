package com.ebicep.warlords.commands.debugcommands.ingame;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.*;
import com.ebicep.warlords.game.*;
import com.ebicep.warlords.game.option.SpawnpointOption;
import com.ebicep.warlords.player.general.Specializations;
import com.ebicep.warlords.player.ingame.WarlordsPlayer;
import com.ebicep.warlords.simulacra.game.SimulacraManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.concurrent.ThreadLocalRandom;

@CommandAlias("simfill|fillsim")
@CommandPermission("warlords.game.spawnbot")
public class SimFillCommand extends BaseCommand {

    private static final Specializations[] ELIGIBLE_SPECS = Arrays.stream(Specializations.VALUES)
            .filter(spec -> spec != Specializations.SPIRITGUARD)
            .filter(spec -> spec != Specializations.SUMMONER)
            .filter(spec -> spec != Specializations.ILLUSIONER)
            .filter(spec -> spec != Specializations.DIVINER)
            .toArray(Specializations[]::new);

    @Default
    @Description("Fills both teams with simulacra")
    public void simFill(
            @Conditions("requireGame:withAddon=PRIVATE_GAME") WarlordsPlayer warlordsPlayer
    ) {
        Player player = (Player) warlordsPlayer.getEntity();
        Game game = warlordsPlayer.getGame();

        if (game.getMap() != GameMap.RIFT) {
            player.sendMessage(Component.text("Simfill currently only supports The Rift."));
            return;
        }

        if (GameMode.isPvE(game.getGameMode())) {
            player.sendMessage(Component.text("Simulacra can only be spawned in PvP gamemodes!", NamedTextColor.RED));
            return;
        }

        // CUSTOM GAME prevents the game stats from counting towards statistics, so require that the game be custom
        if(!(game.getAddons().contains(GameAddon.CUSTOM_GAME))) {
            player.sendMessage(Component.text("You can only summon simulacra in custom games", NamedTextColor.RED));
            return;
        }

        int targetPerTeam = game.getMaxPlayers() / 2;

        int blueCount = (int) game.getPlayers().values().stream()
                .filter(Team.BLUE::equals)
                .count();

        int redCount = (int) game.getPlayers().values().stream()
                .filter(Team.RED::equals)
                .count();

        if (blueCount > targetPerTeam || redCount > targetPerTeam) {
            player.sendMessage(Component.text(
                    "Cannot simfill: one or both teams already exceed the team capacity of "
                            + targetPerTeam + ".", NamedTextColor.RED
            ));
            return;
        }

        Location blueSpawn = game.getOption(SpawnpointOption.class).stream()
                .filter(option -> option.getTeam() == Team.BLUE)
                .map(SpawnpointOption::getLocation)
                .findFirst()
                .orElse(null);

        Location redSpawn = game.getOption(SpawnpointOption.class).stream()
                .filter(option -> option.getTeam() == Team.RED)
                .map(SpawnpointOption::getLocation)
                .findFirst()
                .orElse(null);

        if (blueSpawn == null || redSpawn == null) {
            player.sendMessage(Component.text("Couldn't find both spawnpoints", NamedTextColor.RED));
            return;
        }

        int blueToSpawn = targetPerTeam - blueCount;
        int redToSpawn = targetPerTeam - redCount;

        for (int i = 0; i < blueToSpawn; i++) {
            SimulacraManager.spawn(game, Team.BLUE, blueSpawn, randomSpecialization());
        }

        for (int i = 0; i < redToSpawn; i++) {
            SimulacraManager.spawn(game, Team.RED, redSpawn, randomSpecialization());
        }

        // Again, removed from SimulacraManager.spawn(), so needed here after spawning's done
        SimulacraManager.refresh(game);

        player.sendMessage(Component.text(
                "Filled teams! Blue: " + targetPerTeam + " | Red: " + targetPerTeam, NamedTextColor.GREEN
        ));
    }

    private Specializations randomSpecialization() {
        return ELIGIBLE_SPECS[ThreadLocalRandom.current().nextInt(ELIGIBLE_SPECS.length)];
    }
}