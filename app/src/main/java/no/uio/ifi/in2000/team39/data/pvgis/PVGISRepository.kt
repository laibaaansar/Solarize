package no.uio.ifi.in2000.team39.data.pvgis


import no.uio.ifi.in2000.team39.model.pvgis.HourlyData
import no.uio.ifi.in2000.team39.model.pvgis.PVGISCalculatorResponse
import no.uio.ifi.in2000.team39.model.pvgis.SolarParams
import javax.inject.Inject


class PVGISRepository @Inject constructor(
    private val dataSource: PVGISDataSource
) {
    suspend fun fetchSolarData(params: SolarParams): PVGISCalculatorResponse =
        dataSource.fetchSolarData(params)

    suspend fun fetchMonthlyRadiation(params: SolarParams): List<Double> {
        val hourlyDataList = retrieveHourlyData(params)
        val monthlyRadiationTotals = calculateMonthlyRadiationTotals(hourlyDataList, params)

        return convertRadiationToKWh(monthlyRadiationTotals, params)
    }

    private suspend fun retrieveHourlyData(params: SolarParams): List<HourlyData> {
        val response = dataSource.fetchMonthlyRadiationData(params)
        return response.outputs.hourly
    }

    private fun calculateMonthlyRadiationTotals(hourlyDataList: List<HourlyData>, params: SolarParams): List<Double> {
        val monthlyTotals = MutableList(12) { 0.0 }

        hourlyDataList.forEach { hourlyData ->
            addMonthlyRadiationData(monthlyTotals, hourlyData)
        }

        return monthlyTotals
    }

    private fun addMonthlyRadiationData(monthlyTotals: MutableList<Double>, hourlyData: HourlyData) {
        val monthIndex = extractMonthIndex(hourlyData.time)
        if (monthIndex != null) {
            monthlyTotals[monthIndex] += hourlyData.irradianceOnTiltedSurface
        }
    }

    private fun extractMonthIndex(dateTimeString: String): Int? {
        return try {
            val monthString = dateTimeString.substring(4, 6)
            monthString.toInt() - 1
        } catch (e: Exception) {
            println("Error parsing dateTimeString: $dateTimeString - ${e.message}")
            null
        }
    }

    private fun convertRadiationToKWh(monthlyTotals: List<Double>, params: SolarParams): List<Double> {
        val years = calculateNumberOfYears(params)
        return monthlyTotals.map { it / years / 1000.0 }
    }

    private fun calculateNumberOfYears(params: SolarParams): Int {
        return params.endyear - params.startyear + 1
    }
}
