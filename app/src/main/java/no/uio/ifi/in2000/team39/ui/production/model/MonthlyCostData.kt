package no.uio.ifi.in2000.team39.ui.production.model

data class MonthlyCostData(
    val month: Int,
    val energyProduced: Double,     // kWh
    val avgPrice: Double,           // NOK/kWh
    val costEquivalent: Double      // energyProduced * avgPrice
)