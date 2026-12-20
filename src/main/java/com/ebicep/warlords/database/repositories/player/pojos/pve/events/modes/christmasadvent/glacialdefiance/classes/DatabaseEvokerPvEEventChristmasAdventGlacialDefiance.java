package com.ebicep.warlords.database.repositories.player.pojos.pve.events.modes.christmasadvent.glacialdefiance.classes;


import com.ebicep.warlords.database.repositories.player.pojos.pve.events.modes.christmasadvent.glacialdefiance.PvEEventChristmasAdventGlacialDefianceStatsWarlordsSpecs;

// This class had to be created in order to add a new class/spec.
public class DatabaseEvokerPvEEventChristmasAdventGlacialDefiance implements PvEEventChristmasAdventGlacialDefianceStatsWarlordsSpecs {

    private DatabaseBasePvEEventChristmasAdventGlacialDefiance summoner = new DatabaseBasePvEEventChristmasAdventGlacialDefiance();
    private DatabaseBasePvEEventChristmasAdventGlacialDefiance illusioner = new DatabaseBasePvEEventChristmasAdventGlacialDefiance();
    private DatabaseBasePvEEventChristmasAdventGlacialDefiance diviner = new DatabaseBasePvEEventChristmasAdventGlacialDefiance();

    public DatabaseEvokerPvEEventChristmasAdventGlacialDefiance() {
        super();
    }

    @Override
    public DatabaseBasePvEEventChristmasAdventGlacialDefiance[] getSpecs() {
        return new DatabaseBasePvEEventChristmasAdventGlacialDefiance[]{summoner, illusioner, diviner};
    }


    public DatabaseBasePvEEventChristmasAdventGlacialDefiance getSummoner() {
        return summoner;
    }

    public DatabaseBasePvEEventChristmasAdventGlacialDefiance getIllusioner() {
        return illusioner;
    }

    public DatabaseBasePvEEventChristmasAdventGlacialDefiance getDiviner() {
        return diviner;
    }

}
