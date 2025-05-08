package no.uio.ifi.in2000.team39.model.pvgis
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PVGISCalculatorResponse(
    val outputs: CalculatorOutputs
)

@Serializable
data class CalculatorOutputs(
    val totals: TotalsWrapper,
    val monthly: MonthlyWrapper
)

@Serializable
data class TotalsWrapper(
    val fixed: YearlySolarData
)

@Serializable
data class MonthlyWrapper(
    val fixed: List<MonthlyData>
)
@Serializable
data class YearlySolarData(
    @SerialName("E_y")
    val yearlyEnergyProduction: Double,
    @SerialName("E_d")
    val averageDailyEnergyProduction: Double,
    @SerialName("E_m")
    val averageMonthlyEnergyProduction: Double,

    // Disse under bruker vi ikke
     /*
    @SerialName("H(i)_d")
    val H_i_d: Double,
    @SerialName("H(i)_m")
    val H_i_m: Double,
    @SerialName("H(i)_y")
    val H_i_y: Double,
    val SD_m: Double,
    val SD_y: Double,
     */

)

@Serializable
data class MonthlyData(
    val month: Int,
    @SerialName("E_d")
    val dailyEnergyProduction: Double,
    @SerialName("E_m")
    val monthlyEnergyProduction: Double,

    // Disse under bruker vi ikke
    /*
    @SerialName("H(i)_d")
    val H_i_d: Double,
    @SerialName("H(i)_m")
    val H_i_m: Double,
    val SD_m: Double
     */
)

