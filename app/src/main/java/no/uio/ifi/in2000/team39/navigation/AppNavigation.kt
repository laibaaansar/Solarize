package no.uio.ifi.in2000.team39.navigation

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import no.uio.ifi.in2000.team39.ui.map.MapScreen
import no.uio.ifi.in2000.team39.ui.map.MapViewModel
import no.uio.ifi.in2000.team39.ui.production.Prodscreen
import no.uio.ifi.in2000.team39.ui.production.ProdscreenViewModel
import no.uio.ifi.in2000.team39.ui.userprofile.UserProfileScreen

@Composable
fun AppNavigation() {
    val viewModel: NavigationViewModel = hiltViewModel()
    val navController = rememberNavController()
    val navBarItems = createBottomNavbarItems()

    val navBarSelectedItemIndex = viewModel.navBarSelectedIndex.collectAsStateWithLifecycle().value
    val startDestination = viewModel.startDestination.collectAsStateWithLifecycle().value

    Scaffold(
        bottomBar = {
            NavigationBar {
                navBarItems.forEachIndexed { index, item ->
                    NavigationBarItem(
                        selected = (index == navBarSelectedItemIndex),
                        onClick = {
                            viewModel.updateNavBarSelectedIndex(index)
                            navController.navigate(item.title) {
                                popUpTo(navController.graph.startDestinationId) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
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
        Column(
            modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            NavHost(
                navController = navController,
                startDestination = startDestination,
                route = "parent"
            ) {
                composable("mapScreen") { _ ->
                    viewModel.updateNavBarSelectedIndex(0)
                    val mapViewModel: MapViewModel = hiltViewModel()
                    MapScreen(navController, mapViewModel)
                }

                composable("production") { _ ->
                    viewModel.updateNavBarSelectedIndex(1)
                    val prodscreenViewModel: ProdscreenViewModel = hiltViewModel()
                    Prodscreen(viewModel = prodscreenViewModel)
                }

                composable("userProfile") { _ ->
                    viewModel.updateNavBarSelectedIndex(2)
                    UserProfileScreen()
                }
            }
        }
    }
}