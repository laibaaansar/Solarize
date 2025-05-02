package no.uio.ifi.in2000.team39.data.home

import android.util.Log
import no.uio.ifi.in2000.team39.model.room.* // Importer alle room-modeller
import no.uio.ifi.in2000.team39.data.HomeDao
import no.uio.ifi.in2000.team39.data.frost.FrostRepository
import no.uio.ifi.in2000.team39.data.pvgis.PVGISRepository
import no.uio.ifi.in2000.team39.model.pvgis.SolarParams
import javax.inject.Inject

class HomeRepository @Inject constructor(
    private val dao: HomeDao,
    private val frostRepository: FrostRepository,
    private val pvgisRepository: PVGISRepository
) {

    // Lagrer en ny bolig med produksjonsdata (både årlig og månedlig PVGIS)
    suspend fun saveHome(home: Home) {
        try {
            dao.insertHome(home)

            val solarParamsForApi = SolarParams(
                lat = home.latitude,
                lon = home.longitude,
                peakPower = 1.0,
                angle = home.roofAngle.toInt(),
                aspect = home.roofDirection.toIntOrNull() ?: 180
            )
            val pvgisResponse = pvgisRepository.getSolarData(solarParamsForApi)

            val outputs = pvgisResponse.outputs
            val roofArea = home.roofAreal // Hent takarealet


            val yearlyProductionPerm2 = outputs.totals?.fixed?.E_y ?: 0.0
            val storedYearlyProduction = yearlyProductionPerm2 * roofArea

            val pvgisYearlyData = PVGISDataWithMonthlyEntity(
                latitude = home.latitude,
                longitude = home.longitude,
                yearlyProduction = storedYearlyProduction
            )
            dao.insertPVGISData(pvgisYearlyData)

            val monthlyApiData = outputs.monthly?.fixed
            if (monthlyApiData != null) {
                val monthlyEntities = monthlyApiData.mapNotNull { monthlyEntry ->
                    val month = monthlyEntry.month
                    val monthlyProductionPerm2 = monthlyEntry.E_m
                    if (monthlyProductionPerm2 != null) {
                        val storedMonthlyProduction = monthlyProductionPerm2 * roofArea
                        PVGISMonthlyDataEntity(
                            parentLatitude = home.latitude,
                            parentLongitude = home.longitude,
                            month = month,
                            monthlyProduction = storedMonthlyProduction
                        )
                    } else {
                        Log.w("HomeRepository", "Mangler måned eller E_m i månedlig PVGIS-data for ${home.latitude}, ${home.longitude}")
                        null
                    }
                }
                if (monthlyEntities.isNotEmpty()) {
                    dao.insertAllPVGISMonthlyData(monthlyEntities)
                }
            } else {
                Log.w("HomeRepository", "Månedlig PVGIS-data (outputs.monthly.fixed) manglet for ${home.latitude}, ${home.longitude}")
            }

            try {
                val station = frostRepository.getNearestStationId(home.latitude, home.longitude)
                val frostProduction = frostRepository.getYearlySolarProduction(
                    station.id,
                    startDate = "2025-01-01",
                    endDate = "2026-01-01",
                    panelArea = home.roofAreal,
                    panelEfficiency = 0.20
                )

                val frostData = FrostDataEntity(
                    latitude = home.latitude,
                    longitude = home.longitude,
                    avgTemperature = 10.0, // TODO: Få faktiske verdier
                    avgSnowCoverage = 30.0, // TODO: Få faktiske verdier
                    avgCloudCoverage = 40.0, // TODO: Få faktiske verdier
                    yearlyProduction = frostProduction
                )
                dao.insertFrostData(frostData)

            } catch (e: Exception) {
                Log.w("HomeRepository", "Frost API feilet under lagring for ${home.latitude}, ${home.longitude}: ${e.message}")
            }

        } catch (e: Exception) {
            Log.e("HomeRepository", "Feil ved lagring av bolig og produksjonsdata for ${home.latitude}, ${home.longitude}", e)
            // Vurder å kaste exception videre eller håndtere feilen på annen måte
        }
    }


    // Lagrer frost-data knyttet til en bolig
    suspend fun saveFrostData(frostData: FrostDataEntity) {
        dao.insertFrostData(frostData)
    }

    suspend fun savePVGISYearlyData(pvgisData: PVGISDataWithMonthlyEntity) {
        dao.insertPVGISData(pvgisData) // Bruker samme DAO-metode
    }

    // Henter alle boliger
    suspend fun getAllHomes(): List<Home> {
        return dao.getAllHomes()
    }

    // Henter spesifikk bolig basert på koordinater
    suspend fun getHome(lat: Double, lon: Double): Home? {
        return dao.getHome(lat, lon)
    }

    // Henter frostdata for en bolig
    suspend fun getFrostData(lat: Double, lon: Double): FrostDataEntity? {
        return dao.getFrostData(lat, lon)
    }

    suspend fun getPVGISYearlyData(lat: Double, lon: Double): PVGISDataWithMonthlyEntity? {
        // Gjenbruker navnet fra din kode, selv om det er litt forvirrende
        return dao.getPVGISData(lat, lon)
    }

    // Metode for å hente månedlig PVGIS-data for en bolig
    suspend fun getMonthlyPVGISData(lat: Double, lon: Double): List<PVGISMonthlyDataEntity> {
        return dao.getMonthlyPVGISDataForCoordinates(lat, lon)
    }

}