package no.uio.ifi.in2000.team39.data.settingsForDatabase.dao

import androidx.room.*
import androidx.room.OnConflictStrategy
import no.uio.ifi.in2000.team39.model.databaseEntities.FrostDataEntity

@Dao
interface FrostDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFrostData(frostData: FrostDataEntity)

    @Query("SELECT * FROM frost_data_table WHERE latitude = :lat AND longitude = :lon")
    suspend fun getFrostData(lat: Double, lon: Double): FrostDataEntity?
}