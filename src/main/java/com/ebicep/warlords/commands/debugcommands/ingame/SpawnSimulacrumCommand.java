package com.ebicep.warlords.commands.debugcommands.ingame;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.*;
import com.ebicep.warlords.game.*;
import com.ebicep.warlords.player.general.Specializations;
import com.ebicep.warlords.player.ingame.WarlordsPlayer;
import com.ebicep.warlords.simulacra.game.SimulacraManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;

@CommandAlias("testbot|bot|spawntestbot|spawnbot")
@CommandPermission("warlords.game.spawnbot")
public class SpawnSimulacrumCommand extends BaseCommand {
    //@Subcommand("add")
    @Default
    //@CommandCompletion("@gameteams")
    @Description("Spawns a simulacrum in your custom private game")
    public void spawnBot(
            @Conditions("requireGame:withAddon=PRIVATE_GAME") WarlordsPlayer warlordsPlayer,
            Team team, Specializations specialisation
    ) {
        Player player = (Player) warlordsPlayer.getEntity();
        Game game = warlordsPlayer.getGame();
        GameMap map = game.getMap();

        if (team == null) {
            player.sendMessage(Component.text("Choose RED or BLUE.", NamedTextColor.RED));
            return;
        }

        if(specialisation==null){
            player.sendMessage(Component.text("Invalid Specialization", NamedTextColor.RED));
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

        SimulacraManager.spawn(game, team, player.getLocation(), specialisation);
        SimulacraManager.refresh(game);

        player.sendMessage(Component.text("Spawned a " + specialisation + " on " + team + ".", NamedTextColor.GREEN));
    }
}
