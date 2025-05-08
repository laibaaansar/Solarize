package no.uio.ifi.in2000.team39.model.map

import kotlinx.serialization.Serializable

@Serializable
data class PhotonResponse(
    val features: List<PhotonFeature>
)

@Serializable
data class PhotonFeature(
    val properties: PhotonProperties
)

@Serializable
data class PhotonProperties(
    val name: String? = null,
    val street: String? = null,
    val city: String? = null,
    val country: String? = null,
    val postcode: String? = null,
    val state: String? = null,
    val osm_id: Long? = null,
    val osm_type: String? = null
)
