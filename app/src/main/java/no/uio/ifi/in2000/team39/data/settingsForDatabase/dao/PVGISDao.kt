package no.uio.ifi.in2000.team39.data.settingsForDatabase.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import no.uio.ifi.in2000.team39.model.databaseEntities.PVGISDataEntity
import no.uio.ifi.in2000.team39.model.databaseEntities.PVGISMonthlyDataEntity

@Dao
interface PVGISDao {

    // PVGIS (Årlig)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPVGISData(pvgisData: PVGISDataEntity): Long // Returnerer ID

    @Query("SELECT * FROM pvgis_data_table WHERE latitude = :lat AND longitude = :lon")
    suspend fun getPVGISData(lat: Double, lon: Double): PVGISDataEntity?

    // PVGIS (Månedlig)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllPVGISMonthlyData(monthlyData: List<PVGISMonthlyDataEntity>)

    @Query("SELECT * FROM pvgis_monthly_data_table WHERE parentLatitude = :lat AND parentLongitude = :lon")
    suspend fun getMonthlyPVGISDataForCoordinates(lat: Double, lon: Double): List<PVGISMonthlyDataEntity>

    @Query("SELECT * FROM pvgis_monthly_data_table WHERE homeId = :homeId")
    suspend fun getMonthlyPVGISDataFromHomeId(homeId: Int): List<PVGISMonthlyDataEntity>
}