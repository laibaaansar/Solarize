package no.uio.ifi.in2000.team39.data.pvgis


import no.uio.ifi.in2000.team39.model.pvgis.PVGISResponse
import no.uio.ifi.in2000.team39.model.pvgis.SolarParams
import javax.inject.Inject



// repo for å  hente og cache solproduksjonsdata fra PVGIS i minne
class PVGISRepository @Inject constructor(
    private val dataSource: PVGISDataSource
) {
    private var cachedResponse: PVGISResponse? = null

    suspend fun getSolarData(params: SolarParams): PVGISResponse {
        return cachedResponse ?: run {
            val response = dataSource.fetchSolarData(params)
            cachedResponse = response
            response
        }
    }

    suspend fun getMonthlyRadiationData(params: SolarParams): List<Double> {
        val radiationResponse = dataSource.fetchMonthlyRadiationData(params)
        val monthlyRadiationSum = MutableList(12) { 0.0 }
        val numberOfYears = params.endyear - params.startyear + 1

        radiationResponse.outputs.hourly.forEach { hourlyData ->
            try {
                val monthString = hourlyData.time.substring(4, 6)
                val monthIndex = monthString.toInt() -1
                monthlyRadiationSum[monthIndex] += hourlyData.G_i
            } catch (e: Exception) {
                println("Error parsing time: ${hourlyData.time} - ${e.message}")
            }
        }
        // Konverter fra Wh/m²/måned til kWh/m²/måned for å få mer håndterbare tall
        return monthlyRadiationSum.map { it / numberOfYears / 1000.0 }
    }
}
