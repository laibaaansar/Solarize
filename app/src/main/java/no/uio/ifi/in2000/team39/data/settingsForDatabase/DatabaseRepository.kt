package no.uio.ifi.in2000.team39.data.settingsForDatabase

import android.util.Log
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team39.data.frost.FrostRepository
import no.uio.ifi.in2000.team39.data.pvgis.PVGISRepository
import no.uio.ifi.in2000.team39.data.settingsForDatabase.dao.FrostDao
import no.uio.ifi.in2000.team39.data.settingsForDatabase.dao.HomeDao
import no.uio.ifi.in2000.team39.data.settingsForDatabase.dao.PVGISDao
import no.uio.ifi.in2000.team39.model.databaseEntities.*
import no.uio.ifi.in2000.team39.model.pvgis.SolarParams
import javax.inject.Inject

class DatabaseRepository @Inject constructor(
    private val homeDao: HomeDao,
    private val frostDataDao: FrostDao,
    private val pvgisDao: PVGISDao,
    private val frostRepository: FrostRepository,
    private val pvgisRepository: PVGISRepository
) {

    suspend fun saveHome(home: Home) {
        try {
            val homeId = homeDao.insertHome(home)

            coroutineScope {
                launch { savePVGISDataForHome(home, homeId) }
                launch { saveFrostDataForHome(home, homeId) }
            }

        } catch (e: Exception) {
            Log.e("DatabaseRepository", "Feil ved lagring av bolig og tilhørende data for ${home.latitude}, ${home.longitude}", e)
        }
    }

    private suspend fun savePVGISDataForHome(home: Home, homeId: Long) {
        try {
            val solarParamsForApi = SolarParams(
                lat = home.latitude,
                lon = home.longitude,
                peakPower = 1.0,
                angle = home.roofAngle.toInt(),
                aspect = home.roofDirection.toIntOrNull() ?: 180
            )
            val pvgisResponse = pvgisRepository.getSolarData(solarParamsForApi)
            val outputs = pvgisResponse.outputs
            val roofArea = home.roofAreal

            val pvgisYearlyData = PVGISDataEntity(
                homeId = homeId,
                latitude = home.latitude,
                longitude = home.longitude,
                yearlyProduction = outputs.totals.fixed.E_y * roofArea
            )
            val pvgisYearlyId = pvgisDao.insertPVGISData(pvgisYearlyData)
            Log.d("DatabaseRepository", "PVGIS Yearly ID: $pvgisYearlyId")

            val monthlyApiData = outputs.monthly.fixed
            val monthlyEntities = monthlyApiData.mapNotNull { monthlyEntry ->
                val month = monthlyEntry.month
                val monthlyProductionPerm2 = monthlyEntry.E_m ?: return@mapNotNull null
                PVGISMonthlyDataEntity(
                    homeId = homeId,
                    pvgisDataId = pvgisYearlyId.toInt(),
                    parentLatitude = home.latitude,
                    parentLongitude = home.longitude,
                    month = month,
                    monthlyProduction = monthlyProductionPerm2 * roofArea
                )
            }

            if (monthlyEntities.isNotEmpty()) {
                pvgisDao.insertAllPVGISMonthlyData(monthlyEntities)
            } else {
                Log.w("DatabaseRepository", "Månedlig PVGIS-data manglet for ${home.latitude}, ${home.longitude}")
            }

        } catch (e: Exception) {
            Log.e("DatabaseRepository", "Feil ved henting og lagring av PVGIS-data for ${home.latitude}, ${home.longitude}", e)
        }
    }

    private suspend fun saveFrostDataForHome(home: Home, homeId: Long) {
        try {
            val station = frostRepository.getNearestStationId(home.latitude, home.longitude)
            val frostProduction = frostRepository.getYearlySolarProduction(
                station.id,
                startDate = "2024-01-01",
                endDate = "2025-01-01",
                panelArea = home.roofAreal,
                panelEfficiency = 0.20
            )

            val frostData = FrostDataEntity(
                homeId = homeId,
                latitude = home.latitude,
                longitude = home.longitude,
                avgTemperature = 10.0, // TODO: Få faktiske verdier
                avgSnowCoverage = 30.0, // TODO: Få faktiske verdier
                avgCloudCoverage = 40.0, // TODO: Få faktiske verdier
                yearlyProduction = frostProduction
            )
            frostDataDao.insertFrostData(frostData)

        } catch (e: Exception) {
            Log.w("DatabaseRepository", "Frost API feilet under lagring for ${home.latitude}, ${home.longitude}: ${e.message}")
        }
    }

    suspend fun saveFrostData(frostData: FrostDataEntity) {
        frostDataDao.insertFrostData(frostData)
    }

    suspend fun savePVGISYearlyData(pvgisData: PVGISDataEntity) {
        pvgisDao.insertPVGISData(pvgisData)
    }

    suspend fun getAllHomes(): List<Home> {
        return homeDao.getAllHomes()
    }

    suspend fun getHome(lat: Double, lon: Double): Home? {
        return homeDao.getHome(lat, lon)
    }

    suspend fun getFrostData(lat: Double, lon: Double): FrostDataEntity? {
        return frostDataDao.getFrostData(lat, lon)
    }

    suspend fun getPVGISYearlyData(lat: Double, lon: Double): PVGISDataEntity? {
        return pvgisDao.getPVGISData(lat, lon)
    }

    suspend fun getMonthlyPVGISData(lat: Double, lon: Double): List<PVGISMonthlyDataEntity> {
        return pvgisDao.getMonthlyPVGISDataForCoordinates(lat, lon)
    }

    suspend fun deleteHome(home: Home) {
        homeDao.deleteHome(home)
        // På grunn av onDelete = ForeignKey.CASCADE i Entity-klassene,
        // vil tilhørende PVGIS- og frostdata automatisk bli slettet.
        Log.i("DatabaseRepository", "Bolig med ID ${home.id} slettet.")
    }

    suspend fun deleteHomeById(homeId: Int) {
        homeDao.deleteHomeById(homeId)
        // Samme som over, kaskadesletting håndteres av Room.
        Log.i("DatabaseRepository", "Bolig med ID $homeId slettet.")
    }
}