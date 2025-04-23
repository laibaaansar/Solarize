package no.uio.ifi.in2000.team39.model.map

import kotlinx.serialization.Serializable

@Serializable
data class GeocodingResult(
    val lat: String,
    val lon: String, // Endrer lng til lon fordi Nominatim bruker det
    val displayName: String? = null,
    val address: AddressDetails? = null
)

@Serializable
data class AddressDetails(
    val road: String? = null, // Gate
    val house_number: String? = null, // Husnummer
    val postcode: String? = null, // Postnummer
    val city: String? = null, // By
    val town: String? = null, // Tettsted, fallback
    val village: String? = null, // Landsby, fallback
    val county: String? = null,
)

/**
 * Representerer ett søkeresultat fra geokodingstjenesten (Nominatim/OpenStreetMap).
 * Feltene samsvarer med JSON-svaret fra API-et.
 *
 * Hvorfor er lat og lon String, og ikke Double?
 * Nominatim (API-et) returnerer koordinater som tekst. Derfor
 * må vi hente dem som String, og heller konvertere til Double senere
 * som i geocodeAddress()
 */