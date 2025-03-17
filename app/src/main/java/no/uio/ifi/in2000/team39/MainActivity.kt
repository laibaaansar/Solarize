package no.uio.ifi.in2000.team39

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import no.uio.ifi.in2000.team39.ui.theme.Team39Theme
import org.maplibre.android.MapLibre
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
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
    var mapView by remember { mutableStateOf<MapView?>(null) }

    AndroidView(
        factory = { context ->
            MapView(context).apply {
                mapView = this
                this.getMapAsync { map ->
                    map.setStyle(Style.Builder().fromUri("asset://map/empty.json")) { style ->
                        // Legg til OpenStreetMap som basekart
                        val osmSource = RasterSource(
                            "osm-source", // Source ID
                            TileSet("osm-tiles", "https://tile.openstreetmap.org/{z}/{x}/{y}.png"), // OpenStreetMap tile URL
                            256 // Tile size
                        )
                        style.addSource(osmSource)

                        val osmLayer = RasterLayer(
                            "osm-layer", // Layer ID
                            "osm-source" // Source ID
                        )
                        style.addLayer(osmLayer)

                        // Legg til ESRI World Imagery som et tile layer
                        val esriSource = RasterSource(
                            "esri-source", // Source ID
                            TileSet("esri-tiles", "https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/{z}/{y}/{x}"), // ESRI tile URL
                            256 // Tile size
                        )
                        style.addSource(esriSource)

                        val esriLayer = RasterLayer(
                            "esri-layer", // Layer ID
                            "esri-source" // Source ID
                        )
                        style.addLayer(esriLayer)
                    }
                }
            }
        },
        modifier = Modifier.fillMaxSize()
    )


    DisposableEffect(Unit) {
        onDispose {
            mapView?.onDestroy()
        }
    }
}