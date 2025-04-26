package no.uio.ifi.in2000.team39.data.map

import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import no.uio.ifi.in2000.team39.model.map.GeocodingResult
import javax.inject.Inject

// Forslag til forbedring: FeilhåndteringF
// Søker man på noe ugyldig, får man null. Kan f.eks. sende feilmelding til Viewmodel


class MapSearchDataSource @Inject constructor(private val client: HttpClient) {

    suspend fun geocodeAddress(address: String): GeocodingResult? {
        return try {
            val response = client.get("https://nominatim.openstreetmap.org/search") {
                parameter("q", address)
                parameter("format", "json")
                parameter("limit", 1)
                parameter("addressdetails", 1)
                header("User-Agent", "team39-mapapp")
            }
            response.body<List<GeocodingResult>>().firstOrNull()
        } catch (e: Exception) {
            null
        }
    }
}