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
            onAddHome = { /* Naviger evt. til kartskjerm */ }
        )
    }
}


    @Composable
fun AddressCard(home: Home, modifier : Modifier = Modifier) {
    Card(
        shape = RoundedCornerShape(16.dp),
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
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
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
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
                    color = MaterialTheme.colorScheme.tertiary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text("66%", fontSize = 14.sp, color = MaterialTheme.colorScheme.tertiary)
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
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondary)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "🌞 Om Solcellepaneler",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSecondary,
                fontWeight = FontWeight.Bold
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
        tonalElevation = 8.dp,
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.surface,
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)
                        )
                    )
                )
                .padding(20.dp)
        ) {
            Text(
                text = "📘 Alt du trenger å vite om solcellepaneler",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(Modifier.height(20.dp))

            InfoSection(
                title = "Fordeler i Norge",
                emoji = "🌞",
                items = listOf(
                    "Solceller fungerer bedre i kaldt klima – optimalt ved -5°C.",
                    "Lange, lyse sommerdager gir høy produksjon.",
                    "Sør-Norge kan gi bedre effekt enn land nær ekvator, så lenge det ikke er snø på panelet."
                )
            )

            InfoSection(
                title = "Økonomi og støtteordninger",
                emoji = "💸",
                items = listOf(
                    "Enova gir støtte opptil 32.500 kr for produksjon til strømnettet.",
                    "Gjelder både helårs- og fritidsboliger.",
                    "Du kan også få støtte til energilagring og batteriløsninger."
                )
            )

            InfoSection(
                title = "Kostnad og lønnsomhet",
                emoji = "📉",
                items = listOf(
                    "Installering koster typisk mellom 60.000–140.000 kr.",
                    "Lønnsomhet avhenger av strømpris, areal og innstråling.",
                    "Virkningsgrad for paneler ligger ofte mellom 15–22 %."
                )
            )

            InfoSection(
                title = "Hva appen hjelper deg med",
                emoji = "📱",
                items = listOf(
                    "Estimerer produksjon (kWh) basert på takdata og posisjon.",
                    "Henter værdata fra Frost og PVGIS for nøyaktighet.",
                    "Viser forventet årlig besparelse med strømpriser."
                )
            )

            InfoSection(
                title = "Vanlige solcellepaneler",
                emoji = "⚡",
                items = listOf(
                    "Monokrystallinske paneler (Mono-Si): høy effekt og lang levetid.",
                    "Perfekt for små tak med høyt energibehov.",
                    "Takvinkel 30–40° og retning sør (180°) gir best resultat.",
                    "Husk å vurdere snø, skygger og trær/nabobygg."
                )
            )

            Spacer(Modifier.height(24.dp))

            Button(
                onClick = onDismiss,
                modifier = Modifier.align(Alignment.End)
            ) {
                Text("Lukk")
            }
        }
    }
}

@Composable
fun InfoSection(title: String, emoji: String, items: List<String>) {
    Column {
        Text(
            text = "$emoji $title",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
        )
        Spacer(Modifier.height(24   .dp))
        items.forEach {
            Text(
                text = "• $it",
                style = MaterialTheme.typography.bodyMedium
            )
        }
        Spacer(Modifier.height(16.dp))
    }
}



