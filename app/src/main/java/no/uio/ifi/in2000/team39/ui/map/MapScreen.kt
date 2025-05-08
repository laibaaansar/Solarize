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
import org.maplibre.android.maps.MapView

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
            if(showSuggestions) {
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

@Composable
private fun LayerToggleButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    IconButton(
        onClick = onClick,
        modifier = modifier
            .size(48.dp)
            .background(MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(12.dp))
    ) {
        Icon(
            imageVector = Icons.Filled.Place,
            contentDescription = "Bytt kartlag",
            tint = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

@Composable
private fun AddHouseButton(address: String?, onClick: () -> Unit, modifier: Modifier) {
    Button(
        onClick = onClick,
        enabled = !address.isNullOrBlank(),
        modifier = modifier.fillMaxWidth()
    ) {
        Text("Legg til bolig")
    }
}
@Composable
private fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    searchState: SearchState,
    displayName: String?,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .padding(horizontal = 30.dp)
            .background(Color.White.copy(alpha = 0.95f), shape = RoundedCornerShape(12.dp))
            .padding(8.dp)
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            placeholder = { Text("Søk på adresse") },
            leadingIcon = { Icon(imageVector = Icons.Filled.Place, contentDescription = "Kart ikon") },
            trailingIcon = {
                IconButton(
                    onClick = onSearch,
                    enabled = query.isNotBlank()
                ) {
                    Icon(imageVector = Icons.Filled.Search, contentDescription = "Søk")
                }
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { if (query.isNotBlank()) onSearch() }),
            modifier = Modifier.fillMaxWidth()
        )

        if (!displayName.isNullOrBlank()) {
            Text(
                text = "Adresse: $displayName",
                modifier = Modifier
                    .padding(top = 8.dp)
                    .align(Alignment.CenterHorizontally),
                fontSize = 14.sp
            )
        }

        if (searchState is SearchState.Error) {
            Text(
                text = searchState.message,
                color = MaterialTheme.colorScheme.error,
                fontSize = 14.sp,
                modifier = Modifier
                    .padding(top = 4.dp)
                    .align(Alignment.CenterHorizontally)
            )
        }
    }
}

@Composable
private fun MapViewComponent(
    mapViewModel: MapViewModel,
    onMapClick: () -> Unit
) {
    val context = LocalContext.current

    val mapView = remember {
        MapView(context).apply {
            onCreate(null)
            getMapAsync { map ->
                mapViewModel.setMapLibreMap(map, context)
                map.addOnMapClickListener { _ ->
                    onMapClick()
                    true
                }
            }
        }
    }

    AndroidView(factory = { mapView }, modifier = Modifier.fillMaxSize())
}
@Composable
fun AddressBottomSheet(
    address: String?,
    onSave: (String, String, String) -> Unit, // Endret onSave-parameter for å inkludere retning
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    var takareal by remember { mutableStateOf("") }
    var vinkel by remember { mutableStateOf("") }
    var retning by remember { mutableStateOf("") } // Ny state for takretning

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "Legg til bolig", fontSize = 20.sp)
        address?.let {
            Text(text = "Adresse: $it", fontSize = 16.sp)
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = takareal,
            onValueChange = { takareal = it },
            label = { Text("Takareal (m²)") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = vinkel,
            onValueChange = { vinkel = it },
            label = { Text("Takvinkel (grader)") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = retning,
            onValueChange = { retning = it },
            label = { Text("Takretning (f.eks. S = 0, N = 180, Ø = -90, V = 90)") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier.weight(1f)
            ) {
                Text("Avbryt")
            }
            Button(
                onClick = { onSave(takareal, vinkel, retning) }, // Oppdatert onSave-kall
                modifier = Modifier.weight(1f)
            ) {
                Text("Lagre")
            }
        }
    }
}