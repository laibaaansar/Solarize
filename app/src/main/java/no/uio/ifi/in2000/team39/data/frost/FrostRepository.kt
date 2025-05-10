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

        val observationsResponse = frostDataSource.getWeatherObservationsResponse(
            stationId,
            listOf("mean(air_temperature P1M)", "mean(snow_coverage_type P1M)", "mean(cloud_area_fraction P1M)"),
            startDate,
            endDate
        ).data

        val monthlyDataSums = mutableMapOf<String, MutableList<Double>>()
        val monthlyDataCounts = mutableMapOf<String, MutableList<Int>>()

        val elements = listOf("air_temperature", "snow_coverage_type", "cloud_area_fraction")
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

    fun estimateMonthlySolarEnergy(
        solarPanelArea: Double,
        solarPanelEfficiency: Double,
        systemLoss: Double,
        radiationData: List<List<Double>>,
        weatherData: Map<String, List<Double>>
    ) : List <Double> {

        // Koeffisienter for krystallinsk silisium (c-Si) fra PVGIS/Huld et al.
        val k1 = -0.017237
        val k2 = -0.040465
        val k3 = -0.004702
        val k4 = 0.000149
        val k5 = 0.000170
        val k6 = 0.000005

        return List(12) { monthIndex ->
            val hourlyRadiationList = radiationData.getOrElse(monthIndex) { emptyList() }

            var monthlyEnergy = 0.0

            for (hourlyG in hourlyRadiationList) {
                val averageTemperatureForMonth =
                    checkNaN(weatherData["air_temperature"]?.getOrElse(monthIndex) { 6.0 }, 6.0)
                val averageSnowCoverageForMonth =
                    checkNaN(weatherData["snow_coverage_type"]?.getOrElse(monthIndex) { 0.2 }, 0.2)

                val G = hourlyG // Bruk den aktuelle timessverdien for globalstråling (W/m²)
                val Gprime = G / 1000.0
                val Tmodule = averageTemperatureForMonth + 20.0 // PVGIS approx: Tmodule ≈ Tair + 20 (bruk månedlig gjennomsnitt for Tair som en forenkling per time)
                val Tprime = Tmodule - 25.0

                val lnGprime = kotlin.math.ln(Gprime.coerceAtLeast(0.001)) // avoid log(0)

                val effrel = 1.0 +
                        k1 * lnGprime +
                        k2 * lnGprime * lnGprime +
                        k3 * Tprime +
                        k4 * Tprime * lnGprime +
                        k5 * Tprime * lnGprime * lnGprime +
                        k6 * Tprime * Tprime

                val effectivePanelEfficiency = solarPanelEfficiency * effrel.coerceAtLeast(0.0)
                val snowCoverageImpact = 1 - (averageSnowCoverageForMonth / 10.0) // Bruk månedlig gjennomsnitt for snødekning

                // Beregn energiproduksjon for denne timen (i Wh)
                val hourlyEnergy = (G / 1000.0) * solarPanelArea * effectivePanelEfficiency * snowCoverageImpact * (1 - systemLoss)

                monthlyEnergy += hourlyEnergy
            }
            monthlyEnergy *30 // Returner total energi (Wh) for måneden
        }
    }

/*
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

    */

    private fun checkNaN(value: Double?, defaultValue: Double): Double =
        if (value == null || value.isNaN()) defaultValue else value


}

