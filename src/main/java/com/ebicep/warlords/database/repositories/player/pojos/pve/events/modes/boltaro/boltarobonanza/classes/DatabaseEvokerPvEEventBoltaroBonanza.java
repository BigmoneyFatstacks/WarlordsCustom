
package com.ebicep.warlords.database.repositories.player.pojos.pve.events.modes.boltaro.boltarobonanza.classes;


import com.ebicep.warlords.database.repositories.player.pojos.pve.events.modes.boltaro.boltarobonanza.PvEEventBoltaroBonanzaStatsWarlordsSpecs;

// This class had to be created in order to add a new class/spec.
public class DatabaseEvokerPvEEventBoltaroBonanza implements PvEEventBoltaroBonanzaStatsWarlordsSpecs {

    private DatabaseBasePvEEventBoltaroBonanza summoner = new DatabaseBasePvEEventBoltaroBonanza();
    private DatabaseBasePvEEventBoltaroBonanza illusioner = new DatabaseBasePvEEventBoltaroBonanza();
    private DatabaseBasePvEEventBoltaroBonanza diviner = new DatabaseBasePvEEventBoltaroBonanza();

    public DatabaseEvokerPvEEventBoltaroBonanza() {
        super();
    }

    @Override
    public DatabaseBasePvEEventBoltaroBonanza[] getSpecs() {
        return new DatabaseBasePvEEventBoltaroBonanza[]{summoner, illusioner, diviner};
    }


    public DatabaseBasePvEEventBoltaroBonanza getSummoner() {
        return summoner;
    }

    public DatabaseBasePvEEventBoltaroBonanza getIllusioner() {
        return illusioner;
    }

    public DatabaseBasePvEEventBoltaroBonanza getDiviner() {
        return diviner;
    }

}
