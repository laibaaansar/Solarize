package no.uio.ifi.in2000.team39.model.hks

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class HKSPriceData(
    @SerialName("NOK_per_kWh")
    val nokPerKWh: Double,
    @SerialName("EUR_per_kWh")
    val eurPerKWh: Double = nokPerKWh / 10.0,
    @SerialName("EXR")
    val exr: Double? = null,
    @SerialName("time_start")
    val timeStart: String? = null,
    @SerialName("time_end")
    val timeEnd: String? = null
)

@Serializable
data class HKSParams(
    val year: String,
    val month: String = "01",
    val day: String = "01",
    val area: String
)
