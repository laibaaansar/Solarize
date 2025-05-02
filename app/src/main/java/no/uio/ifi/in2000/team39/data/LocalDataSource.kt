package no.uio.ifi.in2000.team39.data

import androidx.room.*
import androidx.room.OnConflictStrategy

import no.uio.ifi.in2000.team39.model.room.Home
import no.uio.ifi.in2000.team39.model.room.FrostDataEntity
import no.uio.ifi.in2000.team39.model.room.PVGISDataWithMonthlyEntity
import no.uio.ifi.in2000.team39.model.room.PVGISMonthlyDataEntity

//et interface med SQL-spørringer for direkte å hente og lagre objekter
@Dao
interface HomeDao {
    // Home
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHome(home: Home)

    @Query("SELECT * FROM home_table")
    suspend fun getAllHomes(): List<Home>

    //SELECT * WHERE latitude = :lat AND longitude = :lon: Henter en bestemt bolig.
    @Query("SELECT * FROM home_table WHERE latitude = :lat AND longitude = :lon")
    suspend fun getHome(lat: Double, lon: Double): Home?

    // Frost
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFrostData(frostData: FrostDataEntity)

    @Query("SELECT * FROM frost_data_table WHERE latitude = :lat AND longitude = :lon")
    suspend fun getFrostData(lat: Double, lon: Double): FrostDataEntity?

    // PVGIS (Årlig)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPVGISData(pvgisData: PVGISDataWithMonthlyEntity)

    @Query("SELECT * FROM pvgis_data_table WHERE latitude = :lat AND longitude = :lon")
    suspend fun getPVGISData(lat: Double, lon: Double): PVGISDataWithMonthlyEntity?

    // PVGIS (Månedlig)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllPVGISMonthlyData(monthlyData: List<PVGISMonthlyDataEntity>)

    @Query("SELECT * FROM pvgis_monthly_data_table WHERE parentLatitude = :lat AND parentLongitude = :lon")
    suspend fun getMonthlyPVGISDataForCoordinates(lat: Double, lon: Double): List<PVGISMonthlyDataEntity>
}