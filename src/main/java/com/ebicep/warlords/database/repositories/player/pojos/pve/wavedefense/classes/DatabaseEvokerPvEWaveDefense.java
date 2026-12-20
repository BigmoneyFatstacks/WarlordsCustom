
package com.ebicep.warlords.database.repositories.player.pojos.pve.wavedefense.classes;

import com.ebicep.warlords.database.repositories.player.pojos.pve.wavedefense.WaveDefenseStatsWarlordsSpecs;

// This class had to be created in order to add a new class/spec.
public class DatabaseEvokerPvEWaveDefense implements WaveDefenseStatsWarlordsSpecs {

    protected DatabaseBasePvEWaveDefense summoner = new DatabaseBasePvEWaveDefense();
    protected DatabaseBasePvEWaveDefense illusioner = new DatabaseBasePvEWaveDefense();
    protected DatabaseBasePvEWaveDefense diviner = new DatabaseBasePvEWaveDefense();

    public DatabaseEvokerPvEWaveDefense() {
        super();
    }

    @Override
    public DatabaseBasePvEWaveDefense[] getSpecs() {
        return new DatabaseBasePvEWaveDefense[]{summoner, illusioner, diviner};
    }

    public DatabaseBasePvEWaveDefense getSummoner() {
        return summoner;
    }

    public DatabaseBasePvEWaveDefense getIllusioner() {
        return illusioner;
    }

    public DatabaseBasePvEWaveDefense getDiviner() {
        return diviner;
    }

}
