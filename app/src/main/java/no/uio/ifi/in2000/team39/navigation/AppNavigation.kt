package no.uio.ifi.in2000.team39.navigation

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import no.uio.ifi.in2000.team39.ui.SharedHomeViewModel
import no.uio.ifi.in2000.team39.ui.map.MapScreen
import no.uio.ifi.in2000.team39.ui.map.MapViewModel
import no.uio.ifi.in2000.team39.ui.production.ProdScreen
import no.uio.ifi.in2000.team39.ui.production.ProdscreenViewModel
import no.uio.ifi.in2000.team39.ui.production.savinggraph.SavingGraphDetailScreen
import no.uio.ifi.in2000.team39.ui.userprofile.UserProfileScreen
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.currentBackStackEntryAsState
import no.uio.ifi.in2000.team39.ui.production.ProfitabilityScreen

@Composable
fun AppNavigation() {
    val viewModel: NavigationViewModel = hiltViewModel()
    val navBarItems = createBottomNavbarItems()
    val navBarSelectedItemIndex = viewModel.navBarSelectedIndex.collectAsStateWithLifecycle().value
    val sharedHomeViewModel: SharedHomeViewModel = hiltViewModel()

    val navController = rememberNavController()
    val navBackStackEntry = navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry.value?.destination?.route

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar {
                navBarItems.forEachIndexed { index, item ->
                    NavigationBarItem(
                        selected = currentDestination == item.title,
                        onClick = {
                            if (currentDestination != item.title) {
                                navController.navigate(item.title) {
                                    popUpTo(navController.graph.startDestinationId) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                            }
                        }
                        },
                        icon = {
                            Icon(
                                imageVector = if (index == navBarSelectedItemIndex)
                                    item.selectedIcon else item.unselectedIcon,
                                contentDescription = item.title
                            )
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "mapscreen",
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            composable("mapScreen") { entry ->
                val mapViewModel: MapViewModel = hiltViewModel(entry)
                MapScreen(navController, mapViewModel, sharedHomeViewModel)
            }

            composable("production") { entry ->
                val prodViewModel: ProdscreenViewModel = hiltViewModel(entry)
                ProdScreen(prodViewModel, sharedHomeViewModel,navController)
            }

            composable("savingGraphDetails") { entry ->
                val parentEntry = remember(entry) {
                    navController.getBackStackEntry("production")
                }
                val prodViewModel: ProdscreenViewModel = hiltViewModel(parentEntry)
                SavingGraphDetailScreen(prodViewModel, navController)
            }

            composable("userProfile") { entry ->
                UserProfileScreen(sharedHomeViewModel)
            }

            composable("profitability") { entry ->
                val parentEntry = remember(entry) {
                    navController.getBackStackEntry("production")
                }
                val prodViewModel: ProdscreenViewModel = hiltViewModel(parentEntry)
                ProfitabilityScreen(prodViewModel, navController)
            }
        }
    }
}
