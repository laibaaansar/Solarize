// ViewModel

package no.uio.ifi.in2000.team39.ui.map
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team39.data.map.geocodeAddress
import no.uio.ifi.in2000.team39.model.map.MapSettings
import org.maplibre.android.geometry.LatLng


class MapViewModel : ViewModel() {
    val mapSettings = MapSettings() // Henter kartinnstillinger fra dataklasse

    var isOsmVisible by mutableStateOf(true) // Tilstand: Skal OSM være synlig? (true = OSM, false = ESRI)
        private set

    fun toggleLayer() { // Funksjon for å bytte mellom OSM og ESRI
        isOsmVisible = !isOsmVisible
    }

    var tappedLocation by mutableStateOf<LatLng?>(null) // Koordinatene der brukeren trykket på kartet, null hvis ingen trykk enda
        private set

    fun setTappedLocation(lat: Double, lng: Double) {
        tappedLocation = LatLng(lat, lng)
        _coordinates.value = LatLng(lat, lng)
    }

    private val _coordinates = MutableStateFlow<LatLng?>(null)
    val coordinates: StateFlow<LatLng?> = _coordinates.asStateFlow()

    private val _searchState = MutableStateFlow<SearchState>(SearchState.Idle)
    val searchState: StateFlow<SearchState> = _searchState.asStateFlow()

    fun searchAddress(address: String) {
        viewModelScope.launch {
            _searchState.value = SearchState.Loading
            try {
                val result = geocodeAddress(address)
                if (result != null) {
                    val (lat, lng) = result
                    setTappedLocation(lat, lng)
                    _searchState.value = SearchState.Success(LatLng(lat, lng))
                } else {
                    _searchState.value = SearchState.Error("Kunne ikke finne adressen")
                }
            } catch (e: Exception) {
                _searchState.value = SearchState.Error("Søkefeil: ${e.message}")
            }
        }
    }
}
data class LatLng(
    val latitude: Double,
    val longitude: Double
)

sealed interface SearchState {
    data object Idle : SearchState
    data object Loading : SearchState
    data class Success(val coordinates: LatLng) : SearchState
    data class Error(val message: String) : SearchState
}