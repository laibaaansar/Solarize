package no.uio.ifi.in2000.team39.ui.map

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.navigation.NavHostController
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team39.model.map.SearchState
import no.uio.ifi.in2000.team39.ui.SharedHomeViewModel
import no.uio.ifi.in2000.team39.ui.components.LoadingScreen
import org.maplibre.android.maps.MapView
import no.uio.ifi.in2000.team39.ui.map.components.SearchBar
import no.uio.ifi.in2000.team39.ui.map.components.MapViewComponent
import no.uio.ifi.in2000.team39.ui.map.components.LayerToggleButton
import no.uio.ifi.in2000.team39.ui.map.components.AddHouseButton
import no.uio.ifi.in2000.team39.ui.map.components.AddressBottomSheet


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(
    navController: NavHostController,
    mapViewModel: MapViewModel,
    sharedHomeViewModel: SharedHomeViewModel
) {
    val uiState by mapViewModel.uiState.collectAsState()
    val suggestions by mapViewModel.suggestions.collectAsState()
    val keyboardController = LocalSoftwareKeyboardController.current
    var searchQuery by remember { mutableStateOf("") }
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    var showBottomSheet by remember { mutableStateOf(false) }
    var showSuggestions by remember { mutableStateOf(false) }

    if (uiState.isLoading) {
        LoadingScreen()
    } else {

        Box(modifier = Modifier.fillMaxSize()) {
            MapViewComponent(
                mapViewModel = mapViewModel,
                onMapClick = {
                    keyboardController?.hide()
                    showSuggestions = false
                }
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(16.dp)
            ) {
                SearchBar(
                    query = searchQuery,
                    onQueryChange = {
                        searchQuery = it
                        mapViewModel.fetchSuggestions(it)
                        showSuggestions = true
                    },
                    onSearch = {
                        if (searchQuery.isNotBlank()) {
                            mapViewModel.searchAddress(searchQuery)
                            keyboardController?.hide()
                            showSuggestions = false
                        }
                    },
                    searchState = uiState.searchState,
                    displayName = uiState.address
                )

                // Suggestions
                if (showSuggestions) {
                    suggestions.takeIf { it.isNotEmpty() }?.let { list ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 30.dp)
                                .background(
                                    Color.White.copy(alpha = 0.95f),
                                    shape = RoundedCornerShape(12.dp)
                                )
                        ) {
                            Column(modifier = Modifier.padding(8.dp)) {
                                list.forEach { suggestion ->
                                    Text(
                                        text = suggestion,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp)
                                            .clickable {
                                                searchQuery = suggestion
                                                mapViewModel.searchAddress(suggestion)
                                                showSuggestions = false
                                                keyboardController?.hide()
                                            }
                                    )
                                }
                            }
                        }
                    }
                }


                Spacer(modifier = Modifier.height(8.dp))

                AddHouseButton(
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    address = uiState.address,
                    onClick = {
                        if (uiState.address.isNullOrBlank()) {
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar("Mangler gyldig adresse")
                            }
                        } else {
                            showBottomSheet = true
                        }
                    }
                )

                Spacer(modifier = Modifier.height(8.dp))

                LayerToggleButton(
                    onClick = { mapViewModel.toggleLayer() },
                    modifier = Modifier.align(Alignment.End)
                        .size(48.dp)
                )
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.align(Alignment.BottomCenter)
            )

            if (showBottomSheet) {
                ModalBottomSheet(onDismissRequest = { showBottomSheet = false }) {
                    AddressBottomSheet(
                        address = uiState.address,
                        onSave = { takareal, vinkel, retning ->
                            uiState.coordinates?.let { coordinates ->
                                sharedHomeViewModel.saveNewHome(
                                    address = uiState.address ?: "",
                                    latitude = coordinates.latitude,
                                    longitude = coordinates.longitude,
                                    roofAreal = takareal,
                                    roofAngle = vinkel,
                                    roofDirection = retning
                                )
                                showBottomSheet = false
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar("Bolig lagret!")
                                }
                            }
                        },
                        onDismiss = {
                            showBottomSheet = false
                        }
                    )
                }
            }
        }
    }
}