package no.uio.ifi.in2000.team39.model.electricity

import com.google.gson.annotations.SerializedName

data class ElectricityPrice(
    @SerializedName("NOK_per_kWh")
    val nokPerKWh: Double,

    @SerializedName("EUR_per_kWh")
    val eurPerKWh: Double,

    @SerializedName("EXR")
    val exr: Double,

    @SerializedName("time_start")
    val timeStart: String,

    @SerializedName("time_end")
    val timeEnd: String
)
