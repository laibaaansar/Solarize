package no.uio.ifi.in2000.team39.ui.userprofile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.hilt.navigation.compose.hiltViewModel
import no.uio.ifi.in2000.team39.ui.SharedHomeViewModel
import no.uio.ifi.in2000.team39.ui.components.HomeSelectorBarDropdown
//import no.uio.ifi.in2000.team39.ui.components.HomeDropdownMenu
//import no.uio.ifi.in2000.team39.ui.components.HomeSelectorBar
import no.uio.ifi.in2000.team39.ui.userprofile.components.AddressCard
import no.uio.ifi.in2000.team39.ui.userprofile.components.InfoBox
import no.uio.ifi.in2000.team39.ui.userprofile.components.InfoPopup
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import no.uio.ifi.in2000.team39.R
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.zIndex
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team39.ui.theme.BrownText
import no.uio.ifi.in2000.team39.ui.theme.OrangeLight
import no.uio.ifi.in2000.team39.ui.userprofile.components.SolarImage
import no.uio.ifi.in2000.team39.ui.userprofile.components.AnimatedCat


@Composable
fun UserProfileScreen(
    sharedHomeViewModel: SharedHomeViewModel,
    userViewModel: UserScreenViewModel = hiltViewModel()
) {
    val homes by sharedHomeViewModel.homes.collectAsState()
    val selectedHome by sharedHomeViewModel.selectedHome.collectAsState()
    val showInfoPopup by userViewModel.isInfoPopupVisible.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()


    LaunchedEffect(Unit) {
        sharedHomeViewModel.loadHomes()
    }

    Box(modifier = Modifier.fillMaxSize().background(OrangeLight)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(OrangeLight)
                .verticalScroll(rememberScrollState()) // om du trenger scrolling
        ) {
            // 1. Dropdown-seksjon
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp)
            )
            {
                HomeSelectorBarDropdown(
                    selectedHome = selectedHome,
                    homes = homes,
                    onHomeSelected = { sharedHomeViewModel.selectHome(it) },
                    onDeleteHome = { sharedHomeViewModel.deleteHome(it) },
                    showSnackBar = {
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("Legg til bolig via kartskjermen")
                        }
                    }
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.9f)
                    .background(OrangeLight)   // <- her!

            ) {
                SolarImage(
                    modifier = Modifier
                        .fillMaxWidth(0.8f)       // 80% av skjermbredden
                        .aspectRatio(1.9f)        // holder proporsjoner
                        .align(Alignment.Center)   // senter horisontalt // fyller hele Box-en
                )
                AnimatedCat(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = (-16).dp, y = (-16).dp)
                        .size(100.dp)
                )
            }

            //addresscard
            selectedHome?.let { home ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    AddressCard(
                        home = home,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(250.dp)
                    )
                }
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

        }
        // viser melding om at du må legge til bolig
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 12.dp)
        )
    }
}