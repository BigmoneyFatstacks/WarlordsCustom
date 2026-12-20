
package com.ebicep.warlords.database.repositories.player.pojos.pve.events.modes.gardenofhesperides.theacropolis.classes;


import com.ebicep.warlords.database.repositories.player.pojos.pve.events.modes.gardenofhesperides.theacropolis.PvEEventGardenOfHesperidesTheAcropolisStatsWarlordsSpecs;

// This class had to be created in order to add a new class/spec.
public class DatabaseEvokerPvEEventGardenOfHesperidesAcropolis implements PvEEventGardenOfHesperidesTheAcropolisStatsWarlordsSpecs {

    private DatabaseBasePvEEventGardenOfHesperidesAcropolis summoner = new DatabaseBasePvEEventGardenOfHesperidesAcropolis();
    private DatabaseBasePvEEventGardenOfHesperidesAcropolis illusioner = new DatabaseBasePvEEventGardenOfHesperidesAcropolis();
    private DatabaseBasePvEEventGardenOfHesperidesAcropolis diviner = new DatabaseBasePvEEventGardenOfHesperidesAcropolis();

    public DatabaseEvokerPvEEventGardenOfHesperidesAcropolis() {
        super();
    }

    @Override
    public DatabaseBasePvEEventGardenOfHesperidesAcropolis[] getSpecs() {
        return new DatabaseBasePvEEventGardenOfHesperidesAcropolis[]{summoner, illusioner, diviner};
    }


    public DatabaseBasePvEEventGardenOfHesperidesAcropolis getSummoner() {
        return summoner;
    }

    public DatabaseBasePvEEventGardenOfHesperidesAcropolis getIllusioner() {
        return illusioner;
    }

    public DatabaseBasePvEEventGardenOfHesperidesAcropolis getDiviner() {
        return diviner;
    }

}
