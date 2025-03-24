package no.uio.ifi.in2000.team39.data.elPrice

import no.uio.ifi.in2000.team39.model.ElectricityPrice

class ElPriceRepository(private val api: ElPriceApi) {
    suspend fun getPrices(): List<ElectricityPrice> {
        return api.getElectricityPrices()
    }
}
