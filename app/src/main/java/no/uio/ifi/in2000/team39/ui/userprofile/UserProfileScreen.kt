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
import androidx.hilt.navigation.compose.hiltViewModel
import no.uio.ifi.in2000.team39.model.databaseEntities.Home
import no.uio.ifi.in2000.team39.ui.SharedHomeViewModel
import no.uio.ifi.in2000.team39.ui.components.HomeDropdownMenu
import no.uio.ifi.in2000.team39.ui.components.HomeSelectorBar


@Composable
fun UserProfileScreen(sharedHomeViewModel: SharedHomeViewModel = hiltViewModel()) {
    val homes by sharedHomeViewModel.homes.collectAsState()
    val selectedHome by sharedHomeViewModel.selectedHome.collectAsState()

    var dropdownOpen by remember { mutableStateOf(false) }
    var showInfoPopup by remember { mutableStateOf(false) }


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
          onClick = { dropdownOpen = true },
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
          onClick = { showInfoPopup = true },
          modifier = Modifier
              .fillMaxWidth()
              .height(300.dp)
      )
    }

    if (showInfoPopup) {
        InfoPopup(onDismiss = { showInfoPopup = false })
    }
    if (dropdownOpen) {
        HomeDropdownMenu(
            expanded = dropdownOpen,
            homes = homes.map { it.address },
            onDismiss = { dropdownOpen = false },
            onSelectHome = { selectedAddress ->
                homes.find { it.address == selectedAddress }?.let {
                    sharedHomeViewModel.selectHome(it)
                }
                dropdownOpen = false
            },
            onAddHome = { /* Naviger evt. til kartskjerm */ }
        )
    }

}



@Composable

fun AddressCard(home: Home, modifier : Modifier = Modifier) {
    Card(
        shape = RoundedCornerShape(16.dp),
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F8F8))
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = R.drawable.solarhouse),
                contentDescription = "Hus bilde",
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(8.dp))
            )
            Spacer(modifier = Modifier.width(12.dp))

            Column {
                Text(
                    text = home.address,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFF004D40)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text("Areal: ${home.roofAreal} m²")
                Text("Vinkel: ${home.roofAngle}°")
                Text("Retning: ${home.roofDirection}")

                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { 0.66f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp),
                    color = Color.Green
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text("66%", fontSize = 14.sp, color = Color(0xFF059669))
            }
        }
    }
}


@Composable
fun InfoBox(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "🌞 Om Solcellepaneler",
                style = MaterialTheme.typography.titleMedium,
                color = Color(0xFFEF6C00)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text("Lær mer om hvordan solceller fungerer, støtteordninger og installasjon:")
        }
    }
}


@Composable
fun InfoPopup(onDismiss: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.95f),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        color = Color.White,
        tonalElevation = 8.dp
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text("Alt om Solceller", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(12.dp))

            Text("Hvordan fungerer solceller?")
            Text("Solceller omdanner sollys til elektrisk energi og TRALALALALALA")

            Spacer(modifier = Modifier.height(12.dp))
            Text("Enova-støtte og økonomi")
            Text("Du kan få støtte på opptil TRALALALALALAL KR...")

            Spacer(modifier = Modifier.height(24.dp))
            Button(onClick = onDismiss, modifier = Modifier.align(Alignment.End)) {
                Text("Lukk")
            }
        }
    }
}

