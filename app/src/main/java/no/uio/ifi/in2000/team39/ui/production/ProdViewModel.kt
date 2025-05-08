package no.uio.ifi.in2000.team39.ui.production

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team39.data.hks.HKSRepository
import no.uio.ifi.in2000.team39.data.pvgis.PVGISRepository
import no.uio.ifi.in2000.team39.model.hks.HKSParams
import no.uio.ifi.in2000.team39.model.pvgis.SolarParams
import no.uio.ifi.in2000.team39.ui.production.funfactcards.FunFact
import no.uio.ifi.in2000.team39.ui.production.model.MonthlyCostData
import javax.inject.Inject
import java.util.*
import androidx.lifecycle.AndroidViewModel


@HiltViewModel
class ProdscreenViewModel @Inject constructor(
    application: Application,
    private val hksRepository: HKSRepository,
    private val pvgisRepository: PVGISRepository
) : AndroidViewModel(application) {

    private val _funFacts = MutableStateFlow<List<FunFact>>(emptyList())
    val funFacts: StateFlow<List<FunFact>> = _funFacts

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
                val solarData = pvgisRepository.fetchSolarData(solarParams).outputs.monthly.fixed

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
                            val prices = hksRepository.fetchElectricityPrices(params)
                            Log.d("api","Gjort api kall, $prices" )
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
                    val energy = monthlyData.monthlyEnergyProduction
                    val avgPrice = avgPricesPerMonth[month] ?: 0.0
                    val costEquivalent = energy * avgPrice

                    MonthlyCostData(
                        month = month,
                        energyProduced = energy,
                        avgPrice = avgPrice,
                        costEquivalent = costEquivalent
                    )
                }
                // 5. fetch funfacts
                // Hent og sett funfacts
                val funfacts = loadFunFactFromAssets(getApplication())
                _funFacts.value = funfacts



                _monthlyCostData.value = combined

            } catch (e: Exception) {
                // Optionally handle or expose error state
                _monthlyCostData.value = emptyList()
            }

        }
    }

    private fun loadFunFactFromAssets(context: Context): List<FunFact> {
        val json = context.assets.open("funfacts.json")
            .bufferedReader()
            .use { it.readText() }

        val gson = Gson()
        val type = object : TypeToken<List<FunFact>>() {}.type
        return gson.fromJson(json, type)
    }


}
