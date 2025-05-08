package no.uio.ifi.in2000.team39.data.settingsForDatabase.dao

import androidx.room.*
import androidx.room.OnConflictStrategy
import no.uio.ifi.in2000.team39.model.databaseEntities.FrostDataEntity
import no.uio.ifi.in2000.team39.model.databaseEntities.FrostMonthlyDataEntity



@Dao
interface FrostDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFrostData(frostData: FrostDataEntity) : Long

    @Query("SELECT * FROM frost_data_table WHERE latitude = :lat AND longitude = :lon")
    suspend fun getFrostData(lat: Double, lon: Double): FrostDataEntity?

    // Frost (Månedlig)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllFrostMonthlyData(monthlyData: List<FrostMonthlyDataEntity>)

    @Query("SELECT * FROM frost_monthly_data_table WHERE parentLatitude = :lat AND parentLongitude = :lon")
    suspend fun getMonthlyFrostDataForCoordinates(lat: Double, lon: Double): List<FrostMonthlyDataEntity>

    @Query("SELECT * FROM frost_monthly_data_table WHERE homeId = :homeId")
    suspend fun getMonthlyFrostDataFromHomeId(homeId: Int): List<FrostMonthlyDataEntity>


}