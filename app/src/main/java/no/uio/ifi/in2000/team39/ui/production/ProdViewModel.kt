package no.uio.ifi.in2000.team39.ui.production

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team39.data.hks.HKSRepository
import no.uio.ifi.in2000.team39.data.pvgis.PVGISRepository
import no.uio.ifi.in2000.team39.model.hks.HKSParams
import javax.inject.Inject

@HiltViewModel
class ProdscreenViewModel @Inject constructor(
    private val hksRepository: HKSRepository,
    private val pvgisRepository: PVGISRepository
) : ViewModel() {

    private val _gjennomsnittligPris = MutableStateFlow<Double?>(null)
    val gjennomsnittligPris: StateFlow<Double?> = _gjennomsnittligPris



    // funksjon for å hente gjennomsnittlig pris for en gitt måned
    fun getMonthlyAveragePrice(year: Int, month: Int, area: String) {
        viewModelScope.launch {
            val calendar = java.util.Calendar.getInstance()
            calendar.set(year, month - 1, 1)
            val daysInMonth = calendar.getActualMaximum(java.util.Calendar.DAY_OF_MONTH)

            val allPrices = mutableListOf<Double>()

            for (day in 1..daysInMonth) {
                val params = HKSParams(
                    year = year.toString(),
                    month = String.format("%02d", month),
                    day = String.format("%02d", day),
                    area = area
                )

                try {
                    val prices = hksRepository.getElectricityPrices(params)
                    allPrices.addAll(prices.map { it.NOK_per_kWh })
                } catch (_: Exception) {
                    // Ignorer dag med feil
                }
            }
            _gjennomsnittligPris.value = allPrices.takeIf { it.isNotEmpty() }?.average()
        }
    }





}



