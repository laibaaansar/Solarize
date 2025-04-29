package no.uio.ifi.in2000.team39.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team39.data.home.HomeRepository
import no.uio.ifi.in2000.team39.model.room.Home
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject

//Laster alle boliger fra databasen.
//Lar brukeren velge hvilken bolig de vil se på via dropdown.
//Holder styr på valgt bolig, og gjør den tilgjengelig for flere skjermer samtidig.

//I UserProfileScreen:
//Dropdown-menyen for boliger kan bruke data fra SharedHomeViewModel.homes
//Når brukeren velger en bolig → selectedHome blir oppdatert
class SharedHomeViewModel  @Inject constructor(
    private val homeRepo: HomeRepository) : ViewModel() {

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
    fun saveHome(home: Home) {
        viewModelScope.launch {
            homeRepo.saveHome(home)
            loadHomes() // Oppdater listen etter lagring
        }
    }
}


//hvordan bruke appdatabase i appen i, typisk i mainacitivity eksempel
/*
val db = Room.databaseBuilder(
    applicationContext,
    AppDatabase::class.java,
    "app_database"
).build()

val homeRepository = HomeRepository(db.homeDao())
*/