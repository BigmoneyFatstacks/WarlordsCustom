package com.ebicep.warlords.simulacra.brain;

import com.ebicep.warlords.abilities.internal.AbstractAbility;
import com.ebicep.warlords.simulacra.Simulacrum;

public class AbilityAI {
    private final Simulacrum bot;

    public AbilityAI(Simulacrum bot) {this.bot = bot;}

    public void tick() {
        if (!bot.isAlive()) {return;}

        for (AbstractAbility ability : bot.getSpec().getAbilities()) {
            if (ability == null) {
                continue;
            }

            // Ability selection and decision-making
        }

    }


}
