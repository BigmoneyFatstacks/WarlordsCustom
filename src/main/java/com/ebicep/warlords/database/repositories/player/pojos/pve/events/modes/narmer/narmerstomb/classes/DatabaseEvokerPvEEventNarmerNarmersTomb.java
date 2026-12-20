package com.ebicep.warlords.database.repositories.player.pojos.pve.events.modes.narmer.narmerstomb.classes;


import com.ebicep.warlords.database.repositories.player.pojos.pve.events.modes.narmer.narmerstomb.PvEEventNarmerNarmersTombStatsWarlordsSpecs;

// This class had to be created in order to add a new class/spec.
public class DatabaseEvokerPvEEventNarmerNarmersTomb implements PvEEventNarmerNarmersTombStatsWarlordsSpecs {

    private DatabaseBasePvEEventNarmerNarmersTomb summoner = new DatabaseBasePvEEventNarmerNarmersTomb();
    private DatabaseBasePvEEventNarmerNarmersTomb illusioner = new DatabaseBasePvEEventNarmerNarmersTomb();
    private DatabaseBasePvEEventNarmerNarmersTomb diviner = new DatabaseBasePvEEventNarmerNarmersTomb();

    public DatabaseEvokerPvEEventNarmerNarmersTomb() {
        super();
    }

    @Override
    public DatabaseBasePvEEventNarmerNarmersTomb[] getSpecs() {
        return new DatabaseBasePvEEventNarmerNarmersTomb[]{summoner, illusioner, diviner};
    }


    public DatabaseBasePvEEventNarmerNarmersTomb getSummoner() {
        return summoner;
    }

    public DatabaseBasePvEEventNarmerNarmersTomb getIllusioner() {
        return illusioner;
    }

    public DatabaseBasePvEEventNarmerNarmersTomb getDiviner() {
        return diviner;
    }

}
