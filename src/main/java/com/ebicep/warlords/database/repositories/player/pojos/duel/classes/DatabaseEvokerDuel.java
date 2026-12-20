package com.ebicep.warlords.database.repositories.player.pojos.duel.classes;


import com.ebicep.warlords.database.repositories.player.pojos.duel.DuelStatsWarlordsSpecs;

// This class had to be added in order to add a new class/spec.
public class DatabaseEvokerDuel implements DuelStatsWarlordsSpecs {

    private DatabaseBaseDuel summoner = new DatabaseBaseDuel();
    private DatabaseBaseDuel illusioner = new DatabaseBaseDuel();
    private DatabaseBaseDuel diviner = new DatabaseBaseDuel();

    public DatabaseEvokerDuel() {
        super();
    }

    @Override
    public DatabaseBaseDuel[] getSpecs() {
        return new DatabaseBaseDuel[]{summoner, illusioner, diviner};
    }


    public DatabaseBaseDuel getSummoner() {
        return summoner;
    }

    public DatabaseBaseDuel getIllusioner() {
        return illusioner;
    }

    public DatabaseBaseDuel getDiviner() {
        return diviner;
    }

}
