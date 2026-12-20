
package com.ebicep.warlords.database.repositories.player.pojos.general.classes;

import com.ebicep.warlords.database.repositories.player.pojos.general.DatabaseSpecialization;
import com.ebicep.warlords.player.general.ArmorManager;
import com.ebicep.warlords.player.general.SkillBoosts;

// This class had to be created in order to add a new class/spec.
public class DatabaseEvoker extends DatabaseBaseGeneral {

    private DatabaseSpecialization summoner = new DatabaseSpecialization(SkillBoosts.POISONOUS_HEX);
    private DatabaseSpecialization illusioner = new DatabaseSpecialization(SkillBoosts.FORTIFYING_HEX);
    private DatabaseSpecialization diviner = new DatabaseSpecialization(SkillBoosts.MERCIFUL_HEX);

    public DatabaseEvoker() {
        super(ArmorManager.Helmets.SIMPLE_ARCANIST_HELMET);
    }

    public DatabaseSpecialization[] getSpecs() {
        return new DatabaseSpecialization[]{summoner, illusioner, diviner};
    }

    public DatabaseSpecialization getSummoner() {
        return summoner;
    }

    public DatabaseSpecialization getIllusioner() {
        return illusioner;
    }

    public DatabaseSpecialization getDiviner() {
        return diviner;
    }


}
