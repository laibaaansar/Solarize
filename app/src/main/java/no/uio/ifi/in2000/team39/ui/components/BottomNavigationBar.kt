package no.uio.ifi.in2000.team39.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.currentBackStackEntryAsState
import no.uio.ifi.in2000.team39.R

@Composable
fun BottomNavigationBar(navController: NavHostController) {
    val backStackEntry = navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry.value?.destination?.route

    val activeColor = Color(0xFF888C89) // ikon blir grått, for å indikere siden du er på
    val inactiveColor = Color.Black

    BottomAppBar(containerColor = Color.White) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            // Kartnål
            IconButton(onClick = {
                if (currentRoute != "mapScreen") {
                    navController.navigate("mapScreen")
                }
            }) {
                Icon(
                    imageVector = Icons.Default.Place,
                    contentDescription = "Kart",
                    tint = if (currentRoute == "mapScreen") activeColor else inactiveColor
                )
            }

            // Bolt-ikon fra drawable
            IconButton(onClick = {
                if (currentRoute != "production") {
                    navController.navigate("production")
                }
            }) {
                Icon(
                    painter = painterResource(id = R.drawable.productionicon),
                    contentDescription = "Produksjon",
                    tint = if (currentRoute == "production") activeColor else inactiveColor,
                    modifier = Modifier.size(24.dp)
                )
            }

            // Person-ikon
            IconButton(onClick = {
                if (currentRoute != "userProfile") {
                    navController.navigate("userProfile")
                }
            }) {
                Icon(
                    imageVector = Icons.Default.AccountCircle,
                    contentDescription = "Min side",
                    tint = if (currentRoute == "userProfile") activeColor else inactiveColor
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun BottomNavigationBarPreview() {
    val fakeNavController = rememberNavController()
    BottomNavigationBar(navController = fakeNavController)
}
