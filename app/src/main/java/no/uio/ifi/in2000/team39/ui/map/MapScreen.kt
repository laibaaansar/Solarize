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
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.runtime.Composable // Compose: State og livssyklus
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
import androidx.core.graphics.drawable.toBitmap

// Debugging
import android.util.Log // For LogCat
import androidx.appcompat.content.res.AppCompatResources
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.collectAsState
import no.uio.ifi.in2000.team39.R
import org.maplibre.android.style.layers.PropertyFactory.iconAllowOverlap
import org.maplibre.android.style.layers.PropertyFactory.iconIgnorePlacement
import org.maplibre.android.style.layers.PropertyFactory.iconImage
import org.maplibre.android.style.layers.SymbolLayer
import org.maplibre.android.style.sources.GeoJsonSource

//import no.uio.ifi.in2000.team39.ui.solar.SolarUIState
//import no.uio.ifi.in2000.team39.ui.solar.SolarViewModel

// Forslag til forbedring: del opp kode i mindre biter så det blir mer modulært

// Viser hele kartskjermen
@Composable
fun MapScreen(navController: NavHostController) {
    val mapViewModel: MapViewModel = viewModel()
    //val solarViewModel: SolarViewModel = viewModel()
    val mapSettings = mapViewModel.mapSettings
    val keyboardController = LocalSoftwareKeyboardController.current
    var searchQuery by remember { mutableStateOf("") }

    val searchState by mapViewModel.searchState.collectAsState()
    //val solarUIState by solarViewModel.solarUiState.collectAsState()
    val coordinates by mapViewModel.coordinates.collectAsState()
    val displayName by mapViewModel.searchAddress.collectAsState()
    val fromSearch by mapViewModel.fromSearch.collectAsState()
    val isOsmVisible by mapViewModel.isOsmVisible.collectAsState()


    var osmLayer by remember { mutableStateOf<RasterLayer?>(null) }
    var esriLayer by remember { mutableStateOf<RasterLayer?>(null) }
    val currentZoom by mapViewModel.zoom.collectAsState()

    // Kamera-zoom
    val mapLibreMapRef = remember { mutableStateOf<org.maplibre.android.maps.MapLibreMap?>(null) }

    // Håndter koordinatendringer
    LaunchedEffect(coordinates) {
        val map = mapLibreMapRef.value

        // Zoom kun etter søk
        if (fromSearch) {
            coordinates?.let { latLng ->
                map?.animateCamera(
                    CameraUpdateFactory.newLatLngZoom(latLng, 14.0)
                )
            }
        }

        // Vis markør uansett (søk eller klikk)
        mapViewModel.getMarkerGeoJson()?.let { geoJson ->
            map?.getStyle()?.getSourceAs<GeoJsonSource>("marker-source")?.setGeoJson(geoJson)
        }

    }

    // holmliaViser MapView i Compose gjennom AndroidView
    AndroidView(
        factory = { context ->
            MapView(context).apply {
                getMapAsync { map ->
                    mapLibreMapRef.value = map

                    // Kamera starter i posisjon og zoom definert i MapSettings
                    val cameraPosition = CameraPosition.Builder()
                        .target(mapSettings.initialPosition)
                        .zoom(mapSettings.initialZoom)
                        .build()

                    map.moveCamera(CameraUpdateFactory.newCameraPosition(cameraPosition))
                    map.setMinZoomPreference(mapSettings.minZoom)
                    map.setMaxZoomPreference(mapSettings.maxZoom)

                    // Oppdaterer zoom-nivå når brukeren endrer det
                    map.addOnCameraIdleListener {
                        mapViewModel.updateZoom(map.cameraPosition.zoom)
                    }

                    // Håndterer trykk på kartet
                    map.addOnMapClickListener { point ->
                        mapViewModel.setTappedLocation(point.latitude, point.longitude)
                        true
                    }

                    // Setter opp kartstil og kartlag (OSM og ESRI)
                    map.setStyle(Style.Builder().fromUri("asset://map/empty.json")) { style ->
                        val (osm, esri) = setupRasterLayers(style, context)
                        osmLayer = osm
                        esriLayer = esri

                        setupMarkerLayer(style, context)

                        osm.setProperties(visibility(VISIBLE))
                        esri.setProperties(visibility(NONE))
                    }
                }
            }
        },
        modifier = Modifier.fillMaxSize()
    )

    // Endrer synligheten til kartlagene basert på valgt type
    LaunchedEffect(isOsmVisible) {
        osmLayer?.setProperties(visibility(if (isOsmVisible) VISIBLE else NONE))
        esriLayer?.setProperties(visibility(if (!isOsmVisible) VISIBLE else NONE))
    }

    // UI-elementer over kartet
    Box(modifier = Modifier.fillMaxSize()) {

        // Øverste del: Søkefelt, søkeknapp og resultater
        SearchBar(
            query = searchQuery,
            onQueryChange = { searchQuery = it },
            onSearch = { mapViewModel.searchAddress(searchQuery) },
            searchState = searchState,
            displayName = displayName
        )

        /*
        // Viser solproduksjon basert på koordinater
        when (solarUIState) {
            is SolarUIState.Loading -> {
                if (coordinates != null) {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .padding(top = 8.dp)
                            .align(Alignment.CenterHorizontally)
                    )
                }
            }

            is SolarUIState.Success -> {
                Text(
                    text = "Årlig produksjon: ${(solarUIState as SolarUIState.Success).result} kWh",
                    modifier = Modifier
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .align(Alignment.CenterHorizontally)
                )
            }

            is SolarUIState.Error -> {
                Text(
                    text = "Feil: ${(solarUIState as SolarUIState.Error).message}",
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .align(Alignment.CenterHorizontally)
                )
            }
        }

         */

        // Nederst: Bytte karttype, vise koordinater og zoom-nivå
        Column(
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {

            LayerToggleButton(
                isOsmVisible = isOsmVisible,
                onToggle = { mapViewModel.toggleLayer() }
            )

            val tapped = coordinates

            tapped?.let {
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
}

@Composable
fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    searchState: SearchState,
    displayName: String?
) {
    val keyboardController = LocalSoftwareKeyboardController.current

    Column(
        modifier = Modifier
            .padding(top = 32.dp)
            .fillMaxWidth()
    ) {
        // UI for adresse-søk – tekstfelt og søkeknapp
        TextField(
            value = query,
            onValueChange = onQueryChange,
            label = { Text("Søk adresse") },
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .fillMaxWidth()
        )

        Button(
            onClick = {
                if (query.isNotBlank()) {
                    onSearch()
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
                text = (searchState as SearchState.Error).message,
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .align(Alignment.CenterHorizontally)
            )
        }
    }
}

@Composable
fun LayerToggleButton(
    isOsmVisible: Boolean,
    onToggle: () -> Unit
) {
    Button(
        onClick = onToggle,
        modifier = Modifier
            .padding(16.dp)
            .fillMaxWidth()
            .wrapContentWidth(Alignment.CenterHorizontally)
    ) {
        Text(if (isOsmVisible) "Bytt til ESRI" else "Bytt til OSM")
    }
}

fun setupRasterLayers(
    style: Style,
    context: android.content.Context
): Pair<RasterLayer, RasterLayer> {
    // Kilde til OSM
    val osmSource = RasterSource(
        "osm-source",
        TileSet(
            "osm-tiles",
            "https://tile.openstreetmap.org/{z}/{x}/{y}.png"
        ),
        256
    )

    // Kilde til ESRI
    val esriSource = RasterSource(
        "esri-source",
        TileSet(
            "esri-tiles",
            "https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/{z}/{y}/{x}"
        ),
        256
    )

    // Selve kartlagene
    val osmLayer = RasterLayer("osm-layer", "osm-source")
    val esriLayer = RasterLayer("esri-layer", "esri-source")

    // Legg til i stil
    style.addSource(osmSource)
    style.addLayer(osmLayer)

    style.addSource(esriSource)
    style.addLayer(esriLayer)

    return Pair(osmLayer, esriLayer)
}

fun setupMarkerLayer(style: Style, context: android.content.Context) {
    val markerSource = GeoJsonSource("marker-source")
    val markerLayer = SymbolLayer("marker-layer", "marker-source").withProperties(
        iconImage("marker-icon"),
        iconAllowOverlap(true),
        iconIgnorePlacement(true)
    )

    style.addSource(markerSource)
    style.addLayer(markerLayer)

    val drawable = AppCompatResources.getDrawable(context, R.drawable.location)
    val bitmap = drawable?.toBitmap(width = 96, height = 96)
    if (bitmap != null) {
        style.addImage("marker-icon", bitmap)
    }
}