package com.ebicep.warlords.game.option.damage;

import com.ebicep.warlords.Warlords;
import com.ebicep.warlords.game.Game;
import com.ebicep.warlords.game.option.Option;
import com.ebicep.warlords.player.ingame.WarlordsEntity;
import com.ebicep.warlords.simulacra.Simulacrum;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;

import javax.annotation.Nonnull;

// logging fall damage for simulacra
public abstract class ExternalDamage implements Option {

    @Override
    public void register(@Nonnull Game game) {
        game.registerEvents(new Listener() {

            @EventHandler
            public void onEntityDamage(EntityDamageEvent e) {
                if (e.getCause() != getDamageCause()) {
                    return;
                }
                WarlordsEntity warlordsEntity = Warlords.getPlayer(e.getEntity());
                if (warlordsEntity instanceof Simulacrum) {
                    Warlords.getInstance().getLogger().info(
                            "[Simulacrum Fall Debug] cause=" + e.getCause()
                                    + ", damage=" + e.getDamage()
                                    + ", cancelled=" + e.isCancelled()
                                    + ", fallDistance=" + e.getEntity().getFallDistance()
                                    + ", entity=" + e.getEntity().getType()
                    );
                }
                if (warlordsEntity == null) {
                    return;
                }
                if (warlordsEntity.getGame() != game) {
                    return;
                }
                onDamage(warlordsEntity, e);
            }

        });
    }

    public abstract EntityDamageEvent.DamageCause getDamageCause();

    public abstract void onDamage(@Nonnull WarlordsEntity warlordsEntity, EntityDamageEvent e);
}
