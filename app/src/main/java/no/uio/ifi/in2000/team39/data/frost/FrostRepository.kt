package no.uio.ifi.in2000.team39.data.frost

import no.uio.ifi.in2000.team39.model.frost.Observation
import no.uio.ifi.in2000.team39.model.frost.Station
import no.uio.ifi.in2000.team39.model.frost.Element
import javax.inject.Inject

class FrostRepository @Inject constructor(
    private val frostDataSource : FrostDataSource
) {
    suspend fun fetchNearestStation(lat: Double, lon: Double): Station =
        frostDataSource.getNearestStationIdResponse(lat, lon).data.first()

    suspend fun fetchWeatherObservations(
        stationId: String,
        elementTypes: List<String>,
        startDate: String,
        endDate: String
    ): List<Observation> =
        frostDataSource.getWeatherObservationsResponse(stationId, elementTypes, startDate, endDate).data

    suspend fun calculateMonthlyWeatherAverages(
        stationId: String,
        startDate: String,
        endDate: String,
    ) : MutableMap<String, MutableList<Double>> {

        val elements = listOf("air_temperature", "snow_coverage_type", "cloud_area_fraction")
        val observationsResponse = frostDataSource.getWeatherObservationsResponse(
            stationId,
            elements,
            startDate,
            endDate
        ).data

        val monthlyDataSums = mutableMapOf<String, MutableList<Double>>()
        val monthlyDataCounts = mutableMapOf<String, MutableList<Int>>()

        elements.forEach { element ->
            monthlyDataSums[element] = MutableList(12) { 0.0 }
            monthlyDataCounts[element] = MutableList(12) { 0 }
        }

        observationsResponse.forEach { monthlyObservation ->
            val monthString = monthlyObservation.referenceTime.substring(5, 7)
            val month = monthString.toInt() - 1
            monthlyObservation.observations.forEach { element ->
                when (element) {
                    is Element.AirTemperature -> {
                        monthlyDataSums["air_temperature"]!![month] += element.value
                        monthlyDataCounts["air_temperature"]!![month]++
                    }
                    is Element.SnowCoverage -> {
                        monthlyDataSums["snow_coverage_type"]!![month] += element.value
                        monthlyDataCounts["snow_coverage_type"]!![month]++
                    }
                    is Element.CloudAreaFraction -> {
                        monthlyDataSums["cloud_area_fraction"]!![month] += element.value
                        monthlyDataCounts["cloud_area_fraction"]!![month]++
                    }
                }
            }
        }
        val monthlyAverages = mutableMapOf<String, MutableList<Double>>()
        monthlyDataSums.forEach { (elementType, sums) ->
            val counts = monthlyDataCounts[elementType]!!
            val averages = sums.mapIndexed { index, sum ->
                if (counts[index] > 0) sum / counts[index] else Double.NaN
            }.toMutableList()
            monthlyAverages[elementType] = averages
        }
        return monthlyAverages
    }

    suspend fun estimateMonthlySolarEnergy(
        stationId: String,
        startDate: String,
        endDate: String,
        solarPanelArea: Double,
        solarPanelEfficiency: Double,
        systemLoss: Double,
        radiationData: List<Double>
    ) : List <Double> {

        val weatherData = calculateMonthlyWeatherAverages(stationId, startDate, endDate)
        val temperatureCoefficient = -0.004
        return List(12) { monthIndex ->
            val monthlyRadiation = radiationData.getOrElse(monthIndex) { 0.0 }
            val averageTemperature = checkNaN(weatherData["air_temperature"]?.getOrElse(monthIndex) { 6.0 }, 6.0)
            val averageSnowCoverage = checkNaN(weatherData["snow_coverage_type"]?.getOrElse(monthIndex) { 0.2 }, 0.2)

            val temperatureAdjustment = 1 + temperatureCoefficient * (averageTemperature - 25)
            val effectivePanelEfficiency = solarPanelEfficiency * temperatureAdjustment.coerceAtLeast(0.0)
            val snowCoverageImpact = 1 - (averageSnowCoverage / 10.0)

            monthlyRadiation * solarPanelArea * effectivePanelEfficiency * (1 - systemLoss) * snowCoverageImpact.coerceAtLeast(0.0)
        }
    }

    private fun checkNaN(value: Double?, defaultValue: Double): Double =
        if (value == null || value.isNaN()) defaultValue else value
}

