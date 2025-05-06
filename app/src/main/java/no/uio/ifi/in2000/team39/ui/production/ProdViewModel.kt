package no.uio.ifi.in2000.team39.ui.production

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team39.data.hks.HKSRepository
import no.uio.ifi.in2000.team39.data.pvgis.PVGISRepository
import no.uio.ifi.in2000.team39.model.hks.HKSParams
import no.uio.ifi.in2000.team39.model.pvgis.SolarParams
import no.uio.ifi.in2000.team39.ui.production.model.MonthlyCostData
import javax.inject.Inject
import java.util.*

@HiltViewModel
class ProdscreenViewModel @Inject constructor(
    private val hksRepository: HKSRepository,
    private val pvgisRepository: PVGISRepository
) : ViewModel() {


    private val _monthlyCostData = MutableStateFlow<List<MonthlyCostData>>(emptyList())
    val monthlyCostData: StateFlow<List<MonthlyCostData>> = _monthlyCostData

    fun fetchCombinedSolarAndPriceData(
        lat: Double,
        lon: Double,
        year: Int = Calendar.getInstance().get(Calendar.YEAR),
        area: String = "NO1"
    ) {
        viewModelScope.launch {
            try {
                // 1. Fetch solar data
                val solarParams = SolarParams(lat = lat, lon = lon)
                val solarData = pvgisRepository.getSolarData(solarParams).outputs.monthly.fixed

                // 2. Fetch price data (loop over all days in year)
                val allPrices = mutableListOf<Pair<Int, Double>>() // Pair<month, price>
                for (month in 1..12) {
                    val calendar = Calendar.getInstance()
                    calendar.set(year, month - 1, 1)
                    val daysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)

                    for (day in 1..daysInMonth) {
                        val params = HKSParams(
                            year = year.toString(),
                            month = "%02d".format(month),
                            day = "%02d".format(day),
                            area = area
                        )
                        try {
                            val prices = hksRepository.getElectricityPrices(params)
                            Log.d("api","Gjort api kall")
                            allPrices.addAll(prices.map { month to it.NOK_per_kWh })
                        } catch (_: Exception) {
                            // Ignore this day if there's an error
                        }
                    }
                }

                // 3. Group prices by month
                val avgPricesPerMonth = allPrices
                    .groupBy { it.first } // Group by month
                    .mapValues { entry -> entry.value.map { it.second }.average() }

                // 4. Combine into MonthlyCostData
                val combined = solarData.map { monthlyData ->
                    val month = monthlyData.month
                    val energy = monthlyData.E_m
                    val avgPrice = avgPricesPerMonth[month] ?: 0.0
                    val costEquivalent = energy * avgPrice

                    MonthlyCostData(
                        month = month,
                        energyProduced = energy,
                        avgPrice = avgPrice,
                        costEquivalent = costEquivalent
                    )
                }

                _monthlyCostData.value = combined

            } catch (e: Exception) {
                // Optionally handle or expose error state
                _monthlyCostData.value = emptyList()
            }
        }
    }

    private val _sendsBack = MutableStateFlow(true) // om man sender  tilbake til strømnettet eller ikke
    val sendsBack: StateFlow<Boolean> = _sendsBack.asStateFlow()

    fun toggleSendBack(value: Boolean) {
        _sendsBack.value = value
    }


}
