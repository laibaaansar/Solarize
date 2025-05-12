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
import no.uio.ifi.in2000.team39.ui.theme.BrownText


@Composable
fun UserProfileScreen(
    sharedHomeViewModel: SharedHomeViewModel,
    userViewModel: UserScreenViewModel = hiltViewModel()
) {
    val homes by sharedHomeViewModel.homes.collectAsState()
    val selectedHome by sharedHomeViewModel.selectedHome.collectAsState()
    val showInfoPopup by userViewModel.isInfoPopupVisible.collectAsState()

    LaunchedEffect(Unit) {
        sharedHomeViewModel.loadHomes()
    }

    Box(modifier = Modifier.fillMaxSize()) {

        // 📷 Bakgrunnsbildet
        Image(
            painter = painterResource(id = R.drawable.background_userscreen), // Pass på at filen ligger i res/drawable
            contentDescription = "Bakgrunn",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop // eller .FillBounds hvis du vil tvinge størrelse
        )

        // 📜 Scrollbart innhold oppå bildet
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(32.dp))

            HomeSelectorBarDropdown(
                selectedHome = selectedHome,
                homes = homes,
                onHomeSelected = { sharedHomeViewModel.selectHome(it) },
                onAddHome = { },
                onDeleteHome = { sharedHomeViewModel.deleteHome(it) }
            )

            Spacer(modifier = Modifier.height(24.dp))

            selectedHome?.let {
                AddressCard(
                    home = it,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            InfoBox(
                onClick = { userViewModel.toggleInfoPopup() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
            )
        }

        if (showInfoPopup) {
            InfoPopup(onDismiss = { userViewModel.toggleInfoPopup() })
        }
    }
}
