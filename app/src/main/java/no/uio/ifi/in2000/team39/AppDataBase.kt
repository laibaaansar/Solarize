package no.uio.ifi.in2000.team39

import androidx.room.Database
import androidx.room.RoomDatabase
import no.uio.ifi.in2000.team39.model.room.Home
import no.uio.ifi.in2000.team39.model.room.FrostDataEntity
import no.uio.ifi.in2000.team39.model.room.PVGISDataEntity
import no.uio.ifi.in2000.team39.data.HomeDao


/**
 * Trengs for å sette opp databasen
 * Appens sentrale Room-database.
 * Denne klassen binder sammen alle @Entity-modeller (Home, FrostData, PVGISData)
 * og deres tilhørende DAO-er (HomeDao).
 */
@Database(   //Definerer at dette er en Room-database

    entities = [Home::class, FrostDataEntity::class, PVGISDataEntity::class], //Alle modellene (tabellene) som skal være i databasen

    version = 1,  //Versjonering av databasen (viktig hvis du senere migrerer)

    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    /**
     * Gir tilgang til DAO-metodene definert i HomeDao.
     */
    abstract fun homeDao(): HomeDao  //Knytter databasen mot DAO-grensesnittet

}
