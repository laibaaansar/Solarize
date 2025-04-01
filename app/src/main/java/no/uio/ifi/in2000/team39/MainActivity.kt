package no.uio.ifi.in2000.team39

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.*
import androidx.navigation.compose.rememberNavController
import no.uio.ifi.in2000.team39.ui.theme.Team39Theme
import no.uio.ifi.in2000.team39.ui.userprofile.UserProfileScreen
import org.maplibre.android.MapLibre
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Star
import androidx.compose.ui.graphics.Color
import no.uio.ifi.in2000.team39.data.frost.FrostDataSource
import no.uio.ifi.in2000.team39.data.frost.FrostRepository
import no.uio.ifi.in2000.team39.ui.map.MapScreen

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
fun BottomNavigationBar(navController: NavHostController) { // skla være felles i hele appen
    BottomAppBar(
        containerColor = Color.White
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            IconButton(onClick = { navController.navigate("mapScreen") }) {
                Icon(Icons.Default.Place, contentDescription = "Kart")
            }
            IconButton(onClick = {  }) { // lede til lønnsomhet eller noe annet... Burde bytte ikon fra stjerne
                Icon(Icons.Default.Star, contentDescription = "Lønnsomhet")
            }
            IconButton(onClick = { navController.navigate("userProfile") }) {
                Icon(Icons.Default.Person, contentDescription = "Min side")
            }
        }
    }
}
