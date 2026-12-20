
package com.ebicep.warlords.database.repositories.player.pojos.pve.onslaught.classes;

import com.ebicep.warlords.database.repositories.player.pojos.pve.onslaught.OnslaughtStatsWarlordsSpecs;

// This class had to be created in order to add a new class/spec.
public class DatabaseEvokerPvEOnslaught implements OnslaughtStatsWarlordsSpecs {

    private DatabaseBasePvEOnslaught summoner = new DatabaseBasePvEOnslaught();
    private DatabaseBasePvEOnslaught illusioner = new DatabaseBasePvEOnslaught();
    private DatabaseBasePvEOnslaught diviner = new DatabaseBasePvEOnslaught();

    public DatabaseEvokerPvEOnslaught() {
        super();
    }

    @Override
    public DatabaseBasePvEOnslaught[] getSpecs() {
        return new DatabaseBasePvEOnslaught[]{summoner, illusioner, diviner};
    }

    public DatabaseBasePvEOnslaught getSummoner() {
        return summoner;
    }

    public DatabaseBasePvEOnslaught getIllusioner() {
        return illusioner;
    }

    public DatabaseBasePvEOnslaught getDiviner() {
        return diviner;
    }
}
