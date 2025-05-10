package no.uio.ifi.in2000.team39.data.map

import android.util.Log
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import no.uio.ifi.in2000.team39.model.map.GeocodingResult
import no.uio.ifi.in2000.team39.model.map.PhotonResponse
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

    suspend fun getSearchSuggestions(query: String): List<String> {
        return try {
            val response = client.get("https://photon.komoot.io/api/") {
                parameter("q", query)
                parameter("limit", 5)
                parameter("bbox", "4.0,57.9,31.0,71.5") // Norge
            }

            val results = response.body<PhotonResponse>()

            // Filtrer treff som kun er i Norge
            val norwegianResults = results.features.filter { feature ->
                feature.properties.country == "Norway" ||
                        feature.properties.country == "Norge" ||
                        feature.properties.country == "NO"
            }

            // Bygg opp forslagene basert på navn og by
            norwegianResults.map { feature ->
                listOfNotNull(
                    feature.properties.name,
                    feature.properties.city
                ).joinToString(", ")
            }

        } catch (e: Exception) {
            emptyList()
        }
    }
}