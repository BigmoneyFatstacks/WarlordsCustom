package com.ebicep.warlords.database.repositories.player.pojos.ctf.classses;


import com.ebicep.warlords.database.repositories.player.pojos.ctf.CTFStatsWarlordsSpecs;

// This class had to be added in order to add a new class/spec.
public class DatabaseEvokerCTF implements CTFStatsWarlordsSpecs {

    private DatabaseBaseCTF summoner = new DatabaseBaseCTF();
    private DatabaseBaseCTF illusioner = new DatabaseBaseCTF();
    private DatabaseBaseCTF diviner = new DatabaseBaseCTF();

    public DatabaseEvokerCTF() {
        super();
    }

    @Override
    public DatabaseBaseCTF[] getSpecs() {
        return new DatabaseBaseCTF[]{summoner, illusioner, diviner};
    }


    public DatabaseBaseCTF getSummoner() {
        return summoner;
    }

    public DatabaseBaseCTF getIllusioner() {
        return illusioner;
    }

    public DatabaseBaseCTF getDiviner() {
        return diviner;
    }

}
