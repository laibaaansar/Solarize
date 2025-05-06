package no.uio.ifi.in2000.team39.data.frost

import no.uio.ifi.in2000.team39.model.frost.Observation
import no.uio.ifi.in2000.team39.model.frost.Station
import no.uio.ifi.in2000.team39.model.frost.Element
import javax.inject.Inject

class FrostRepository @Inject constructor(
    private val frostDataSource: FrostDataSource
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
        endDate: String
    ): Map<String, List<Double>> {
        val observations = frostDataSource.getWeatherObservationsResponse(
            stationId,
            listOf("mean(air_temperature P1M)", "mean(snow_coverage_type P1M)", "mean(cloud_area_fraction P1M)"),
            startDate,
            endDate
        ).data

        val elements = listOf("air_temperature", "snow_coverage_type", "cloud_area_fraction")
        val monthlySum = initializeMonthlyData<Double>(elements)
        val monthlyCount = initializeMonthlyData<Int>(elements)

        observations.forEach { monthlyObservation ->
            val monthIndex = getMonthIndex(monthlyObservation.referenceTime)
            accumulateElementData(monthlyObservation, monthIndex, monthlySum, monthlyCount)
        }
        return calculateElementAverages(monthlySum, monthlyCount)
    }

    private fun <T> initializeMonthlyData(elements: List<String>): MutableMap<String, MutableList<T>> =
        elements.associateWith { MutableList(12) { 0 as T } }.toMutableMap()

    private fun getMonthIndex(referenceTime: String): Int =
        referenceTime.substring(5, 7).toInt() - 1

    private fun accumulateElementData(
        monthlyObservation: Observation,
        monthIndex: Int,
        monthlySum: MutableMap<String, MutableList<Double>>,
        monthlyCount: MutableMap<String, MutableList<Int>>
    ) {
        monthlyObservation.observations.forEach { observation ->
            val elementType = determineElementType(observation)
            val value = extractElementValue(observation)
            monthlySum[elementType]!![monthIndex] += value
            monthlyCount[elementType]!![monthIndex]++
        }
    }

    private fun determineElementType(observation: Element): String = when (observation) {
        is Element.AirTemperature -> "air_temperature"
        is Element.SnowCoverage -> "snow_coverage_type"
        is Element.CloudAreaFraction -> "cloud_area_fraction"
    }

    private fun extractElementValue(observation: Element): Double = when (observation) {
        is Element.AirTemperature -> observation.value
        is Element.SnowCoverage -> observation.value
        is Element.CloudAreaFraction -> observation.value
    }

    private fun calculateElementAverages(
        monthlySum: Map<String, List<Double>>,
        monthlyCount: Map<String, List<Int>>
    ): Map<String, List<Double>> = monthlySum.mapValues { (elementType, sums) ->
        val counts = monthlyCount[elementType]!!
        sums.mapIndexed { index, sum -> if (counts[index] > 0) sum / counts[index] else Double.NaN }
    }

    suspend fun estimateMonthlySolarEnergy(
        stationId: String,
        startDate: String,
        endDate: String,
        solarPanelArea: Double,
        solarPanelEfficiency: Double,
        systemLoss: Double,
        radiationData: List<Double>
    ): List<Double> {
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
