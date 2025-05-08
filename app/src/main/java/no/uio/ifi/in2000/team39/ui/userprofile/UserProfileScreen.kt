package no.uio.ifi.in2000.team39.ui.userprofile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import no.uio.ifi.in2000.team39.R
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.hilt.navigation.compose.hiltViewModel
import no.uio.ifi.in2000.team39.model.databaseEntities.Home
import no.uio.ifi.in2000.team39.ui.SharedHomeViewModel
import no.uio.ifi.in2000.team39.ui.components.HomeDropdownMenu
import no.uio.ifi.in2000.team39.ui.components.HomeSelectorBar
import no.uio.ifi.in2000.team39.ui.userprofile.components.AddressCard
import no.uio.ifi.in2000.team39.ui.userprofile.components.InfoBox
import no.uio.ifi.in2000.team39.ui.userprofile.components.InfoPopup


@Composable
fun UserProfileScreen(sharedHomeViewModel: SharedHomeViewModel,
                      userViewModel: UserScreenViewModel = hiltViewModel()) {
    val homes by sharedHomeViewModel.homes.collectAsState()
    val selectedHome by sharedHomeViewModel.selectedHome.collectAsState()

    val dropdownOpen by userViewModel.isDropdownOpen.collectAsState()
    val showInfoPopup by userViewModel.isInfoPopupVisible.collectAsState()


    // Kjør når skjermen åpnes
    LaunchedEffect(Unit) {
        sharedHomeViewModel.loadHomes()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()) //dette gir scroll ved mange boliger
            .padding(16.dp)
    )
    {
        HomeSelectorBar(
            currentHome = selectedHome?.address ?: "Velg bolig",
            onClick = { userViewModel.showDropdown() },
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp) // Større bar øverst
        )

        Spacer(modifier = Modifier.height(16.dp))
        selectedHome?.let {
            AddressCard(
                home = it,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp) //  lik høyde som info-boks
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
    if (dropdownOpen) {
        HomeDropdownMenu(
            expanded = dropdownOpen,
            homes = homes,
            onDismiss = { userViewModel.hideDropdown() },
            onSelectHome = {
                userViewModel.selectHome(it) { selected ->
                    sharedHomeViewModel.selectHome(selected)
                }
            },
            onAddHome = { /* Naviger evt. til kartskjerm */ },
            onDeleteHome = { homeToDelete ->
                sharedHomeViewModel.deleteHome(homeToDelete)
            }
        )
    }
}





