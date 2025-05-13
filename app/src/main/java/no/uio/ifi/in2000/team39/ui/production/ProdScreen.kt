package no.uio.ifi.in2000.team39.ui.production

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team39.R
import no.uio.ifi.in2000.team39.ui.SharedHomeViewModel
import no.uio.ifi.in2000.team39.ui.components.HomeSelectorBarDropdown
import no.uio.ifi.in2000.team39.ui.production.components.*
import no.uio.ifi.in2000.team39.ui.production.funfactcards.FunFactCardDeck
import no.uio.ifi.in2000.team39.ui.util.formatNumber
import no.uio.ifi.in2000.team39.ui.production.components.SmallStatCardWithInfo
import no.uio.ifi.in2000.team39.ui.theme.BrownText

@Composable
fun ProdScreen(
    viewModel: ProdscreenViewModel = hiltViewModel(),
    sharedHomeViewModel: SharedHomeViewModel = hiltViewModel(),
    navController: NavController
) {
    val monthlyData by viewModel.monthlyCostData.collectAsState()
    val selectedHome by sharedHomeViewModel.selectedHome.collectAsState()
    val homes by sharedHomeViewModel.homes.collectAsState()
    val scrollState = rememberScrollState()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val yearlySavings = monthlyData.sumOf { it.costEquivalent }
    val avgPrice = monthlyData.map { it.avgPrice }.takeIf { it.isNotEmpty() }?.average()
    var showInfo by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        sharedHomeViewModel.loadHomes()
    }

    LaunchedEffect(selectedHome) {
        selectedHome?.let { viewModel.loadDataForHome(it) } ?: viewModel.resetData()
    }

    Box(modifier = Modifier.fillMaxSize()) {

        // Bakgrunnsbilde
        Column(modifier = Modifier.verticalScroll(scrollState)) {
            Image(
                painter = painterResource(id = R.drawable.background_house),
                contentDescription = "Bakgrunnsbilde",
                contentScale = ContentScale.None,
                modifier = Modifier.wrapContentSize()
            )
        }

        // Innhold oppå bakgrunnen
        Column(
            modifier = Modifier
                .verticalScroll(scrollState)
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

            Spacer(modifier = Modifier.height(240.dp))

            GraphPreviewCard {
                navController.navigate("savingGraphDetails")
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text("Energioversikt", style = MaterialTheme.typography.titleLarge)

            Spacer(modifier = Modifier.height(16.dp))



            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SmallStatCardWithInfo(
                    "Snittpris",
                    avgPrice?.let { "%.1f øre/kWh".format(it * 100) } ?: "Laster…",
                    modifier = Modifier.weight(1f),
                    onInfoClick = {showInfo = true},
                )
                SmallStatCard(
                    "Årlig besparelse",
                    "${formatNumber(yearlySavings.toInt())} kr",
                    modifier = Modifier.weight(1f)
                )
            }

            // forklare hva snittpris betyr
            if (showInfo) {
                AlertDialog(
                    onDismissRequest = { showInfo = false },
                    title = { Text("Hva betyr snittpris?", color = BrownText) },
                    text = {
                        Text(
                            "Snittprisen viser den gjennomsnittlige strømprisen du ville betalt per kilowattime (kWh) basert på historiske data for ditt område. " +
                                    " \n\n Denne verdien brukes også som grunnlag i grafen for å estimere hva du kunne spart med solceller, sammenlignet med strøm fra nettet.",
                            color = BrownText
                        )

                    },
                    confirmButton = {
                        TextButton(onClick = { showInfo = false }) {
                            Text("Skjønner", color = BrownText)
                        }
                    }
                )
            }


            Spacer(modifier = Modifier.height(16.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp)
            ) {
                FunFactCardDeck(viewModel)

                Text(
                    "Dataene er hentet fra: kilde",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                ProfitSummaryCard(
                    navController = navController,
                    savedAmount = yearlySavings
                )
            }
        }

        // Snackbar alltid synlig nederst på skjermen
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 12.dp)
        )
    }
}
