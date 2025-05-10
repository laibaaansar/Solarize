package no.uio.ifi.in2000.team39.navigation

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.*
import  no.uio.ifi.in2000.team39.ui.production.ProfitabilityScreen



@Composable
fun AppNavigation() {
    val viewModel: NavigationViewModel = hiltViewModel()
    val navController = rememberNavController()
    val navBarItems = createBottomNavbarItems()
    val navBarSelectedItemIndex = viewModel.navBarSelectedIndex.collectAsStateWithLifecycle().value
    val sharedHomeViewModel: SharedHomeViewModel = hiltViewModel()
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        modifier = Modifier.systemBarsPadding(),
        bottomBar = {
            NavigationBar {
                navBarItems.forEachIndexed { index, item ->
                    NavigationBarItem(
                        selected = (index == navBarSelectedItemIndex),
                        onClick = {
                            viewModel.updateNavBarSelectedIndex(index)

                            if (item.title == "production") {
                                navController.navigate("production") {
                                    popUpTo(navController.graph.startDestinationId) {
                                        inclusive = false
                                    }
                                    launchSingleTop = true
                                }
                            } else {
                                navController.navigate(item.title) {
                                    popUpTo(navController.graph.startDestinationId) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        }
                        ,
                        icon = {
                            Icon(
                                imageVector = if (index == navBarSelectedItemIndex) item.selectedIcon
                                else item.unselectedIcon,
                                contentDescription = item.title
                            )
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        Crossfade(
            targetState = navBarSelectedItemIndex,
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding()),
            label = "MainNavigationCrossfade"
        ) { selectedIndex ->
            NavHost(
                navController = navController,
                startDestination = "mapScreen",
                modifier = Modifier.fillMaxSize()
            ) {
                composable("mapScreen") { backStackEntry ->
                    if (selectedIndex == 0) {
                        val parentEntry = remember(backStackEntry) {
                            navController.getBackStackEntry("mapScreen")
                        }
                        val mapViewModel: MapViewModel = hiltViewModel(parentEntry)
                        MapScreen(navController, mapViewModel, sharedHomeViewModel = sharedHomeViewModel)
                    }
                }
                composable("production") { backStackEntry ->
                    if (selectedIndex == 1) {
                        val parentEntry = remember(backStackEntry) {
                            navController.getBackStackEntry("production")
                        }
                        val prodViewModel: ProdscreenViewModel = hiltViewModel(parentEntry)
                        ProdScreen(viewModel = prodViewModel, navController = navController, sharedHomeViewModel = sharedHomeViewModel)
                    }
                }

                composable("savingGraphDetails") { backStackEntry ->
                    val parentEntry = remember(backStackEntry) {
                        navController.getBackStackEntry("production")
                    }
                    val prodViewModel: ProdscreenViewModel = hiltViewModel(parentEntry)
                    SavingGraphDetailScreen(viewModel = prodViewModel, navController = navController)
                }
                composable("userProfile") { backStackEntry ->
                    if (selectedIndex == 2) {
                        UserProfileScreen(sharedHomeViewModel = sharedHomeViewModel)
                    }
                }
                composable("profitability") { backStackEntry ->
                    val parentEntry = remember(backStackEntry) {
                        navController.getBackStackEntry("production")
                    }
                    val prodViewModel: ProdscreenViewModel = hiltViewModel(parentEntry)
                    ProfitabilityScreen(viewModel = prodViewModel, navController = navController)
                }




            }
            }
        }
    }
