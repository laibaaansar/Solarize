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
//import no.uio.ifi.in2000.team39.ui.components.HomeDropdownMenu
//import no.uio.ifi.in2000.team39.ui.components.HomeSelectorBar
import no.uio.ifi.in2000.team39.ui.userprofile.components.AddressCard
import no.uio.ifi.in2000.team39.ui.userprofile.components.InfoBox
import no.uio.ifi.in2000.team39.ui.userprofile.components.InfoPopup

@Composable
fun UserProfileScreen(
    sharedHomeViewModel: SharedHomeViewModel,
    userViewModel: UserScreenViewModel = hiltViewModel()
) {
    val homes by sharedHomeViewModel.homes.collectAsState()
    val selectedHome by sharedHomeViewModel.selectedHome.collectAsState()
    val dropdownOpen by userViewModel.isDropdownOpen.collectAsState()
    val showInfoPopup by userViewModel.isInfoPopupVisible.collectAsState()

    // Kjør når skjermen åpnes
    LaunchedEffect(Unit) {
        sharedHomeViewModel.loadHomes()
    }

    Box(modifier = Modifier.fillMaxSize()) {

        // Scrollbart innhold
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 80.dp) // Plass til homeselectobar
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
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
        /*
        //  HomeSelectorBar øverst, som ikke er scrollable
        HomeSelectorBar(
            currentHome = selectedHome?.address ?: "Velg bolig",
            onClick = { userViewModel.showDropdown() },
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp) // Større bar øverst
                .background(MaterialTheme.colorScheme.background)
                .align(Alignment.TopCenter)
                .padding(horizontal = 16.dp)
        )
    }
*/
        if (showInfoPopup) {
            InfoPopup(onDismiss = { userViewModel.toggleInfoPopup() })
        }
        /*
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
    */
    }
}
