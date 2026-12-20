
package com.ebicep.warlords.database.repositories.player.pojos.pve.events.modes.gardenofhesperides.tartarus.classes;


import com.ebicep.warlords.database.repositories.player.pojos.pve.events.modes.gardenofhesperides.tartarus.PvEEventGardenOfHesperidesTartarusStatsWarlordsSpecs;

// This class had to be created in order to add a new class/spec.
public class DatabaseEvokerPvEEventGardenOfHesperidesTartarus implements PvEEventGardenOfHesperidesTartarusStatsWarlordsSpecs {

    private DatabaseBasePvEEventGardenOfHesperidesTartarus summoner = new DatabaseBasePvEEventGardenOfHesperidesTartarus();
    private DatabaseBasePvEEventGardenOfHesperidesTartarus illusioner = new DatabaseBasePvEEventGardenOfHesperidesTartarus();
    private DatabaseBasePvEEventGardenOfHesperidesTartarus diviner = new DatabaseBasePvEEventGardenOfHesperidesTartarus();

    public DatabaseEvokerPvEEventGardenOfHesperidesTartarus() {
        super();
    }

    @Override
    public DatabaseBasePvEEventGardenOfHesperidesTartarus[] getSpecs() {
        return new DatabaseBasePvEEventGardenOfHesperidesTartarus[]{summoner, illusioner, diviner};
    }

    public DatabaseBasePvEEventGardenOfHesperidesTartarus getSummoner() {
        return summoner;
    }

    public DatabaseBasePvEEventGardenOfHesperidesTartarus getIllusioner() {
        return illusioner;
    }

    public DatabaseBasePvEEventGardenOfHesperidesTartarus getDiviner() {
        return diviner;
    }

}
