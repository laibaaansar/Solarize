package no.uio.ifi.in2000.team39.ui.map

import android.content.Context
import androidx.appcompat.content.res.AppCompatResources
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team39.R
import no.uio.ifi.in2000.team39.data.map.MapLayers
import no.uio.ifi.in2000.team39.data.map.MapRepository
import no.uio.ifi.in2000.team39.model.map.GeocodingResult
import no.uio.ifi.in2000.team39.model.map.MapSettings
import no.uio.ifi.in2000.team39.model.map.SearchState
import org.maplibre.android.annotations.Polygon
import org.maplibre.android.annotations.PolygonOptions
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.Style
import org.maplibre.android.plugins.annotation.Symbol
import org.maplibre.android.plugins.annotation.SymbolManager
import org.maplibre.android.style.layers.Property.ICON_ANCHOR_BOTTOM
import org.maplibre.android.style.layers.Property.NONE
import org.maplibre.android.style.layers.Property.VISIBLE
import org.maplibre.android.style.layers.PropertyFactory.iconAllowOverlap
import org.maplibre.android.style.layers.PropertyFactory.iconAnchor
import org.maplibre.android.style.layers.PropertyFactory.iconIgnorePlacement
import org.maplibre.android.style.layers.PropertyFactory.iconImage
import org.maplibre.android.style.layers.PropertyFactory.iconOffset
import org.maplibre.android.style.layers.PropertyFactory.visibility
import org.maplibre.android.style.layers.SymbolLayer
import org.maplibre.android.style.sources.GeoJsonSource
import javax.inject.Inject

import org.maplibre.android.plugins.annotation.Fill
import org.maplibre.android.plugins.annotation.FillManager
import org.maplibre.android.plugins.annotation.FillOptions

@HiltViewModel
class MapViewModel @Inject constructor(
    private val mapRepository: MapRepository
) : ViewModel() {

    // UI State
    private val _uiState = MutableStateFlow(MapUiState())
    val uiState: StateFlow<MapUiState> = _uiState.asStateFlow()
    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()
    private val _suggestions = MutableStateFlow<List<String>>(emptyList())
    val suggestions: StateFlow<List<String>> = _suggestions.asStateFlow()

    // Map Settings
    val mapSettings = MapSettings()
    private var _mapLayers: MapLayers? = null
    private var mapLibreMap: MapLibreMap? = null

    // Map Initialization
    fun setMapLibreMap(map: MapLibreMap, context: Context) {
        _uiState.update { it.copy(isLoading = true) }
        mapLibreMap = map
        setupMap(context)
    }

    private fun setupMap(context: Context) {
        mapLibreMap?.apply {
            val initialCameraPosition = _uiState.value.cameraPosition ?: CameraPosition.Builder()
                .target(mapSettings.initialPosition)
                .zoom(mapSettings.initialZoom)
                .build()

            moveCamera(CameraUpdateFactory.newCameraPosition(initialCameraPosition))
            setMinZoomPreference(mapSettings.minZoom)
            setMaxZoomPreference(mapSettings.maxZoomOSM)

            addOnCameraIdleListener {
                _uiState.update { currentState ->
                    currentState.copy(cameraPosition = cameraPosition, currentZoom = cameraPosition.zoom)
                }
            }

            setStyle(Style.Builder().fromUri("asset://map/empty.json")) { style ->
                initializeMap(style, context)
                initializeMarkerLayer(style, context)
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun initializeMap(style: Style, context: Context) {
        _mapLayers = mapRepository.initializeMapStyle(style, context, mapSettings)
        updateLayerVisibility(uiState.value.isOsmVisible)
    }

    // Marker Layer Initialization
    private fun initializeMarkerLayer(style: Style, context: Context) {
        val markerSource = GeoJsonSource("marker-source")
        val markerLayer = SymbolLayer("marker-layer", "marker-source").withProperties(
            iconImage("marker-icon"),
            iconAllowOverlap(true),
            iconIgnorePlacement(true),
            iconAnchor(ICON_ANCHOR_BOTTOM),
            iconOffset(arrayOf(0f, -15f))
        )

        style.addSource(markerSource)
        style.addLayer(markerLayer)

        AppCompatResources.getDrawable(context, R.drawable.location)?.let { drawable ->
            val bitmap = drawable.toBitmap(width = 48, height = 48)
            style.addImage("marker-icon", bitmap)
        }
    }

    // Layer Visibility
    private fun updateLayerVisibility(isOsmVisible: Boolean) {
        _mapLayers?.let { layers ->
            layers.osmLayer.setProperties(visibility(if (isOsmVisible) VISIBLE else NONE))
            layers.esriLayer.setProperties(visibility(if (!isOsmVisible) VISIBLE else NONE))

            // Adjust zoom preferences based on active layer
            mapLibreMap?.apply {
                val maxZoom = if (isOsmVisible) mapSettings.maxZoomOSM else mapSettings.maxZoomESRI
                setMinZoomPreference(mapSettings.minZoom)
                setMaxZoomPreference(maxZoom)
            }
        }
    }

    // Layer Toggle with Feedback
    fun toggleLayer(context: Context) {
        val isOsmVisible = !uiState.value.isOsmVisible
        val currentZoom = mapLibreMap?.cameraPosition?.zoom ?: 0.0

        if (!isOsmVisible && currentZoom > mapSettings.maxZoomESRI) {
            _snackbarMessage.value = "Zoom out to view ESRI imagery."
            mapLibreMap?.animateCamera(CameraUpdateFactory.zoomTo(mapSettings.maxZoomESRI))
        }

        _uiState.update { currentState ->
            currentState.copy(isOsmVisible = isOsmVisible).also {
                updateLayerVisibility(isOsmVisible)
            }
        }
    }

    // Clears the current snackbar message
    fun clearSnackbarMessage() {
        _snackbarMessage.value = null
    }

    // Search Functions
    fun fetchSuggestions(query: String) {
        viewModelScope.launch {
            if (query.isBlank()) {
                _suggestions.value = emptyList()
                return@launch
            }
            try {
                val results = mapRepository.getSuggestions(query)
                _suggestions.value = results
            } catch (e: Exception) {
                _suggestions.value = emptyList()
            }
        }
    }

    // Handles the address search and updates the UI state accordingly
    fun searchAddress(address: String) {
        _uiState.update { it.copy(isLoading = true, searchState = SearchState.Loading) }

        viewModelScope.launch {
            try {
                val result = mapRepository.searchAddress(address)
                if (result != null) {
                    handleSearchSuccess(result)
                } else {
                    _uiState.update {
                        it.copy(searchState = SearchState.Error("No results found"), isLoading = false)
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(searchState = SearchState.Error(e.message ?: "Unknown error"), isLoading = false)
                }
            }
        }
    }

    // Handles successful address search results, updating map and marker
    private fun handleSearchSuccess(result: GeocodingResult) {
        val lat = result.lat.toDoubleOrNull() ?: 0.0
        val lon = result.lon.toDoubleOrNull() ?: 0.0
        val location = LatLng(lat, lon)

        // Build the address more reliably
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
        }.ifBlank { "Unknown location" }

        // Update the UI state
        _uiState.update {
            it.copy(
                coordinates = location,
                address = displayName,
                fromSearch = true,
                searchState = SearchState.Success(location),
                isLoading = false
            )
        }

        moveToLocation(location)
        updateMarker()
    }

    private fun moveToLocation(latLng: LatLng) {
        val newCameraPosition = CameraPosition.Builder()
            .target(latLng)
            .zoom(17.0)
            .build()
        _uiState.update { it.copy(cameraPosition = newCameraPosition) }
        mapLibreMap?.animateCamera(CameraUpdateFactory.newCameraPosition(newCameraPosition))
    }

    private fun updateMarker() {
        getMarkerGeoJson()?.let { geoJson ->
            mapLibreMap?.getStyle()?.getSourceAs<GeoJsonSource>("marker-source")?.setGeoJson(geoJson)
        }
    }

    // Generates the GeoJSON representation for the current marker position
    private fun getMarkerGeoJson(): String? {
        return uiState.value.coordinates?.let {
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
    private val drawingSymbols = mutableListOf<Symbol>()
    private var symbolManager: SymbolManager? = null
    private val polygonPoints = mutableListOf<LatLng>()

    fun addPolygonPoint(point: LatLng) {
        polygonPoints.add(point)
    }

    fun removeLastPolygonPoint() {
        if (polygonPoints.isNotEmpty()) {
            polygonPoints.removeAt(polygonPoints.lastIndex)
        }
    }

    fun clearPolygonPoints() {
        polygonPoints.clear()
    }

    fun getCurrentPolygonPoints(): List<LatLng> {
        return polygonPoints
    }

    fun setSymbolManager(manager: SymbolManager) {
        symbolManager = manager
    }

    fun addSymbol(symbol: Symbol) {
        drawingSymbols.add(symbol)
    }


    fun removeLastSymbol() {
        if (drawingSymbols.isNotEmpty()) {
            val lastSymbol = drawingSymbols.removeAt(drawingSymbols.lastIndex)
            symbolManager?.delete(lastSymbol)
        }
    }

    // Clears all symbols (Finish drawing)
    fun clearAllSymbols() {
        symbolManager?.deleteAll()
        drawingSymbols.clear()
    }

    private var drawnPolygon: Polygon? = null

    fun drawPolygon(points: List<LatLng>) {
        mapLibreMap?.let { map ->
            // Remove old polygon
            drawnPolygon?.let { map.removePolygon(it) }

            // Only draw if there are 3+ points
            if (points.size >= 3) {
                val polygonOptions = PolygonOptions()
                    .addAll(points)
                    .fillColor(0x5500FF00) // Semi-transparent green
                    .strokeColor(0xFF00FF00.toInt()) // Solid green border

                drawnPolygon = map.addPolygon(polygonOptions)
            }
        }
    }

    fun clearPolygon() {
        drawnPolygon?.let {
            mapLibreMap?.removePolygon(it)
            drawnPolygon = null
        }
    }

    private var fillManager: FillManager? = null
    private var currentFill: Fill? = null

    fun setFillManager(manager: FillManager) {
        fillManager = manager
    }

    fun drawPolygonWithFill(points: List<LatLng>) {
        // Remove previous fill
        currentFill?.let { fillManager?.delete(it) }

        if (points.size >= 3) {
            val fillOptions = FillOptions()
                .withLatLngs(listOf(points)) // Needs a list of rings
                .withFillColor("#5500FF00") // Green with alpha
                .withFillOpacity(0.5f)

            currentFill = fillManager?.create(fillOptions)
        }
    }

    fun clearFill() {
        currentFill?.let { fillManager?.delete(it) }
        currentFill = null
    }

}