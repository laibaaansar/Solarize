package no.uio.ifi.in2000.team39

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import no.uio.ifi.in2000.team39.ui.theme.Team39Theme
import org.maplibre.android.MapLibre
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import org.maplibre.android.style.layers.PropertyFactory.visibility
import org.maplibre.android.style.layers.RasterLayer
import org.maplibre.android.style.sources.RasterSource
import org.maplibre.android.style.sources.TileSet

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        MapLibre.getInstance(this)
        setContent {
            Team39Theme {
                MapScreen()
            }
        }
    }
}

@Composable
fun MapScreen() {
    val context = LocalContext.current
    val mapView = remember { MapView(context) }
    var isOsmVisible by remember { mutableStateOf(true) } // Holder styr på hvilket kart som vises
    var osmLayer by remember { mutableStateOf<RasterLayer?>(null) }
    var esriLayer by remember { mutableStateOf<RasterLayer?>(null) }

    AndroidView(
        factory = { mapView },
        modifier = Modifier.fillMaxSize(),
        update = { mapView ->
            mapView.getMapAsync { map ->
                map.setStyle(Style.Builder().fromUri("asset://map/empty.json")) { style ->
                    // Legger til OpenStreetMap som bakgrunnskart
                    val osmSource = RasterSource(
                        "osm-source",
                        TileSet("osm-tiles", "https://tile.openstreetmap.org/{z}/{x}/{y}.png"),
                        256
                    )
                    style.addSource(osmSource)

                    val osmLayerInstance = RasterLayer("osm-layer", "osm-source")
                    style.addLayer(osmLayerInstance)
                    osmLayer = osmLayerInstance // Lagrer referanse til laget

                    // Legger til ESRI satellittkart
                    val esriSource = RasterSource(
                        "esri-source",
                        TileSet("esri-tiles", "https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/{z}/{y}/{x}"),
                        256
                    )
                    style.addSource(esriSource)

                    val esriLayerInstance = RasterLayer("esri-layer", "esri-source")
                    style.addLayer(esriLayerInstance)
                    esriLayer = esriLayerInstance // Lagrer referanse til laget

                    // Setter OSM som synlig fra start, skjuler ESRI
                    osmLayerInstance.setProperties(visibility(org.maplibre.android.style.layers.Property.VISIBLE))
                    esriLayerInstance.setProperties(visibility(org.maplibre.android.style.layers.Property.NONE))
                }
            }
        }
    )

    // Oppdaterer synlighet av lagene når knappen trykkes
    LaunchedEffect(isOsmVisible) {
        osmLayer?.setProperties(
            visibility(if (isOsmVisible) org.maplibre.android.style.layers.Property.VISIBLE else org.maplibre.android.style.layers.Property.NONE)
        )
        esriLayer?.setProperties(
            visibility(if (!isOsmVisible) org.maplibre.android.style.layers.Property.VISIBLE else org.maplibre.android.style.layers.Property.NONE)
        )
    }

    // Knapp for å bytte mellom OpenStreetMap og ESRI
    Box(modifier = Modifier.fillMaxSize()) {
        Button(
            onClick = { isOsmVisible = !isOsmVisible }, // Bytter mellom kartene
            modifier = Modifier.padding(16.dp)
        ) {
            Text(if (isOsmVisible) "Bytt til ESRI" else "Bytt til OSM")
        }
    }

    // Sørger for at MapView blir ryddet opp riktig
    DisposableEffect(Unit) {
        mapView.onStart()
        onDispose {
            mapView.onStop()
            mapView.onDestroy()
        }
    }
}
