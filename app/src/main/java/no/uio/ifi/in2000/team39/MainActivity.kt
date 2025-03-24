package no.uio.ifi.in2000.team39

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.navigation.NavHostController
import androidx.navigation.compose.*
import androidx.navigation.compose.rememberNavController
import no.uio.ifi.in2000.team39.ui.theme.Team39Theme
import no.uio.ifi.in2000.team39.ui.userprofile.UserProfileScreen
import org.maplibre.android.MapLibre
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import org.maplibre.android.style.layers.PropertyFactory.visibility
import org.maplibre.android.style.layers.RasterLayer
import org.maplibre.android.style.sources.RasterSource
import org.maplibre.android.style.sources.TileSet
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Star
import androidx.compose.ui.graphics.Color

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        MapLibre.getInstance(this)
        setContent {
            Team39Theme {
                AppNavigation()
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    Scaffold(
        bottomBar = { BottomNavigationBar(navController) }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = "mapScreen",
            modifier = Modifier.padding(paddingValues)
        ) {
            composable("mapScreen") { MapScreen(navController) }
            composable("userProfile") { UserProfileScreen() }
        }
    }
}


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



@Composable
fun BottomNavigationBar(navController: NavHostController) { // skal være felles i appen, ikon endrer farge aktiv/inaktiv

    val backStackEntry = navController.currentBackStackEntryAsState() // Får nåværende rute dynamisk
    val currentRoute = backStackEntry.value?.destination?.route

    val activeColor = Color(0xFF888C89) // Blå når aktiv
    val inactiveColor = Color.Black // Svart når inaktiv

    BottomAppBar(
        containerColor = Color.White
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            IconButton(
                onClick = {
                    if (currentRoute != "mapScreen") {
                        navController.navigate("mapScreen")
                    }
                }
            ) {
                Icon(
                    Icons.Default.Place,
                    contentDescription = "Kart",
                    tint = if (currentRoute == "mapScreen") activeColor else inactiveColor
                )
            }

            IconButton(onClick = { }) {
                Icon(
                    Icons.Default.Star,
                    contentDescription = "Lønnsomhet",
                    tint = if (currentRoute == "profitScreen") activeColor else inactiveColor  // Bytt "profitScreen" til riktig rute
                )
            }

            IconButton(
                onClick = {
                    if (currentRoute != "userProfile") {
                        navController.navigate("userProfile")
                    }
                }
            ) {
                Icon(
                    Icons.Default.Person,
                    contentDescription = "Min side",
                    tint = if (currentRoute == "userProfile") activeColor else inactiveColor
                )
            }
        }
    }
}

