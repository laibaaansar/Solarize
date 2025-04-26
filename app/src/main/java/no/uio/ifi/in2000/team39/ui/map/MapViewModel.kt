// ViewModel

package no.uio.ifi.in2000.team39.ui.map
import android.util.Log
import androidx.compose.runtime.State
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

import no.uio.ifi.in2000.team39.model.map.SearchState



class MapViewModel : ViewModel() {
    val mapSettings = MapSettings() // Henter kartinnstillinger fra dataklasse

    private val _uiState = MutableStateFlow(MapUiState())
    val uiState: StateFlow<MapUiState> = _uiState.asStateFlow()

    // Holder på koordinater fra siste brukerinteraksjon (f.eks. klikk eller søk)
    //private val _coordinates = MutableStateFlow<LatLng?>(null)
    //val coordinates: StateFlow<LatLng?> = _coordinates.asStateFlow()

    // Holder på tilstanden til søket (Idle, Loading, Success, Error)
    //private val _searchState = MutableStateFlow<SearchState>(SearchState.Idle)
    //val searchState: StateFlow<SearchState> = _searchState.asStateFlow()

    // Holder på addresseteksten
    //private val _searchAddress = MutableStateFlow<String?>(null)
    //val searchAddress: StateFlow<String?> = _searchAddress.asStateFlow()

   // private val _fromSearch = MutableStateFlow(false)
    //val fromSearch: StateFlow<Boolean> = _fromSearch.asStateFlow()


    // Zoom nivå
    //private val _zoom = MutableStateFlow(0.0)
    //val zoom: StateFlow<Double> = _zoom.asStateFlow()

    fun updateZoom(value: Double) {
        _uiState.value = _uiState.value.copy(zoom = value)
    }

    // Kart-toggle og visningstilstand
    //private val _isOsmVisible = MutableStateFlow(true)
    //val isOsmVisible: StateFlow<Boolean> = _isOsmVisible.asStateFlow()

    fun toggleLayer() {
        val current = _uiState.value.isOsmVisible
        _uiState.value = _uiState.value.copy(isOsmVisible = !current)
    }

    // Oppdaterer koordinatene manuelt, for eksempel etter klikk på kartet
    fun setTappedLocation(lat: Double, lng: Double) {
        val location = LatLng(lat, lng)
        _uiState.value = _uiState.value.copy(
            coordinates = location,
            isLoading = false,
            errorMessage = null
        )
        //_coordinates.value = location
        //_fromSearch.value = false
    }

    // Utfører søk mot Nominatim geokodingstjeneste basert på adresse. Gir feilmeldinger og oppdaterer UI-tilstand
    fun searchAddress(address: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

            try {
                val result = geocodeAddress(address)
                if (result != null) {
                    val lat = result.lat.toDouble()
                    val lon = result.lon.toDouble()
                    val location = LatLng(lat, lon)

                    val displayName = result.displayName ?: buildString {
                        result.address?.let { addr ->
                            listOfNotNull(
                                addr.road,
                                addr.house_number,
                                addr.postcode,
                                addr.city ?: addr.town ?: addr.village,
                                addr.county
                            ).joinTo(this, ", ")
                        }
                    }.ifBlank { null }

                    _uiState.value = _uiState.value.copy(
                        coordinates = location,
                        address = displayName,
                        isLoading = false,
                        errorMessage = null,
                        fromSearch = true
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        errorMessage = "Kunne ikke finne adressen",
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Søkefeil: ${e.message}",
                    isLoading = false
                )
            }
        }
    }


    // Logikk for marker
    fun getMarkerGeoJson(): String? {
        val coord = _uiState.value.coordinates
        return coord?.let {
            """
        {
          "type": "Feature",
          "geometry": {
            "type": "Point",
            "coordinates": [${it.longitude}, ${it.latitude}]
          }
        }
        """.trimIndent()
        }
    }

}

/*
sealed interface SearchState {
    data object Idle : SearchState
    data object Loading : SearchState
    data class Success(val coordinates: LatLng) : SearchState
    data class Error(val message: String) : SearchState
}

 */