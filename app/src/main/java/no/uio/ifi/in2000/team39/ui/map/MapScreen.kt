package no.uio.ifi.in2000.team39.ui.map

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.navigation.NavHostController
import no.uio.ifi.in2000.team39.model.map.SearchState
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import org.maplibre.android.style.layers.Property.VISIBLE
import org.maplibre.android.style.layers.Property.NONE
import org.maplibre.android.style.layers.PropertyFactory.visibility
import org.maplibre.android.style.sources.GeoJsonSource

@Composable
fun MapScreen(
    navController: NavHostController,
    mapViewModel: MapViewModel
) {
    val uiState by mapViewModel.uiState.collectAsState()
    val keyboardController = LocalSoftwareKeyboardController.current
    var searchQuery by remember { mutableStateOf("") }

    Box(modifier = Modifier.fillMaxSize()) {
        MapViewComponent(
            mapViewModel = mapViewModel,
            onMapClick = { lat, lng ->
                mapViewModel.setTappedLocation(lat, lng)
            }
        )

        SearchBar(
            query = searchQuery,
            onQueryChange = { searchQuery = it },
            onSearch = {
                if (searchQuery.isNotBlank()) {
                    mapViewModel.searchAddress(searchQuery)
                    keyboardController?.hide()
                }
            },
            searchState = uiState.searchState,
            displayName = uiState.address,
            modifier = Modifier.align(Alignment.TopCenter)
        )

        MapControls(
            isOsmVisible = uiState.isOsmVisible,
            onToggleLayer = { mapViewModel.toggleLayer() },
            coordinates = uiState.coordinates,
            currentZoom = uiState.currentZoom,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
private fun MapViewComponent(
    mapViewModel: MapViewModel,
    onMapClick: (Double, Double) -> Unit,
    modifier: Modifier = Modifier
) {
    val mapLibreMapRef = remember { mutableStateOf<org.maplibre.android.maps.MapLibreMap?>(null) }
    val uiState by mapViewModel.uiState.collectAsState()

    LaunchedEffect(uiState.coordinates) {
        val map = mapLibreMapRef.value
        if (uiState.fromSearch) {
            uiState.coordinates?.let { latLng ->
                map?.animateCamera(
                    CameraUpdateFactory.newLatLngZoom(latLng, 14.0)
                )
            }
        }

        mapViewModel.getMarkerGeoJson()?.let { geoJson ->
            map?.getStyle()?.getSourceAs<GeoJsonSource>("marker-source")?.setGeoJson(geoJson)
        }
    }

    AndroidView(
        factory = { context ->
            MapView(context).apply {
                getMapAsync { map ->
                    mapLibreMapRef.value = map
                    val cameraPosition = CameraPosition.Builder()
                        .target(mapViewModel.mapSettings.initialPosition)
                        .zoom(mapViewModel.mapSettings.initialZoom)
                        .build()

                    map.moveCamera(CameraUpdateFactory.newCameraPosition(cameraPosition))
                    map.setMinZoomPreference(mapViewModel.mapSettings.minZoom)
                    map.setMaxZoomPreference(mapViewModel.mapSettings.maxZoom)

                    map.addOnCameraIdleListener {
                        mapViewModel.updateZoom(map.cameraPosition.zoom)
                    }

                    map.addOnMapClickListener { point ->
                        onMapClick(point.latitude, point.longitude)
                        true
                    }

                    map.setStyle(Style.Builder().fromUri("asset://map/empty.json")) { style ->
                        mapViewModel.initializeMap(style, context)
                    }
                }
            }
        },
        modifier = modifier.fillMaxSize()
    )
}

@Composable
private fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    searchState: SearchState,
    displayName: String?,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.padding(top = 32.dp)) {
        TextField(
            value = query,
            onValueChange = onQueryChange,
            label = { Text("Søk adresse") },
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .fillMaxWidth()
        )

        Button(
            onClick = onSearch,
            enabled = searchState !is SearchState.Loading,
            modifier = Modifier
                .padding(16.dp)
                .align(Alignment.CenterHorizontally)
        ) {
            when (searchState) {
                is SearchState.Loading -> CircularProgressIndicator()
                else -> Text("Søk")
            }
        }

        if (!displayName.isNullOrBlank()) {
            Text(
                text = "Adresse: $displayName",
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .align(Alignment.CenterHorizontally)
            )
        }

        if (searchState is SearchState.Error) {
            Text(
                text = searchState.message,
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .align(Alignment.CenterHorizontally)
            )
        }
    }
}

@Composable
private fun MapControls(
    isOsmVisible: Boolean,
    onToggleLayer: () -> Unit,
    coordinates: LatLng?,
    currentZoom: Double,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Button(
            onClick = onToggleLayer,
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
                .wrapContentWidth(Alignment.CenterHorizontally)
        ) {
            Text(if (isOsmVisible) "Bytt til ESRI" else "Bytt til OSM")
        }

        coordinates?.let {
            Text(
                text = "Lat: %.5f".format(it.latitude),
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .align(Alignment.CenterHorizontally)
            )
            Text(
                text = "Lng: %.5f".format(it.longitude),
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .align(Alignment.CenterHorizontally)
            )
        }

        Text(
            text = "Zoom-nivå: %.2f".format(currentZoom),
            modifier = Modifier
                .padding(bottom = 16.dp)
                .align(Alignment.CenterHorizontally)
        )
    }
}