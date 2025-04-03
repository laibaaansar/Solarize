package no.uio.ifi.in2000.team39.ui.solar

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team39.data.frost.FrostRepository
import no.uio.ifi.in2000.team39.data.pvgis.PVGISRepository
import no.uio.ifi.in2000.team39.data.pvgis.SolarParams

// UI-staten som observeres av UI-laget. Brukes for å rapportere endringer i tilstand (f.eks. ved API-kall), og oppdatere skjermen reaktivt.

class SolarViewModel(
    private val pvgisRepository: PVGISRepository = PVGISRepository(),
    private val frostRepository: FrostRepository = FrostRepository()
) : ViewModel() {

    private val _solarUiState = MutableStateFlow<SolarUIState>(SolarUIState.Loading)
    val solarUiState: StateFlow<SolarUIState> = _solarUiState.asStateFlow()

    fun loadProduction(lat: Double, lon: Double) {
        viewModelScope.launch {
            _solarUiState.value = SolarUIState.Loading
            Log.d("SolarViewModel", "Starter API-kall for solproduksjon…")

            try {
                val frostResult = try {
                    val station = frostRepository.getNearestStationId(lat, lon)
                    frostRepository.getYearlySolarProduction(station.id, "2024-01-01", "2024-12-31", 10.0, 0.2)
                }
                catch (e: Exception) {
                    Log.w("SolarViewModel", "Frost feilet: ${e.message}")
                    null
                }

                val pvgisResult = try {
                    val params = SolarParams(lat, lon)
                    val result = pvgisRepository.getSolarData(params)
                    result.outputs.totals.fixed.E_y
                } catch (e: Exception) {
                    Log.w("SolarViewModel", "PVGIS feilet: ${e.message}")
                    null
                }

                when {
                    frostResult != null -> {
                        _solarUiState.value = SolarUIState.Success(frostResult)
                        Log.d("SolarViewModel", "Bruker Frost-data: $frostResult kWh")
                    }
                    pvgisResult != null -> {
                        _solarUiState.value = SolarUIState.Success(pvgisResult)
                        Log.d("SolarViewModel", "Bruker PVGIS-data: $pvgisResult kWh")
                    }
                    else -> {
                        _solarUiState.value = SolarUIState.Error("Begge API-kallene feilet")
                        Log.e("SolarViewModel", "Begge API-kallene feilet")
                    }
                }
            } catch (e: Exception) {
                _solarUiState.value = SolarUIState.Error(e.message ?: "Error")
                Log.e("SolarViewModel", "Feil: ${e.message}")
            }
        }
    }

        fun fetchNearestStation(lat: Double, lon: Double) {
            viewModelScope.launch {
                try {
                    val stationId = frostRepository.getNearestStationId(lat, lon)
                    //_uiState.value = UIState.Success(parties)
                } catch (e: Exception) {
                    // _uiState.value = UIState.Error(e.message ?: "Error")
                }
            }
        }

        fun fetchWeatherObservations(stationId: String) {
            viewModelScope.launch {
                try {

                    val observations = frostRepository.getWeatherObservation(stationId, listOf("air_temperature", "cloud_area_fraction"), "2024-01-01", "2024-01-01")
                    //_uiState.value = UIState.Success(parties)
                } catch (e: Exception) {
                    // _uiState.value = UIState.Error(e.message ?: "Error")
                }
            }
        }


        fun fetchYearlySolarProduction(
            startDate: String,
            endDate: String,
            stationId: String
        ) {
            viewModelScope.launch {
                _solarUiState.value = SolarUIState.Loading
                try {
                    val yearlyProduction = frostRepository.getYearlySolarProduction(stationId, startDate, endDate, 10.0, 0.2)
                    _solarUiState.value = SolarUIState.Success(yearlyProduction)
                } catch (e: Exception) {
                    _solarUiState.value = SolarUIState.Error(e.message ?: "Error")
                }
            }
        }
    }

sealed interface SolarUIState {
    data object Loading : SolarUIState
    data class Success(val result: Double) : SolarUIState
    data class Error(val message: String) : SolarUIState
}

