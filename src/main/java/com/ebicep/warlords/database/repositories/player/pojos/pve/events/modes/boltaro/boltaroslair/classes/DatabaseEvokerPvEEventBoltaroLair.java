
package com.ebicep.warlords.database.repositories.player.pojos.pve.events.modes.boltaro.boltaroslair.classes;

import com.ebicep.warlords.database.repositories.player.pojos.pve.events.modes.boltaro.boltaroslair.PvEEventBoltaroLairStatsWarlordsSpecs;

// This class had to be created in order to add a new class/spec.
public class DatabaseEvokerPvEEventBoltaroLair implements PvEEventBoltaroLairStatsWarlordsSpecs {

    private DatabaseBasePvEEventBoltaroLair summoner = new DatabaseBasePvEEventBoltaroLair();
    private DatabaseBasePvEEventBoltaroLair illusioner = new DatabaseBasePvEEventBoltaroLair();
    private DatabaseBasePvEEventBoltaroLair diviner = new DatabaseBasePvEEventBoltaroLair();

    public DatabaseEvokerPvEEventBoltaroLair() {
        super();
    }

    @Override
    public DatabaseBasePvEEventBoltaroLair[] getSpecs() {
        return new DatabaseBasePvEEventBoltaroLair[]{summoner, illusioner, diviner};
    }

    public DatabaseBasePvEEventBoltaroLair getSummoner() {
        return summoner;
    }

    public DatabaseBasePvEEventBoltaroLair getIllusioner() {
        return illusioner;
    }

    public DatabaseBasePvEEventBoltaroLair getDiviner() {
        return diviner;
    }

}
