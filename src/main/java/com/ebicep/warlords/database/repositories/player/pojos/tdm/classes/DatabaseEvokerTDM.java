
package com.ebicep.warlords.database.repositories.player.pojos.tdm.classes;


import com.ebicep.warlords.database.repositories.player.pojos.tdm.TDMStatsWarlordsSpecs;

// This class had to be created in order to add a new class/spec.
public class DatabaseEvokerTDM implements TDMStatsWarlordsSpecs {

    private DatabaseBaseTDM summoner = new DatabaseBaseTDM();
    private DatabaseBaseTDM illusioner = new DatabaseBaseTDM();
    private DatabaseBaseTDM diviner = new DatabaseBaseTDM();

    public DatabaseEvokerTDM() {
        super();
    }

    @Override
    public DatabaseBaseTDM[] getSpecs() {
        return new DatabaseBaseTDM[]{summoner, illusioner, diviner};
    }


    public DatabaseBaseTDM getSummoner() {
        return summoner;
    }

    public DatabaseBaseTDM getIllusioner() {
        return illusioner;
    }

    public DatabaseBaseTDM getDiviner() {
        return diviner;
    }

}
