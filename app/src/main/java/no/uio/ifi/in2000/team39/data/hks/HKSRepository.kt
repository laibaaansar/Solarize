package no.uio.ifi.in2000.team39.data.hks

import no.uio.ifi.in2000.team39.model.hks.HKSParams
import no.uio.ifi.in2000.team39.model.hks.HKSPriceData
import javax.inject.Inject

class HKSRepository @Inject constructor(
    private val dataSource: HKSDataSource
) {
    private var cachedResponse: List<HKSPriceData>? = null

    suspend fun getElectricityPrices(params: HKSParams): List<HKSPriceData> {
        return cachedResponse ?: run {
            val response = dataSource.fetchElectricityPrices(params)
            cachedResponse = response
            response
        }
    }
}
