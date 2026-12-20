package com.ebicep.warlords.database.repositories.player.pojos.interception.classes;


import com.ebicep.warlords.database.repositories.player.pojos.interception.InterceptionStatsWarlordsSpecs;

// This class had to be added in order to add a new class/spec.
public class DatabaseEvokerInterception implements InterceptionStatsWarlordsSpecs {

    private DatabaseBaseInterception summoner = new DatabaseBaseInterception();
    private DatabaseBaseInterception illusioner = new DatabaseBaseInterception();
    private DatabaseBaseInterception diviner = new DatabaseBaseInterception();

    public DatabaseEvokerInterception() {
        super();
    }

    @Override
    public DatabaseBaseInterception[] getSpecs() {
        return new DatabaseBaseInterception[]{summoner, illusioner, diviner};
    }


    public DatabaseBaseInterception getSummoner() {
        return summoner;
    }

    public DatabaseBaseInterception getIllusioner() {
        return illusioner;
    }

    public DatabaseBaseInterception getDiviner() {
        return diviner;
    }

}
