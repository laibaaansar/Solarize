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

    suspend fun getMonthlyRadiationData(params: SolarParams): PVGISResponse {
        return cachedResponse ?: run {
            val response = dataSource.fetchMonthlyRadiationData(params)
            cachedResponse = response
            response
        }
    }
}
