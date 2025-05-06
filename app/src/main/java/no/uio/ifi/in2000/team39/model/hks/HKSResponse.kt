package no.uio.ifi.in2000.team39.model.hks



import kotlinx.serialization.Serializable

@Serializable
data class HKSPriceData(
    val NOK_per_kWh: Double,
    val EUR_per_kWh: Double,
    val EXR: Double,
    val time_start: String,
    val time_end: String
)

@Serializable
data class HKSParams(
    val year: String,
    val month: String = "01",
    val day: String = "01",
    val area: String // f.eks "NO1", "NO2", "NO3", "NO4", "NO5"
)
