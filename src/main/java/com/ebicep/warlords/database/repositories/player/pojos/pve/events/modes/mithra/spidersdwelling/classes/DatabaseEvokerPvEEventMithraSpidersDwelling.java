package com.ebicep.warlords.database.repositories.player.pojos.pve.events.modes.mithra.spidersdwelling.classes;


import com.ebicep.warlords.database.repositories.player.pojos.pve.events.modes.mithra.spidersdwelling.PvEEventMithraSpidersDwellingStatsWarlordsSpecs;

// This class had to be created in order to add a new class/spec.
public class DatabaseEvokerPvEEventMithraSpidersDwelling implements PvEEventMithraSpidersDwellingStatsWarlordsSpecs {

    private DatabaseBasePvEEventMithraSpidersDwelling summoner = new DatabaseBasePvEEventMithraSpidersDwelling();
    private DatabaseBasePvEEventMithraSpidersDwelling illusioner = new DatabaseBasePvEEventMithraSpidersDwelling();
    private DatabaseBasePvEEventMithraSpidersDwelling diviner = new DatabaseBasePvEEventMithraSpidersDwelling();

    public DatabaseEvokerPvEEventMithraSpidersDwelling() {
        super();
    }

    @Override
    public DatabaseBasePvEEventMithraSpidersDwelling[] getSpecs() {
        return new DatabaseBasePvEEventMithraSpidersDwelling[]{summoner, illusioner, diviner};
    }


    public DatabaseBasePvEEventMithraSpidersDwelling getSummoner() {
        return summoner;
    }

    public DatabaseBasePvEEventMithraSpidersDwelling getIllusioner() {
        return illusioner;
    }

    public DatabaseBasePvEEventMithraSpidersDwelling getDiviner() {
        return diviner;
    }

}
