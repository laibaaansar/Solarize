// View

package no.uio.ifi.in2000.team39.ui.map

import androidx.lifecycle.viewmodel.compose.viewModel // Viewmodel
import androidx.compose.foundation.layout.Box // Compose UI: Layout
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button // Compose UI: Material3
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.ui.Alignment // Compose UI: Diverse
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.runtime.Composable // Compose: State og livssyklus
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.viewinterop.AndroidView // AndroidView
import androidx.navigation.NavHostController // Navigation
import org.maplibre.android.maps.MapView // MapLibre
import org.maplibre.android.maps.Style
import org.maplibre.android.style.layers.PropertyFactory.visibility
import org.maplibre.android.style.layers.RasterLayer
import org.maplibre.android.style.sources.RasterSource
import org.maplibre.android.style.sources.TileSet
import org.maplibre.android.style.layers.Property.*
import org.maplibre.android.camera.CameraPosition // MapLibre for å velge hvor kameraet starter

import org.maplibre.android.camera.CameraUpdateFactory

// Debugging
import android.util.Log // For LogCat
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.collectAsState
import no.uio.ifi.in2000.team39.ui.solar.SolarUIState
import no.uio.ifi.in2000.team39.ui.solar.SolarViewModel

// Forslag til forbedring: del opp kode i mindre biter så det blir mer modulært

// Viser hele kartskjermen
@Composable
fun MapScreen(navController: NavHostController) {
    val mapViewModel: MapViewModel = viewModel()
    val solarViewModel: SolarViewModel = viewModel()
    val mapSettings = mapViewModel.mapSettings
    val isOsmVisible = mapViewModel.isOsmVisible

    val keyboardController = LocalSoftwareKeyboardController.current
    var searchQuery by remember { mutableStateOf("") }

    val searchState by mapViewModel.searchState.collectAsState()
    val solarUIState by solarViewModel.solarUiState.collectAsState()
    val coordinates by mapViewModel.coordinates.collectAsState()

    var osmLayer by remember { mutableStateOf<RasterLayer?>(null) }
    var esriLayer by remember { mutableStateOf<RasterLayer?>(null) }
    val currentZoom = remember { mutableStateOf(0.0) }

    // Håndter koordinatendringer
    LaunchedEffect(coordinates) {
        coordinates?.let { latLng ->
            solarViewModel.loadProduction(latLng.latitude, latLng.longitude)
        }
    }

    // Viser MapView i Compose gjennom AndroidView
    AndroidView(
        factory = { context ->
            MapView(context).apply {
                getMapAsync { map ->
                    val cameraPosition = CameraPosition.Builder()
                        .target(mapSettings.initialPosition)
                        .zoom(mapSettings.initialZoom)
                        .build()
                    map.moveCamera(CameraUpdateFactory.newCameraPosition(cameraPosition))

                    map.setMinZoomPreference(mapSettings.minZoom)
                    map.setMaxZoomPreference(mapSettings.maxZoom)

                    map.addOnCameraIdleListener {
                        currentZoom.value = map.cameraPosition.zoom
                    }

                    map.addOnMapClickListener { point ->
                        mapViewModel.setTappedLocation(point.latitude, point.longitude)
                        true
                    }

                    map.setStyle(Style.Builder().fromUri("asset://map/empty.json")) { style ->
                        val osmSource = RasterSource(
                            "osm-source",
                            TileSet("osm-tiles", "https://tile.openstreetmap.org/{z}/{x}/{y}.png"),
                            256
                        )
                        val osmLayerInstance = RasterLayer("osm-layer", "osm-source")

                        val esriSource = RasterSource(
                            "esri-source",
                            TileSet("esri-tiles", "https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/{z}/{y}/{x}"),
                            256
                        )
                        val esriLayerInstance = RasterLayer("esri-layer", "esri-source")

                        style.addSource(osmSource)
                        style.addLayer(osmLayerInstance)
                        osmLayer = osmLayerInstance

                        style.addSource(esriSource)
                        style.addLayer(esriLayerInstance)
                        esriLayer = esriLayerInstance

                        osmLayerInstance.setProperties(visibility(VISIBLE))
                        esriLayerInstance.setProperties(visibility(NONE))
                    }
                }
            }
        },
        modifier = Modifier.fillMaxSize()
    )

    // Oppdater synlighet av kartlag
    LaunchedEffect(isOsmVisible) {
        osmLayer?.setProperties(visibility(if (isOsmVisible) VISIBLE else NONE))
        esriLayer?.setProperties(visibility(if (!isOsmVisible) VISIBLE else NONE))
    }

    // Overlay med UI-elementer
    Box(modifier = Modifier.fillMaxSize()) {
        // ØVERST: Søkefelt + søkeknapp
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 32.dp)
        ) {
            TextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Søk adresse") },
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth()
            )

            Button(
                onClick = {
                    if (searchQuery.isNotBlank()) {
                        mapViewModel.searchAddress(searchQuery)
                        keyboardController?.hide()
                    }
                },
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

            // Vis søkestatus
            when (searchState) {
                is SearchState.Error -> {
                    Text(
                        text = (searchState as SearchState.Error).message,
                        modifier = Modifier.padding(horizontal = 16.dp)
                            .align(Alignment.CenterHorizontally)
                    )
                }
                else -> {}
            }

            // Vis solproduksjonsdata
            when (solarUIState) {
                is SolarUIState.Loading -> {
                    if (coordinates != null) {
                        CircularProgressIndicator(modifier = Modifier.padding(top = 8.dp).align(Alignment.CenterHorizontally))

                    }
                }
                is SolarUIState.Success -> {
                    Text(
                        text = "Årlig produksjon: ${(solarUIState as SolarUIState.Success).result} kWh",
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            .align(Alignment.CenterHorizontally)
                    )
                }
                is SolarUIState.Error -> {
                    Text(
                        text = "Feil: ${(solarUIState as SolarUIState.Error).message}",
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
        }

        // NEDERST: Karttype-knapp og koordinater
        Column(
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Button(
                onClick = { mapViewModel.toggleLayer() },
                modifier = Modifier
                    .padding(16.dp)
                    .align(Alignment.CenterHorizontally)
            ) {
                Text(if (isOsmVisible) "Bytt til ESRI" else "Bytt til OSM")
            }

            val tapped = mapViewModel.tappedLocation

            Text(
                text = tapped?.latitude?.let { "Lat: %.5f".format(it) } ?: "",
                modifier = Modifier
                    .padding(start = 16.dp, end = 16.dp, top = 16.dp)
                    .align(Alignment.CenterHorizontally)
            )

            Text(
                text = tapped?.longitude?.let { "Lng: %.5f".format(it) } ?: "",
                modifier = Modifier
                    .padding(start = 16.dp, end = 16.dp)
                    .align(Alignment.CenterHorizontally)
            )

            Text(
                text = "Zoom-nivå: %.2f".format(currentZoom.value),
                modifier = Modifier
                    .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
                    .align(Alignment.CenterHorizontally)

            )
        }
    }
}