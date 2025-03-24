package no.uio.ifi.in2000.team39.map

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.navigation.NavHostController
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import org.maplibre.android.style.layers.PropertyFactory.visibility
import org.maplibre.android.style.layers.RasterLayer
import org.maplibre.android.style.sources.RasterSource
import org.maplibre.android.style.sources.TileSet


@Composable
fun MapScreen(navController: NavHostController) {
    val context = LocalContext.current
    val mapView = remember { MapView(context) }
    var isOsmVisible by remember { mutableStateOf(true) }
    var osmLayer by remember { mutableStateOf<RasterLayer?>(null) }
    var esriLayer by remember { mutableStateOf<RasterLayer?>(null) }

    AndroidView(
        factory = { mapView },
        modifier = Modifier.fillMaxSize(),
        update = { mapView ->
            mapView.getMapAsync { map ->
                map.setStyle(Style.Builder().fromUri("asset://map/empty.json")) { style ->
                    val osmSource = RasterSource(
                        "osm-source",
                        TileSet("osm-tiles", "https://tile.openstreetmap.org/{z}/{x}/{y}.png"),
                        256
                    )
                    style.addSource(osmSource)
                    val osmLayerInstance = RasterLayer("osm-layer", "osm-source")
                    style.addLayer(osmLayerInstance)
                    osmLayer = osmLayerInstance

                    val esriSource = RasterSource(
                        "esri-source",
                        TileSet("esri-tiles", "https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/{z}/{y}/{x}"),
                        256
                    )
                    style.addSource(esriSource)
                    val esriLayerInstance = RasterLayer("esri-layer", "esri-source")
                    style.addLayer(esriLayerInstance)
                    esriLayer = esriLayerInstance

                    // Start med OSM synlig og ESRI skjult
                    osmLayerInstance.setProperties(visibility(org.maplibre.android.style.layers.Property.VISIBLE))
                    esriLayerInstance.setProperties(visibility(org.maplibre.android.style.layers.Property.NONE))
                }
            }
        }
    )


    LaunchedEffect(isOsmVisible) {
        osmLayer?.setProperties(
            visibility(if (isOsmVisible) org.maplibre.android.style.layers.Property.VISIBLE else org.maplibre.android.style.layers.Property.NONE)
        )
        esriLayer?.setProperties(
            visibility(if (!isOsmVisible) org.maplibre.android.style.layers.Property.VISIBLE else org.maplibre.android.style.layers.Property.NONE)
        )
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
        Column {
            Button(
                onClick = { isOsmVisible = !isOsmVisible },
                modifier = Modifier.padding(16.dp)
            ) {
                Text(if (isOsmVisible) "Bytt til ESRI" else "Bytt til OSM")
            }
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
