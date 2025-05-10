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
                parameter("limit", 10)  // Øk til 10 for mer variasjon
                parameter("bbox", "4.0,57.9,31.0,71.5") // Norge
            }

            val results = response.body<PhotonResponse>()

            // Filtrer treff som kun er i Norge og fjern duplikater
            results.features
                .filter { feature ->
                    val country = feature.properties.country?.lowercase()
                    country == "norway" || country == "norge" || country == "no"
                }
                .map { feature ->
                    listOfNotNull(
                        feature.properties.name,
                        feature.properties.street,
                        feature.properties.housenumber,
                        feature.properties.postcode,
                        feature.properties.city,
                    ).joinToString(" ")
                }
                .distinct()
                .sorted() // Sorter for bedre brukeropplevelse

        } catch (e: Exception) {
            emptyList()
        }
    }
}