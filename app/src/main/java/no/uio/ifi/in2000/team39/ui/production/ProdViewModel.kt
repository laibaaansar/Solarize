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
import kotlinx.coroutines.flow.asStateFlow
import no.uio.ifi.in2000.team39.data.settingsForDatabase.DatabaseRepository
import no.uio.ifi.in2000.team39.model.databaseEntities.Home
import no.uio.ifi.in2000.team39.ui.SharedHomeViewModel


@HiltViewModel
class ProdscreenViewModel @Inject constructor(
    application: Application,
    private val databaseRepository: DatabaseRepository,
) : AndroidViewModel(application) {


    private val _funFacts = MutableStateFlow<List<FunFact>>(emptyList())
    val funFacts: StateFlow<List<FunFact>> = _funFacts

    private val _monthlyCostData = MutableStateFlow<List<MonthlyCostData>>(emptyList())
    val monthlyCostData: StateFlow<List<MonthlyCostData>> = _monthlyCostData

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    val sendsBack = MutableStateFlow(false)
    fun toggleSendBack(value: Boolean) {
        sendsBack.value = value
    }



    fun loadDataForHome(home: Home) {
        viewModelScope.launch {
            _isLoading.value = true
            try {

                // Hent månedlig PVGIS-data fra databasen
                val pvgisMonthlyDataEntities = databaseRepository.getAllMonthlyPVGISDataFromHomeID(home.id.toInt())

                // Hent månedlig strømprisdata fra databasen, endre etterhvert år
                val hksMonthlyDataEntities = databaseRepository.getAllMonthlyHKSData(home.priceArea, 2023)

                // Kombiner dataene for å lage MonthlyCostData
                val combinedData = pvgisMonthlyDataEntities.map { pvgisData ->
                    val month = pvgisData.month
                    val energyProduced = pvgisData.monthlyProduction
                    val avgPriceEntity = hksMonthlyDataEntities.find { it.month == month }
                    val avgPrice = avgPriceEntity?.averagePrice ?: 0.0
                    val costEquivalent = energyProduced * avgPrice

                    MonthlyCostData(
                        month = month,
                        energyProduced = energyProduced,
                        avgPrice = avgPrice,
                        costEquivalent = costEquivalent
                    )
                }
                _monthlyCostData.value = combinedData
            } catch (e: Exception) {
                Log.e("ProdscreenViewModel", "Feil ved henting av data fra database: ${e.message}")
                _monthlyCostData.value = emptyList()
            }
            finally{
                _isLoading.value = false
            }
        }
    }

    fun resetData() {
        _monthlyCostData.value = emptyList()
    }

    init {
        loadFunFactFromAssets()
    }

    private fun loadFunFactFromAssets(): List<FunFact> {
        val context = getApplication<Application>().applicationContext
        val json = context.assets.open("funfacts.json")
            .bufferedReader()
            .use { it.readText() }
        val gson = Gson()
        val type = object : TypeToken<List<FunFact>>() {}.type
        val funFactsList = gson.fromJson<List<FunFact>>(json, type)
        _funFacts.value = funFactsList
        return funFactsList
    }
}