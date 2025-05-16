package no.uio.ifi.in2000.team39.data.settingsForDatabase

import android.util.Log
import no.uio.ifi.in2000.team39.data.frost.FrostRepository
import no.uio.ifi.in2000.team39.data.hks.HKSRepository
import no.uio.ifi.in2000.team39.data.pvgis.PVGISRepository
import no.uio.ifi.in2000.team39.data.settingsForDatabase.dao.FrostDao
import no.uio.ifi.in2000.team39.data.settingsForDatabase.dao.HKSDao
import no.uio.ifi.in2000.team39.data.settingsForDatabase.dao.HomeDao
import no.uio.ifi.in2000.team39.data.settingsForDatabase.dao.PVGISDao
import no.uio.ifi.in2000.team39.model.databaseEntities.*
import no.uio.ifi.in2000.team39.model.hks.HKSParams
import no.uio.ifi.in2000.team39.model.hks.PowerPriceArea
import no.uio.ifi.in2000.team39.model.pvgis.SolarParams
import javax.inject.Inject

class DatabaseRepository @Inject constructor(
    private val homeDao: HomeDao,
    private val frostDataDao: FrostDao,
    private val pvgisDao: PVGISDao,
    private val hksDao: HKSDao,
    private val frostRepository: FrostRepository,
    private val pvgisRepository: PVGISRepository,
    private val hksRepository: HKSRepository
) {

    suspend fun saveHome(home: Home) {
        try {
            val homeId = homeDao.insertHome(home)
            savePVGISDataForHome(home, homeId)
            saveFrostDataForHome(home, homeId)
            checkOrFetchPowerPrices(home, 2023)

        } catch (e: Exception) {
            Log.e("DatabaseRepository", "Feil ved lagring av bolig og tilhørende data for ${home.latitude}, ${home.longitude}", e)
        }
    }

    private suspend fun savePVGISDataForHome(home: Home, homeId: Long) {
        try {
            val solarParamsForApi = SolarParams(
                lat = home.latitude,
                lon = home.longitude,
                angle = home.roofAngle.toInt(),
                aspect = home.roofDirection.toIntOrNull() ?: 180
            )
            val pvgisResponse = pvgisRepository.fetchSolarData(solarParamsForApi)
            val outputs = pvgisResponse.outputs
            val roofArea = home.roofAreal

            val pvgisYearlyData = PVGISDataEntity(
                homeId = homeId,
                latitude = home.latitude,
                longitude = home.longitude,
                yearlyProduction = outputs.totals.fixed.yearlyEnergyProduction * roofArea
            )
            val pvgisYearlyId = pvgisDao.insertPVGISData(pvgisYearlyData)
            Log.d("DatabaseRepository", "PVGIS Yearly ID: $pvgisYearlyId")

            val monthlyApiData = outputs.monthly.fixed
            val monthlyEntities = monthlyApiData.mapNotNull { monthlyEntry ->
                val month = monthlyEntry.month
                val monthlyProductionPerm2 = monthlyEntry.monthlyEnergyProduction ?: return@mapNotNull null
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
            val solarParamsForApi = SolarParams(
                lat = home.latitude,
                lon = home.longitude,
                angle = home.roofAngle.toInt(),
                aspect = home.roofDirection.toIntOrNull() ?: 180
            )

            val station = frostRepository.fetchNearestStation(home.latitude, home.longitude)

            val radiationList = pvgisRepository.fetchMonthlyRadiation(solarParamsForApi)
            Log.d("DatabaseRepository", "Verdien av radiationList etter API-kall: $radiationList")

            var weatherData: MutableMap<String, MutableList<Double>> =  mutableMapOf()

            try {
                    weatherData = frostRepository.calculateMonthlyWeatherAverages(
                    station.id,
                    startDate = "2024-01-01",
                    endDate = "2025-01-01"
                )
            }
            catch (e: Exception) {
                Log.e("DatabaseRepository", "Feil ved henting av userdata for ${home.latitude}, ${home.longitude}", e)
            }

            val frostProduction = frostRepository.estimateMonthlySolarEnergy(
                peakPower = 0.4,
                systemLoss = 0.09,
                radiationData = radiationList,
                weatherData = weatherData
            ).map { it * home.roofAreal }

            Log.d("DatabaseRepository", "Verdien av frostProduction etter API-kall: $frostProduction")
            val yearlyProduction = frostProduction.sum()


            val avgTemperature = weatherData["air_temperature"]?.average()?.takeIf { it.isFinite() }
            val avgSnowCoverage = weatherData["snow_coverage_type"]?.average()?.takeIf { it.isFinite() }
            val avgCloudCoverage = weatherData["cloud_area_fraction"]?.average()?.takeIf { it.isFinite() }

            val frostData = FrostDataEntity(
                homeId = homeId,
                latitude = home.latitude,
                longitude = home.longitude,
                avgTemperature = avgTemperature,
                avgSnowCoverage = avgSnowCoverage,
                avgCloudCoverage = avgCloudCoverage,
                yearlyProduction = yearlyProduction
            )
            val frostYearlyId = frostDataDao.insertFrostData(frostData)

            val monthlyEntities = frostProduction.mapIndexed { index, monthlyProduction ->
                val month = index + 1
                FrostMonthlyDataEntity(
                    homeId = homeId,
                    frostDataId = frostYearlyId.toInt(),
                    parentLatitude = home.latitude,
                    parentLongitude = home.longitude,
                    month = month,
                    monthlyProduction = monthlyProduction
                )
            }

            if (monthlyEntities.isNotEmpty()) {
                frostDataDao.insertAllFrostMonthlyData(monthlyEntities)
            } else {
                Log.w("DatabaseRepository", "Månedlig Frost-data manglet for ${home.latitude}, ${home.longitude}")
            }

        } catch (e: Exception) {
            Log.w("DatabaseRepository", "Frost API feilet under lagring for ${home.latitude}, ${home.longitude}: ${e.message}")
        }
    }

    private suspend fun fetchAndInsertPowerPrices(year: Int, area: String) {
        try{
            val hksParams = HKSParams(year = year.toString(), area = area)
            val prices = hksRepository.calculateMonthlyAveragePrices(hksParams)
            val powerPriceAreaEnum = PowerPriceArea.entries.find { it.name == area }

            val monthlyEntities = prices.mapIndexed { index, monthlyProduction ->
                val mvaRate = powerPriceAreaEnum?.mvaRate ?: 1.25
                val month = index + 1
                HKSMonthlyDataEntity(
                    area = area,
                    year = year,
                    month = month,
                    averagePrice = monthlyProduction * mvaRate
                )
            }
            if (monthlyEntities.isNotEmpty()) {
                hksDao.insertAllMonthlyData(monthlyEntities)
            } else {
                Log.w("DatabaseRepository", "Månedlig Strøm-data manglet for $area")
            }
        }
        catch (e: Exception) {
            Log.e("DatabaseRepository", "Feil ved henting av strømpriser", e)
        }
    }

    private suspend fun checkOrFetchPowerPrices(home: Home, year: Int) {
        val powerPriceArea = home.priceArea
        val existingPriceCount = hksDao.getAllMonthlyDataForYear(powerPriceArea, year)
        if (existingPriceCount.count() < 12) {
            Log.i("DatabaseRepository", "Henter strømpriser for $powerPriceArea da data mangler.")
            try {
                fetchAndInsertPowerPrices(year, powerPriceArea)
            } catch (e: Exception) {
                Log.e("DatabaseRepository", "Feil ved henting av strømpriser", e)
            }
        } else {
            Log.i("DatabaseRepository", "Strømpriser for $powerPriceArea finnes allerede.")
        }
    }

    suspend fun saveFrostData(frostData: FrostDataEntity) {
        frostDataDao.insertFrostData(frostData)
    }

    suspend fun savePVGISYearlyData(pvgisData: PVGISDataEntity) {
        pvgisDao.insertPVGISData(pvgisData)
    }

    // Hente home
    suspend fun getAllHomes(): List<Home> {
        return homeDao.getAllHomes()
    }

    suspend fun getHome(lat: Double, lon: Double): Home? {
        return homeDao.getHome(lat, lon)
    }

    // Hente årlig soldata
    suspend fun getFrostData(homeId: Int): FrostDataEntity? {
        return frostDataDao.getFrostData(homeId)
    }

    suspend fun getPVGISYearlyData(homeId: Int): PVGISDataEntity? {
        return pvgisDao.getPVGISData(homeId)
    }


    // Viktigste for grafene

    suspend fun getAllMonthlyHKSData(area: String, year: Int): List<HKSMonthlyDataEntity> {
        try {
            val dataForYear = hksDao.getAllMonthlyDataForYear(area, year)
            if (dataForYear.isNotEmpty()) {
                return dataForYear
            } else {
                try {
                    fetchAndInsertPowerPrices(year, area)
                    return hksDao.getAllMonthlyDataForYear(area, year)
                } catch (ePrevious: Exception) {
                    Log.e("DatabaseRepository", "Feil ved henting av HKS data for $area i ${year - 1}", ePrevious)
                    return emptyList()
                }
            }
        } catch (e: Exception) {
            Log.e("DatabaseRepository", "Feil ved henting av HKS data for $area i $year", e)
            return emptyList()
        }
    }

    suspend fun getAllMonthlyPVGISDataFromHomeID(homeId: Int): List<PVGISMonthlyDataEntity> {

        return pvgisDao.getMonthlyPVGISDataFromHomeId(homeId)
    }

    suspend fun getAllMonthlyFrostDataFromHomeID(homeId: Int): List<FrostMonthlyDataEntity> {

        return frostDataDao.getMonthlyFrostDataFromHomeId(homeId)
    }

    // Hente med koordinater
    suspend fun getAllMonthlyPVGISDataFromCoordinates(lat: Double, lon: Double): List<PVGISMonthlyDataEntity> {
        return pvgisDao.getMonthlyPVGISDataForCoordinates(lat, lon)
    }
    suspend fun getAllMonthlyFrostData(lat: Double, lon: Double): List<FrostMonthlyDataEntity> {
        return frostDataDao.getMonthlyFrostDataForCoordinates(lat, lon)
    }


    //For å slette Home
    suspend fun deleteHome(home: Home) {
        homeDao.deleteHome(home)
        // På grunn av onDelete = ForeignKey.CASCADE i Entity-klassene,
        // vil også alle tilhørende PVGIS- og frostdata automatisk bli slettet.
        Log.i("DatabaseRepository", "Bolig med ID ${home.id} slettet.")
    }

    suspend fun deleteHomeById(homeId: Int) {
        homeDao.deleteHomeById(homeId)
        // Samme som over, sletting håndteres av Room.
        Log.i("DatabaseRepository", "Bolig med ID $homeId slettet.")
    }

    suspend fun deleteAllData() {
        homeDao.deleteAllHomes()
    }
}

