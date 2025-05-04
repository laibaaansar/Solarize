package no.uio.ifi.in2000.team39.data.frost

import no.uio.ifi.in2000.team39.model.frost.Observation
import no.uio.ifi.in2000.team39.model.frost.Station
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

    suspend fun getMonthlyWeatherData(
        stationId: String,
        startDate: String,
        endDate: String,
    ) : MutableMap<String, MutableList<Double>> {

        val observationsResponse = dataSource.getWeatherObservationsResponse(
            stationId,
            listOf("mean(air_temperature P1M)", "mean(snow_coverage_type P1M)", "mean(cloud_area_fraction P1M)"),
            startDate,
            endDate
        ).data

        val monthlyDataSums = mutableMapOf<String, MutableList<Double>>()
        val monthlyDataCounts = mutableMapOf<String, MutableList<Int>>()

        listOf("air_temperature", "snow_coverage_type", "cloud_area_fraction").forEach { element ->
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

    suspend fun getMonthlySolarData(
        stationId: String,
        startDate: String,
        endDate: String,
        panelArea: Double,
        panelEfficiency: Double,
        systemLoss: Double,
        radiationList: List<Double>
    ) : List <Double> {

        val weatherData = getMonthlyWeatherData(stationId, startDate, endDate)
        val monthlyProduction = MutableList(12) { 0.0 }

        for (monthIndex in 0..11) {
            val averageMonthlyRadiation = radiationList.getOrNull(monthIndex) ?: 0.0 // kWh/m²/måned (gjennomsnitt over år)
            val temperatureFromData = weatherData["air_temperature"]?.getOrNull(monthIndex)
            val averageTemperature = if (temperatureFromData?.isNaN() == true || temperatureFromData == null) {
                6.0
            } else {
                temperatureFromData
            }

            val snowCoverageFromData = weatherData["snow_coverage_type"]?.getOrNull(monthIndex)
            val averageSnowCoverage = if (snowCoverageFromData?.isNaN() == true || snowCoverageFromData == null) {
                0.2
            } else {
                snowCoverageFromData
            }

            val cloudCoverageFromData = weatherData["cloud_area_fraction"]?.getOrNull(monthIndex)
            val averageCloudCoverage = if (cloudCoverageFromData?.isNaN() == true || cloudCoverageFromData == null) {
                0.0
            } else {
                cloudCoverageFromData
            }


            val temperatureCoefficient = -0.004
            val panelTemperatureEffect = 1 + temperatureCoefficient * (averageTemperature - 25)
            val adjustedPanelEfficiency = panelEfficiency * panelTemperatureEffect.coerceAtLeast(0.0)

            // Reduksjon i produksjon på grunn av skydekke
           // val cloudFactor = 1 - (averageCloudCoverage / 100.0) * 0.6

            // Reduksjon i produksjon på grunn av snødekke
            val snowFactor = 1 - (averageSnowCoverage / 10.0)

            // Beregner gjennomsnittlig månedlig energiproduksjon i kWh
            val averageMonthlyEnergy = averageMonthlyRadiation * // kWh/m²/måned
                    panelArea *
                    adjustedPanelEfficiency *
                    (1 - systemLoss) *
                    //cloudFactor.coerceAtLeast(0.0)
                    snowFactor.coerceAtLeast(0.0)

            monthlyProduction[monthIndex] = averageMonthlyEnergy
        }

        return monthlyProduction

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
            .map { it.value}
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


}

