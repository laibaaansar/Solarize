package no.uio.ifi.in2000.team39.model.pvgis

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RadiationOutputs(
    val hourly: List<HourlyData>
)

@Serializable
data class RadiationResponse(
    val outputs: RadiationOutputs
)

@Serializable
data class HourlyData(
    val time: String,
    @SerialName("G(i)")
    val irradianceOnTiltedSurface: Double,
)