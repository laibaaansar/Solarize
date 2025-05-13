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
import no.uio.ifi.in2000.team39.ui.userprofile.components.AnimatedSolarImage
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

    Box(modifier = Modifier
        .fillMaxSize()
        .background(OrangeLight)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(32.dp))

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


            AnimatedSolarImage()

            // usynlig box for katten
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
            ) {
                AnimatedCat(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(100.dp)
                        .offset(x = (-16).dp)
                )
            }

            // AddressCard
            selectedHome?.let {
                AddressCard(
                    home = it,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp)
                )
            }

            InfoBox(
                onClick = { userViewModel.toggleInfoPopup() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            )
        }

        if (showInfoPopup) {
            InfoPopup(onDismiss = { userViewModel.toggleInfoPopup() })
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
