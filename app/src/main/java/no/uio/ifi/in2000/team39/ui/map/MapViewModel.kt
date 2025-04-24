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


class MapViewModel : ViewModel() {
    val mapSettings = MapSettings() // Henter kartinnstillinger fra dataklasse

    // Holder på koordinater fra siste brukerinteraksjon (f.eks. klikk eller søk)
    private val _coordinates = MutableStateFlow<LatLng?>(null)
    val coordinates: StateFlow<LatLng?> = _coordinates.asStateFlow()

    // Holder på tilstanden til søket (Idle, Loading, Success, Error)
    private val _searchState = MutableStateFlow<SearchState>(SearchState.Idle)
    val searchState: StateFlow<SearchState> = _searchState.asStateFlow()

    // Holder på addresseteksten
    private val _searchAddress = MutableStateFlow<String?>(null)
    val searchAddress: StateFlow<String?> = _searchAddress.asStateFlow()

    private val _fromSearch = MutableStateFlow(false)
    val fromSearch: StateFlow<Boolean> = _fromSearch.asStateFlow()


    // Zoom nivå
    private val _zoom = MutableStateFlow(0.0)
    val zoom: StateFlow<Double> = _zoom.asStateFlow()

    fun updateZoom(value: Double) {
        _zoom.value = value
    }

    // Kart-toggle og visningstilstand
    private val _isOsmVisible = MutableStateFlow(true)
    val isOsmVisible: StateFlow<Boolean> = _isOsmVisible.asStateFlow()

    fun toggleLayer() {
        _isOsmVisible.value = !_isOsmVisible.value
    }

    // Oppdaterer koordinatene manuelt, for eksempel etter klikk på kartet
    fun setTappedLocation(lat: Double, lng: Double) {
        val location = LatLng(lat, lng)
        _coordinates.value = location
        _fromSearch.value = false
    }

    // Utfører søk mot Nominatim geokodingstjeneste basert på adresse. Gir feilmeldinger og oppdaterer UI-tilstand
    fun searchAddress(address: String) {
        viewModelScope.launch {
            _searchState.value = SearchState.Loading
            try {
                val result = geocodeAddress(address)

                if (result != null) {
                    val lat = result.lat.toDouble()
                    val lon = result.lon.toDouble()
                    setTappedLocation(lat, lon)
                    _searchState.value = SearchState.Success(LatLng(lat, lon))
                    //_searchAddress.value = result.displayName
                    //Log.d("Geokoding", "displayName: ${result.displayName}")
                    _fromSearch.value = true

                    val builtAddress = result.displayName ?: buildString {
                        result.address?.let { addr ->
                            listOfNotNull(
                                addr.road,
                                addr.house_number,
                                addr.postcode,
                                addr.city ?: addr.town ?: addr.village,
                                addr.county, // Typ Arendal
                            ).joinTo(this, separator = ", ")
                        }
                    }.ifBlank { null } // Hvis alt er tomt, sett heller null

                    _searchAddress.value = builtAddress
                } else {
                    _searchState.value = SearchState.Error("Kunne ikke finne adressen")
                    _searchAddress.value = null
                }
            } catch (e: Exception) {
                _searchState.value = SearchState.Error("Søkefeil: ${e.message}")
                _searchAddress.value = null
            }
        }
    }

    // Logikk for marker
    fun getMarkerGeoJson(): String? {
        return coordinates.value?.let {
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

sealed interface SearchState {
    data object Idle : SearchState
    data object Loading : SearchState
    data class Success(val coordinates: LatLng) : SearchState
    data class Error(val message: String) : SearchState
}