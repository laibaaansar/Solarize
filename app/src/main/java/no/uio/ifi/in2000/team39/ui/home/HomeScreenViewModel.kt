package no.uio.ifi.in2000.team39.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team39.data.frost.FrostRepository

class HomeViewModel(private val frostRepository: FrostRepository) : ViewModel(){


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

    private val _solarUiState = MutableStateFlow<SolarUIState>(SolarUIState.Loading)
    val solarUiState: StateFlow<SolarUIState> = _solarUiState.asStateFlow()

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
