package com.ebicep.warlords.simulacra;

import com.ebicep.warlords.Warlords;
import com.ebicep.warlords.game.Game;
import com.ebicep.warlords.player.ingame.WarlordsEntity;
import com.ebicep.warlords.util.warlords.GameRunnable;
import org.bukkit.entity.Entity;

import javax.annotation.Nonnull;
import java.util.Comparator;

public class SimAI extends GameRunnable {
    private final Simulacrum bot;

    public SimAI(@Nonnull Game game, Simulacrum bot) {
        super(game);
        this.bot = bot;
    }

    @Override
    public void run() {
        if(bot.getGame().isClosed()){cancel(); return;}
        if(bot.getEntity()==null || !bot.getEntity().isValid()){cancel(); return;}
        if(!bot.isAlive()){bot.getNpc().getNavigator().cancelNavigation(); return;}

        WarlordsEntity target = bot.getGame().getPlayers().keySet().stream()
                .filter(uuid -> !uuid.equals(bot.getUuid()))
                .map(Warlords::getPlayer)
                .filter(entity -> entity != null && entity.isAlive() && entity.getTeam() != null && entity.getTeam() != bot.getTeam())
                .filter(entity -> entity.getEntity() != null && entity.getEntity().isValid())
                .min(Comparator.comparingDouble(entity -> entity.getLocation().distanceSquared(bot.getLocation())))
                .orElse(null);

        if (target == null) {
            bot.getNpc().getNavigator().cancelNavigation();
            return;
        }

        Entity targetEntity = target.getEntity();
        if (targetEntity != null && targetEntity.isValid()) {
            bot.getNpc().getNavigator().setTarget(targetEntity, true);
        }
    }

}
