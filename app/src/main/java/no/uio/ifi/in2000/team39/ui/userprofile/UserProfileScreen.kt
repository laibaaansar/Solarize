package no.uio.ifi.in2000.team39.ui.userprofile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import no.uio.ifi.in2000.team39.ui.SharedHomeViewModel
import no.uio.ifi.in2000.team39.ui.components.HomeSelectorBarDropdown
import no.uio.ifi.in2000.team39.ui.userprofile.components.AddressCard
import no.uio.ifi.in2000.team39.ui.userprofile.components.InfoBox
import no.uio.ifi.in2000.team39.ui.userprofile.components.InfoPopup
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.ui.layout.ContentScale
import no.uio.ifi.in2000.team39.R
import no.uio.ifi.in2000.team39.model.databaseEntities.Home
import no.uio.ifi.in2000.team39.ui.HomeUiState
import no.uio.ifi.in2000.team39.ui.userprofile.components.SolarImage
import no.uio.ifi.in2000.team39.ui.userprofile.components.AnimatedCat
import no.uio.ifi.in2000.team39.ui.userprofile.components.SettingsIcon
import no.uio.ifi.in2000.team39.ui.userprofile.components.SettingsPopup


@Composable
fun UserProfileScreen(
    sharedHomeViewModel: SharedHomeViewModel,
    userViewModel: UserScreenViewModel = hiltViewModel()
) {
    val homesState by sharedHomeViewModel.homes.collectAsState()
    val selectedHome by sharedHomeViewModel.selectedHome.collectAsState()
    val showInfoPopup by userViewModel.isInfoPopupVisible.collectAsState()
    var showBubble by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var homes by remember { mutableStateOf<List<Home>>(emptyList()) }

    LaunchedEffect(Unit) {
        sharedHomeViewModel.loadHomes()
    }

    LaunchedEffect(homesState) {
        when (homesState) {
            is HomeUiState.Success -> {
                homes = (homesState as HomeUiState.Success<List<Home>>).data
            }

            is HomeUiState.Error -> {

            }

            HomeUiState.Loading -> {
            }

            HomeUiState.Idle -> {
            }
        }
    }

    val homeToShow = selectedHome ?: Home(
        address      = "Ingen bolig valgt",
        latitude     = 0.0,
        longitude    = 0.0,
        roofAreal    = 0.0,
        roofAngle    = 0.0,
        roofDirection= "-",
        priceArea    = "NO1"
    )



    Box(modifier = Modifier
        .fillMaxSize()
        .background(MaterialTheme.colorScheme.background)) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(top = 50.dp)
        ) {
            // 1. Dropdown-seksjon
            Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HomeSelectorBarDropdown(
                        selectedHome = selectedHome,
                        homes = homes,
                        onHomeSelected = {
                            sharedHomeViewModel.selectHome(it)
                            showBubble = false   // skjuler bobla når et hjem er valgt
                        },
                        onDeleteHome = { sharedHomeViewModel.deleteHome(it) },
                        showSnackBar = {
                            showBubble = true
                        },
                        modifier = Modifier.weight(0.8f)

                    )
                    Spacer(modifier = Modifier.width(8.dp))

                    // Innstillinger-ikon
                    SettingsIcon(
                        onClick = { showSettingsDialog = true }
                    )
                }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.9f)
                    //.background(UserScreen)
            ) {
                SolarImage(
                    modifier = Modifier
                        .fillMaxWidth(0.8f)   // 80% av skjermbredden
                        .aspectRatio(1.9f)
                        .align(Alignment.Center)
                )
                // nederst-høyre blokk
                Box(
                    modifier = Modifier
                        .fillMaxSize(),
                    contentAlignment = Alignment.BottomEnd
                ) {
                    Row(
                        verticalAlignment   = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (showBubble) {
                            Image(
                                painter           = painterResource(R.drawable.speech_bubble),
                                contentDescription= null,
                                modifier = Modifier
                                    .size(width = 200.dp, height = 120.dp)
                                    .offset(y = (-50).dp)

                            )
                        }
                        AnimatedCat(
                            modifier = Modifier
                                .size(150.dp)
                        )
                    }

                }
            }

            //addresscard
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    AddressCard(
                        home = homeToShow,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(250.dp)
                    )
                }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .height(180.dp)
            ) {
                InfoBox(
                    onClick = { userViewModel.toggleInfoPopup() },
                    modifier = Modifier
                        .fillMaxSize()
                )
            }

            if (showInfoPopup) {
                InfoPopup(onDismiss = { userViewModel.toggleInfoPopup() })
            }


            if (showSettingsDialog) {
                SettingsPopup(
                    homes = homes,
                    selectedHome = selectedHome,
                    onHomeSelected = { sharedHomeViewModel.selectHome(it) },
                    onDeleteHome   = { sharedHomeViewModel.deleteHome(it) },
                    onDismiss      = { showSettingsDialog = false },
                    onSave         = { showSettingsDialog = false },
                    onResetAppData = {
                        // f.eks. sharedHomeViewModel.clearAllData()
                        showSettingsDialog = false
                    }
                )
            }

        }

    }
}


