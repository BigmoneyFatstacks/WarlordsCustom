package com.ebicep.warlords.simulacra;

import com.ebicep.warlords.Warlords;
import com.ebicep.warlords.abilities.internal.AbstractAbility;
import com.ebicep.warlords.game.Game;
import com.ebicep.warlords.player.general.AbstractPlayerClass;
import com.ebicep.warlords.player.ingame.WarlordsEntity;
import com.ebicep.warlords.util.warlords.GameRunnable;
import org.bukkit.entity.Entity;

import javax.annotation.Nonnull;
import java.util.Comparator;
import java.util.List;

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

        /* WarlordsEntity target = bot.getGame().getPlayers().keySet().stream()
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
        } */
    }

    //Abilities
    //TODO: Handle Abilities
    private void handleAbilities(WarlordsEntity target) {
        if (target == null || !target.isAlive()) {
            return;
        }

        AbstractPlayerClass spec = bot.getSpec();

        if (spec == null) {
            return;
        }

        List<AbstractAbility> abilities = spec.getAbilities();

        for (int slot = 0; slot < Math.min(5, abilities.size()); slot++) {
            AbstractAbility ability = abilities.get(slot);

            if (ability == null) {
                continue;
            }

            // secondary ability check
            if (ability.hasActiveSecondaryAbilities()) {
                bot.useAbility(slot);
                return;
            }

            // basic ready check
            if (!ability.anyCharges()) {
                continue;
            }

            if (ability.getCurrentCooldown() > 0) {
                continue;
            }

            double energyCost =
                    ability.getEnergyCostValue() * bot.getEnergyModifier();

            if (bot.getCurrentEnergy() < energyCost) {
                continue;
            }

            // replace with ability-specific tactical decisions
            // this only checks whether the ability is ready
        }
    }

}
