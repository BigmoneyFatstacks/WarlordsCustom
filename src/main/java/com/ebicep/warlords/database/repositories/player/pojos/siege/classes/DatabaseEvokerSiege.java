package com.ebicep.warlords.database.repositories.player.pojos.siege.classes;


import com.ebicep.warlords.database.repositories.player.pojos.siege.SiegeStatsWarlordsSpecs;

// This class had to be created in order to add a new class/spec.
public class DatabaseEvokerSiege implements SiegeStatsWarlordsSpecs {

    private DatabaseBaseSiege summoner = new DatabaseBaseSiege();
    private DatabaseBaseSiege illusioner = new DatabaseBaseSiege();
    private DatabaseBaseSiege diviner = new DatabaseBaseSiege();

    public DatabaseEvokerSiege() {
        super();
    }

    @Override
    public DatabaseBaseSiege[] getSpecs() {
        return new DatabaseBaseSiege[]{summoner, illusioner, diviner};
    }


    public DatabaseBaseSiege getSummoner() {
        return summoner;
    }

    public DatabaseBaseSiege getIllusioner() {
        return illusioner;
    }

    public DatabaseBaseSiege getDiviner() {
        return diviner;
    }

}
