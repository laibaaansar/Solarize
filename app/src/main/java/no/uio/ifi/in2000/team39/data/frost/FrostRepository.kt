package no.uio.ifi.in2000.team39.data.frost

import no.uio.ifi.in2000.team39.model.frost.Observation
import no.uio.ifi.in2000.team39.model.frost.Station
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team39.model.frost.Element
import javax.inject.Inject


class FrostRepository @Inject constructor(
    private val dataSource : FrostDataSource
) {

    // Henter den første station id, kan endres når/om vi skal implementere polygon search
    suspend fun getNearestStationId(lat:Double, lon : Double) : Station {
        return dataSource.getNearestStationIdResponse(lat, lon).data.first()
    }

    suspend fun getWeatherObservation(
        stationId: String,
        elements: List<String>,
        startDate: String,
        endDate: String
    ) : List<Observation> {
        return dataSource.getWeatherObservationsResponse(stationId, elements, startDate, endDate).data
    }

    suspend fun getYearlySolarProduction(
        stationId: String,
        startDate: String,
        endDate: String,
        panelArea: Double,
        panelEfficiency: Double
    ): Double {
        val observations = dataSource.getWeatherObservationsResponse(
            stationId,
            listOf("mean(air_temperature P1M)", "mean(snow_coverage_type P1M)", "mean(cloud_area_fraction P1M)"),
            startDate,
            endDate
        ).data

        val airTemperatures = observations.flatMap { it.observations }
            .filterIsInstance<Element.AirTemperature>()
            .map { it.value }

        val avgSnowCoverage = observations.flatMap { it.observations }
            .filterIsInstance<Element.SnowCoverage>()
            .map { it.value }
            .takeIf { it.isNotEmpty() }
            ?.average() ?: 0.0

        val avgCloudCoverage = observations.flatMap { it.observations }
            .filterIsInstance<Element.CloudAreaFraction>()
            .map { it.value.toDouble()}
            .takeIf { it.isNotEmpty() }
            ?.average() ?: 0.0

        //formel fra chatgpt
        val avgSolarIrradiance = 3.5

        val avgTemp = airTemperatures.takeIf { it.isNotEmpty() }?.average() ?: 10.0 // Anta 10°C hvis ingen data
        // Juster for skydekke og snø
        val cloudFactor = 1 - (avgCloudCoverage / 100) * 0.75 // Skydekke reduserer med opptil 75%
        val snowFactor = 1 - (avgSnowCoverage / 100) * 0.90 // Snødekke reduserer med opptil 90%

        // Antall dager i året
        val daysInYear = 365.0


        val adjustedEfficiency = panelEfficiency * (1 + (-0.004) * (avgTemp - 25))
        val systemLossFactor = 0.86 // Fra PVGIS' loss = 14%

        // Beregn årlig produksjon
        val yearlyProduction = systemLossFactor * avgSolarIrradiance * adjustedEfficiency * panelArea * daysInYear * cloudFactor * snowFactor
        return yearlyProduction
    }


    fun testLogging() {
        CoroutineScope(Dispatchers.IO).launch {
            try {

                val station = getNearestStationId(59.0, 10.0)
                val observations = getYearlySolarProduction(
                    "SN18700",
                    startDate = "2024-01-01",
                    endDate = "2025-01-01",
                    panelArea = 10.0,
                    panelEfficiency = 0.2
                )

                Log.d("FrostRepository", "Observations: $station")
                Log.d("FrostRepository", "Observations: $observations")
            } catch (e: Exception) {
                Log.e("FrostRepository", "Feil ved henting av værdata", e)
                Log.e("FrostRepository", "Feil ved henting av værdata", e)
            }
        }
    }

}

