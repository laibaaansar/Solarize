package no.uio.ifi.in2000.team39.data.elPrice

import kotlinx.serialization.json.Json
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.serialization.kotlinx.json.*

class HKSDataSource {

    private val client = HttpClient(CIO) {
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true })
        }
    }

    suspend fun fetchElectricityPrices(params: HKSParams): List<HKSPriceData> {
        val url = "https://www.hvakosterstrommen.no/api/v1/prices/${params.year}/${params.month}-${params.day}_${params.area}.json"

        return client.get(url).body()
    }
}
