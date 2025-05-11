package no.uio.ifi.in2000.team39.ui.production

import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import no.uio.ifi.in2000.team39.ui.production.components.SmallStatCard
import androidx.hilt.navigation.compose.hiltViewModel
import no.uio.ifi.in2000.team39.R
import no.uio.ifi.in2000.team39.ui.SharedHomeViewModel
import no.uio.ifi.in2000.team39.ui.production.components.ProfitSummaryCard
import no.uio.ifi.in2000.team39.ui.components.HomeSelectorBarDropdown
import no.uio.ifi.in2000.team39.ui.production.components.GraphPreviewCard
import no.uio.ifi.in2000.team39.ui.production.funfactcards.FunFactCardDeck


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

    LaunchedEffect(Unit) {
        sharedHomeViewModel.loadHomes()
    }

    LaunchedEffect(selectedHome) {
        selectedHome?.let { viewModel.loadDataForHome(it) } ?: viewModel.resetData()
    }

    // Layout med bakgrunn + scrollbart innhold over
    Box(modifier = Modifier.fillMaxSize()) {

        // Scrollbart bilde i bunn
        Column(modifier = Modifier.verticalScroll(scrollState)) {
            Image(
                painter = painterResource(id = R.drawable.background_house),
                contentDescription = "Bakgrunnsbilde",
                contentScale = ContentScale.None, // <- viktig for original visning
                modifier = Modifier.wrapContentSize()
            )
        }

        // Innhold over bildet, som følger samme scroll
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
                onAddHome = {},
                onDeleteHome = { sharedHomeViewModel.deleteHome(it) }
            )

            Spacer(modifier = Modifier.height(240.dp))

            GraphPreviewCard {
                navController.navigate("savingGraphDetails")
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text("Energioversikt", style = MaterialTheme.typography.titleLarge)

            Spacer(modifier = Modifier.height(16.dp))

            val yearlySavings = monthlyData.sumOf { it.costEquivalent }
            val avgPrice = monthlyData.map { it.avgPrice }.takeIf { it.isNotEmpty() }?.average()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)

            ) {
                SmallStatCard(
                    "Snittpris",
                    avgPrice?.let { "%.2f kr/kWh".format(it) } ?: "Laster…",
                    modifier = Modifier.weight(1f))
                SmallStatCard(
                    "Årlig besparelse",
                    "%.0f kr".format(yearlySavings),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

                Column(  modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp)
                ){ // evt. match kortpadding) {

                    FunFactCardDeck(viewModel)

                        Text(
                            "Dataene er hentet fra: kilde",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(bottom = 16.dp) // gir lik spacing
                        )
                        ProfitSummaryCard(
                            navController = navController,
                            savedAmount = yearlySavings
                        )

                }


                }


            }
        }

