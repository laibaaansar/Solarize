package no.uio.ifi.in2000.team39.model.frost

import kotlinx.serialization.Polymorphic
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Finne stasjon id:
@Serializable
data class FrostStationResponse(
    val data: List<Station>,
    val totalItemCount: Int? = null
)

@Serializable
data class Station(
    val id: String,
    val name: String,
    val geometry: Geometry,
    val distance: Double? = null,
    val validFrom: String? = null,
)

// Kan sløyfes
@Serializable
data class Geometry(
    val coordinates: List<Double>
)

// Få vær data:

@Serializable
data class FrostWeatherResponse(
    val data: List<Observation>
)

@Serializable
data class Observation(
    val sourceId: String,
    val referenceTime: String,
    val observations: List<Element>
)

@Polymorphic
@Serializable
sealed class Element {
    @Serializable
    @SerialName("mean(cloud_area_fraction P1M)")
    data class CloudAreaFraction(
        val value: Double,
        val unit: String? = null,
        val timeOffset: String? = null,
        val timeResolution: String? = null,
        val qualityCode: Int? = null
    ) : Element()

    @Serializable
    @SerialName("mean(air_temperature P1M)")
    data class AirTemperature(
        val value: Double,
        val unit: String? = null,
        val timeOffset: String? = null,
        val timeResolution: String? = null,
        val qualityCode: Int? = null,
        val level: Level? = null
    ) : Element()

    //Bytta navn og element
    @Serializable
    @SerialName("mean(snow_coverage_type P1M)")
    data class SnowCoverage(
        val value: Double,
        val unit: String? = null,
        val timeOffset: String? = null,
        val timeResolution: String? = null,
        val qualityCode: Int? = null
    ) : Element()
}

// Kan potensielt sløyfes også egt
@Serializable
data class Level(
    val levelType: String? = null,
    val unit: String? = null,
    val value: Double? = null
)