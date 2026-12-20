
package com.ebicep.warlords.database.repositories.player.pojos.pve.events.modes.libraryarchives.forgottencodex.classes;


import com.ebicep.warlords.database.repositories.player.pojos.pve.events.modes.libraryarchives.forgottencodex.PvEEventLibraryArchivesForgottenCodexStatsWarlordsSpecs;

// This class had to be created in order to add a new class/spec.
public class DatabaseEvokerPvEEventLibraryForgottenCodex implements PvEEventLibraryArchivesForgottenCodexStatsWarlordsSpecs {

    private DatabaseBasePvEEventLibraryForgottenCodex summoner = new DatabaseBasePvEEventLibraryForgottenCodex();
    private DatabaseBasePvEEventLibraryForgottenCodex illusioner = new DatabaseBasePvEEventLibraryForgottenCodex();
    private DatabaseBasePvEEventLibraryForgottenCodex diviner = new DatabaseBasePvEEventLibraryForgottenCodex();

    public DatabaseEvokerPvEEventLibraryForgottenCodex() {
        super();
    }

    @Override
    public DatabaseBasePvEEventLibraryForgottenCodex[] getSpecs() {
        return new DatabaseBasePvEEventLibraryForgottenCodex[]{summoner, illusioner, diviner};
    }


    public DatabaseBasePvEEventLibraryForgottenCodex getSummoner() {
        return summoner;
    }

    public DatabaseBasePvEEventLibraryForgottenCodex getIllusioner() {
        return illusioner;
    }

    public DatabaseBasePvEEventLibraryForgottenCodex getDiviner() {
        return diviner;
    }

}
