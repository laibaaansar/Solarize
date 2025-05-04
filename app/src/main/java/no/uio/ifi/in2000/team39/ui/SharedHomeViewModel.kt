package no.uio.ifi.in2000.team39.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team39.data.settingsForDatabase.DatabaseRepository
import no.uio.ifi.in2000.team39.model.databaseEntities.Home

@HiltViewModel
class SharedHomeViewModel @Inject constructor(
    private val homeRepo: DatabaseRepository
) : ViewModel() {

    private val _homes = MutableStateFlow<List<Home>>(emptyList())
    val homes: StateFlow<List<Home>> = _homes.asStateFlow()

    private val _selectedHome = MutableStateFlow<Home?>(null)
    val selectedHome: StateFlow<Home?> = _selectedHome.asStateFlow()

    // Laster alle boliger fra databasen
    fun loadHomes() {
        viewModelScope.launch {
            _homes.value = homeRepo.getAllHomes()
        }
    }

    // Velger en bolig
    fun selectHome(home: Home) {
        _selectedHome.value = home
    }

    // Lagrer en ny bolig
    fun saveNewHome(
        address: String,
        latitude: Double,
        longitude: Double,
        roofAreal: String,
        roofAngle: String,
        roofDirection: String
    ) {
        viewModelScope.launch {
            // Konverter String input fra UI til Double
            val areal = roofAreal.toDoubleOrNull() ?: 0.0
            val vinkel = roofAngle.toDoubleOrNull() ?: 0.0

            val newHome = Home(
                address = address,
                latitude = latitude,
                longitude = longitude,
                roofAreal = areal,
                roofAngle = vinkel,
                roofDirection = roofDirection
            )
            homeRepo.saveHome(newHome)
        }
    }
}