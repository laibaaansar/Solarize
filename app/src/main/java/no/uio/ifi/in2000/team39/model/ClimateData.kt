package no.uio.ifi.in2000.team39.model

import kotlinx.serialization.Polymorphic
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.time.LocalDate


// To find station id:
@Serializable
data class FrostStationResponse(
    @SerialName("@type") val type: String,
    val data: List<Station>,
    val totalItemCount : Int
)

@Serializable
data class Station(
    val id: String,
    val name: String,
    val geometry: Geometry,
    val distance: Double,
    val validFrom: String,
)

// Kan sløyfes
@Serializable
data class Geometry(
    @SerialName("@type") val type: String,
    val coordinates: List<Double>
)

// To get weather data:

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
        val unit: String,
        val timeOffset: String,
        val timeResolution: String,
        val qualityCode: Int
    ) : Element()

    @Serializable
    @SerialName("mean(air_temperature P1M)")
    data class AirTemperature(
        val value: Double,
        val unit: String,
        val timeOffset: String,
        val timeResolution: String,
        val qualityCode: Int,
        val level: Level
    ) : Element()

    //Bytta navn og element
    @Serializable
    @SerialName("mean(snow_coverage_type P1M)")
    data class SnowCoverage(
        val value: Double,
        val unit: String,
        val timeOffset: String,
        val timeResolution: String,
        val qualityCode: Int
    ) : Element()
}

// Kan potensielt sløyfes også egt
@Serializable
data class Level(
    val levelType: String,
    val unit: String,
    val value: Double
)
