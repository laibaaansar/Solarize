package no.uio.ifi.in2000.team39.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team39.data.settingsForDatabase.DatabaseRepository
import no.uio.ifi.in2000.team39.model.databaseEntities.Home
import no.uio.ifi.in2000.team39.model.hks.PowerPriceArea
import javax.inject.Inject // BYTTA fra import jakarta.inject.Inject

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
            val loadedHomes = homeRepo.getAllHomes()
            _homes.value = loadedHomes

            // Automatisk velg siste bolig hvis ingen er valgt
            if (_selectedHome.value == null && loadedHomes.isNotEmpty()) {
                _selectedHome.value = loadedHomes.last() // evt. first() hvis du heller vil ha første
            }
        }
    }

    // Velger en bolig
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
                roofDirection = roofDirection,
                priceArea = getPriceArea(address)
            )
            homeRepo.saveHome(newHome)
            //Hent alle boliger på nytt
            val updatedHomes = homeRepo.getAllHomes()
            _homes.value = updatedHomes

            //Sett den nyeste som valgt bolig
            _selectedHome.value = updatedHomes.last()
        }
    }

    fun deleteHome(home: Home) {
        viewModelScope.launch {
            //slett bolig fra databasen
            homeRepo.deleteHome(home)

            // Last oppdatert liste
            val updatedHomes = homeRepo.getAllHomes()
            _homes.value = updatedHomes

            // Nullstill valgt bolig hvis den ble slettet
            if (_selectedHome.value?.id == home.id) {
                _selectedHome.value = updatedHomes.lastOrNull()
            }
        }
    }


}