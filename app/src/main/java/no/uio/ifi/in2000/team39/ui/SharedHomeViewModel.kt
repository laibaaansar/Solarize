package no.uio.ifi.in2000.team39.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team39.data.settingsForDatabase.DatabaseRepository
import no.uio.ifi.in2000.team39.model.databaseEntities.Home
import no.uio.ifi.in2000.team39.model.hks.PowerPriceArea
import javax.inject.Inject

@HiltViewModel
class SharedHomeViewModel @Inject constructor(
    private val homeRepo: DatabaseRepository
) : ViewModel() {

    private val _homes = MutableStateFlow<HomeUiState<List<Home>>>(HomeUiState.Idle)
    val homes: StateFlow<HomeUiState<List<Home>>> = _homes.asStateFlow()

    private val _addingHomeState = MutableStateFlow<AddingHomeUiState>(AddingHomeUiState.Idle)
    val addingHomeState: StateFlow<AddingHomeUiState> = _addingHomeState.asStateFlow()

    private val _selectedHome = MutableStateFlow<Home?>(null)
    val selectedHome: StateFlow<Home?> = _selectedHome.asStateFlow()

    init {
        loadHomes()
    }

    fun loadHomes() {
        _homes.update { HomeUiState.Loading }
        viewModelScope.launch {
            try {
                val loadedHomes = homeRepo.getAllHomes()
                _homes.update { HomeUiState.Success(loadedHomes) }

                // Automatisk velg siste bolig hvis ingen er valgt
                if (_selectedHome.value == null && loadedHomes.isNotEmpty()) {
                    _selectedHome.value = loadedHomes.lastOrNull()
                }
            } catch (e: Exception) {
                _homes.update { HomeUiState.Error(message = "Feil ved lasting av boliger", throwable = e) }
            }
        }
    }

    fun selectHome(home: Home) {
        _selectedHome.value = home
    }

    fun getPriceArea(address: String): String {
        val parts = address.split(",").map { it.trim() }
        if (parts.isNotEmpty()) {
            val county = parts.last()
            return PowerPriceArea.entries.find { it.counties.contains(county) }?.name ?: "NO1"
        }
        return PowerPriceArea.NO1.name
    }

    fun saveNewHome(
        address: String,
        latitude: Double,
        longitude: Double,
        roofAreal: String,
        roofAngle: String,
        roofDirection: String
    ) {
        _addingHomeState.update { AddingHomeUiState.Loading }
        viewModelScope.launch {
            try {
                val areal = roofAreal.toDoubleOrNull() ?: 0.0
                val vinkel = roofAngle.toDoubleOrNull() ?: 0.0

                val newHome = Home(
                    address = address,
                    latitude = latitude,
                    longitude = longitude,
                    roofAreal = areal,
                    roofAngle = vinkel,
                    roofDirection = roofDirection,
                    priceArea = getPriceArea(address)
                )
                homeRepo.saveHome(newHome)

                val updatedHomes = homeRepo.getAllHomes()
                _homes.update { HomeUiState.Success(updatedHomes) }

                _selectedHome.value = updatedHomes.lastOrNull()

                _addingHomeState.update { AddingHomeUiState.Saved }

            } catch (e: Exception) {
                _homes.update { HomeUiState.Error(message = "Feil ved lagring av bolig", throwable = e) }
                _addingHomeState.update { AddingHomeUiState.Error(message = "Feil ved lagring av bolig", throwable = e) }
            }
        }
    }

    fun deleteHome(home: Home) {
        _homes.update { HomeUiState.Loading }
        viewModelScope.launch {
            try {
                homeRepo.deleteHome(home)

                val updatedHomes = homeRepo.getAllHomes()
                _homes.update { HomeUiState.Success(updatedHomes) }


                if (_selectedHome.value?.id == home.id) {
                    _selectedHome.value = updatedHomes.lastOrNull()
                }
            } catch (e: Exception) {
                _homes.update { HomeUiState.Error(message = "Feil ved sletting av bolig", throwable = e) }
            }
        }
    }

    fun resetState() {
        _addingHomeState.update{ AddingHomeUiState.Idle }
    }

    fun clearAllAppData() {
        viewModelScope.launch {
            try {
                homeRepo.deleteAllData()
                _homes.value = HomeUiState.Success(emptyList())
                _selectedHome.value = null
            } catch (e: Exception) {
                _homes.value = HomeUiState.Error("Feil ved sletting av alle data", e)
            }
        }
    }
}

sealed class HomeUiState<out T> {
    object Loading : HomeUiState<Nothing>()
    data class Success<out T>(val data: T) : HomeUiState<T>()
    data class Error(val message: String? = null, val throwable: Throwable? = null) : HomeUiState<Nothing>()
    object Idle : HomeUiState<Nothing>()
}

sealed class AddingHomeUiState {
    object Idle : AddingHomeUiState()
    object Loading : AddingHomeUiState()
    object Saved : AddingHomeUiState()
    data class Error(val message: String? = null, val throwable: Throwable? = null) : AddingHomeUiState()
}