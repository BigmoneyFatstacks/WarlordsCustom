package com.ebicep.warlords.database.repositories.player.pojos.pve.events.modes.illumina.theborderlineofillusion.classes;


import com.ebicep.warlords.database.repositories.player.pojos.pve.events.modes.illumina.theborderlineofillusion.PvEEventIlluminaTheBorderLineOfIllusionStatsWarlordsSpecs;

// This class had to be created in order to add a new class/spec.
public class DatabaseEvokerPvEEventTheBorderLineOfIllusion implements PvEEventIlluminaTheBorderLineOfIllusionStatsWarlordsSpecs {

    private DatabaseBasePvEEventTheBorderLineOfIllusion summoner = new DatabaseBasePvEEventTheBorderLineOfIllusion();
    private DatabaseBasePvEEventTheBorderLineOfIllusion illusioner = new DatabaseBasePvEEventTheBorderLineOfIllusion();
    private DatabaseBasePvEEventTheBorderLineOfIllusion diviner = new DatabaseBasePvEEventTheBorderLineOfIllusion();

    public DatabaseEvokerPvEEventTheBorderLineOfIllusion() {
        super();
    }

    @Override
    public DatabaseBasePvEEventTheBorderLineOfIllusion[] getSpecs() {
        return new DatabaseBasePvEEventTheBorderLineOfIllusion[]{summoner, illusioner, diviner};
    }


    public DatabaseBasePvEEventTheBorderLineOfIllusion getSummoner() {
        return summoner;
    }

    public DatabaseBasePvEEventTheBorderLineOfIllusion getIllusioner() {
        return illusioner;
    }

    public DatabaseBasePvEEventTheBorderLineOfIllusion getDiviner() {
        return diviner;
    }

}
