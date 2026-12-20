
package com.ebicep.warlords.database.repositories.player.pojos.pve.events.modes.libraryarchives.grimoiresgraveyard.classes;

import com.ebicep.warlords.database.repositories.player.pojos.pve.events.modes.libraryarchives.grimoiresgraveyard.PvEEventLibraryArchivesGrimoiresGraveyardStatsWarlordsSpecs;

// This class had to be created in order to add a new class/spec.
public class DatabaseEvokerPvEEventLibraryArchivesGrimoiresGraveyard implements PvEEventLibraryArchivesGrimoiresGraveyardStatsWarlordsSpecs {

    private DatabaseBasePvEEventLibraryArchivesGrimoiresGraveyard summoner = new DatabaseBasePvEEventLibraryArchivesGrimoiresGraveyard();
    private DatabaseBasePvEEventLibraryArchivesGrimoiresGraveyard illusioner = new DatabaseBasePvEEventLibraryArchivesGrimoiresGraveyard();
    private DatabaseBasePvEEventLibraryArchivesGrimoiresGraveyard diviner = new DatabaseBasePvEEventLibraryArchivesGrimoiresGraveyard();

    public DatabaseEvokerPvEEventLibraryArchivesGrimoiresGraveyard() {
        super();
    }

    @Override
    public DatabaseBasePvEEventLibraryArchivesGrimoiresGraveyard[] getSpecs() {
        return new DatabaseBasePvEEventLibraryArchivesGrimoiresGraveyard[]{summoner, illusioner, diviner};
    }

    public DatabaseBasePvEEventLibraryArchivesGrimoiresGraveyard getSummoner() {
        return summoner;
    }

    public DatabaseBasePvEEventLibraryArchivesGrimoiresGraveyard getIllusioner() {
        return illusioner;
    }

    public DatabaseBasePvEEventLibraryArchivesGrimoiresGraveyard getDiviner() {
        return diviner;
    }

}
