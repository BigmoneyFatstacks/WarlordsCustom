
package com.ebicep.warlords.commands.debugcommands.game;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.Description;
import com.ebicep.warlords.Warlords;
import com.ebicep.warlords.commands.debugcommands.ingame.SimCompCommand;
import com.ebicep.warlords.game.Game;
import com.ebicep.warlords.game.GameAddon;
import com.ebicep.warlords.game.GameManager;
import com.ebicep.warlords.game.GameMap;
import com.ebicep.warlords.game.GameMode;
import com.ebicep.warlords.game.Team;
import com.ebicep.warlords.game.option.SpawnpointOption;
import com.ebicep.warlords.game.option.marker.LobbyLocationMarker;
import com.ebicep.warlords.player.general.Specializations;
import com.ebicep.warlords.simulacra.game.SimulacraManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.EnumSet;
import java.util.List;

@CommandAlias("simcompgame|compsimgame|simgame")
@CommandPermission("warlords.game.spawnbot")
public class SImGameCommand extends BaseCommand {

    @Default
    @Description("Creates a bot-only match with a preset Simulacra composition")
    public void simcompBotGame(Player player, int size) {
        if (GameManager.isGameStartingDisabled()) {
            fail(player, "Game creation is currently disabled.");
            return;
        }

        if (size < 6 || size > 14) {
            fail(player, "Team size must be between 6 and 14.");
            return;
        }

        List<Specializations> composition = SimCompCommand.findComposition(
                size,
                EnumSet.noneOf(Specializations.class)
        );

        if (composition == null) {
            fail(player, "Couldn't find a valid composition for a " + size + "v" + size + " match.");
            return;
        }

        player.sendMessage(Component.text(
                "Creating a " + size + "v" + size + " Simulacra match...",
                NamedTextColor.YELLOW
        ));

        Warlords.getGameManager()
                .newEntry(List.of())
                .setMap(GameMap.RIFT)
                .setGameMode(GameMode.CAPTURE_THE_FLAG)
                .setRequestedGameAddons(
                        GameAddon.PRIVATE_GAME,
                        GameAddon.CUSTOM_GAME,
                        GameAddon.SIMULATION
                )
                .setOnResult((result, game) -> {
                    if (result != GameManager.QueueResult.READY_NEW || game == null) {
                        fail(player, "Couldn't create the bot match: " + result);
                        return;
                    }

                    try {
                        SimulacraManager.setPendingLineup(game, size, composition);

                        player.sendMessage(Component.text(
                                "Successfully created a " + size + "v" + size + " Simulacra match!",
                                NamedTextColor.GREEN
                        ));
                    } catch (Exception e) {
                        GameManager.GameHolder holder = Warlords.getGameManager()
                                .getGames()
                                .stream()
                                .filter(h -> h.getGame() == game)
                                .findFirst()
                                .orElse(null);

                        if (holder != null) {
                            holder.forceEndGame();
                        } else {
                            SimulacraManager.removeAll(game);
                            game.close();
                        }

                        fail(player, "Failed to initialize the bot match. The game has been cleaned up.");
                        e.printStackTrace();
                    }
                })
                .queueNow();
    }

    private void spawnComposition(
            Game game,
            int size,
            List<Specializations> composition
    ) {

        LobbyLocationMarker blueSpawn = game.getMarkers(LobbyLocationMarker.class).stream()
                .filter(marker -> marker.matchesTeam(Team.BLUE))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Couldn't find the BLUE base location."));

        LobbyLocationMarker redSpawn = game.getMarkers(LobbyLocationMarker.class).stream()
                .filter(marker -> marker.matchesTeam(Team.RED))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Couldn't find the RED base location."));

        Location redLocation = redSpawn.getLocation().clone();
        Location blueLocation = blueSpawn.getLocation().clone();

        for (Specializations spec : composition) {
            SimulacraManager.spawn(game, Team.RED, redLocation.clone(), spec);
            SimulacraManager.spawn(game, Team.BLUE, blueLocation.clone(), spec);
        }

        // Rebuild the AI once, after both teams have their complete rosters.
        SimulacraManager.refresh(game);
    }

    private void fail(Player player, String message) {
        player.sendMessage(Component.text(message, NamedTextColor.RED));
    }
}
