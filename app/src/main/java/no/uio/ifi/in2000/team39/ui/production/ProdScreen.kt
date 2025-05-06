package no.uio.ifi.in2000.team39.ui.production


import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
//import no.uio.ifi.in2000.team39.ui.production.components.SavingGraph
//import no.uio.ifi.in2000.team39.ui.production.components.SmallStatCard
//import no.uio.ifi.in2000.team39.ui.production.components.MonthlyDetailCard
import no.uio.ifi.in2000.team39.ui.production.components.SmallStatCard
import no.uio.ifi.in2000.team39.ui.production.funfactcards.FunFactCard
import no.uio.ifi.in2000.team39.ui.production.funfactcards.FunFactCardDeck
import no.uio.ifi.in2000.team39.ui.production.savinggraph.SavingGraph


@Composable
fun ProdScreen(
    viewModel: ProdscreenViewModel,
    navController: NavController
) {
    val monthlyData by viewModel.monthlyCostData.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.fetchCombinedSolarAndPriceData(
            lat = 59.91, lon = 10.75, year = 2025, area = "NO1"
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Text("Energioversikt", style = MaterialTheme.typography.titleLarge)

        Spacer(modifier = Modifier.height(16.dp))

        // Summary stats
        val yearlySavings = monthlyData.sumOf { it.costEquivalent }
        val avgPrice = monthlyData.map { it.avgPrice }.takeIf { it.isNotEmpty() }?.average()

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            SmallStatCard("Snittpris", avgPrice?.let { "%.2f kr/kWh".format(it) } ?: "Laster…")
            Spacer(modifier = Modifier.width(16.dp))
            SmallStatCard("Årlig besparelse", "%.0f kr".format(yearlySavings))
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Clickable graph
        Text("Besparelse per måned", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
        ) {
            SavingGraph(data = monthlyData)

            // Transparent overlay that captures taps
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable {
                        println("Overlay clicked!")
                        navController.navigate("savingGraphDetails")
                    }
            )
        }

        //FUNFACTS DECK HORISONTAL SWIPE
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
        ) {
            Column (){
                FunFactCardDeck(viewModel)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Dataene er hentet fra", style = MaterialTheme.typography.titleMedium)

            }

        }


    }

        //
        //Spacer(modifier = Modifier.height(32.dp))

        //Text("Detaljer", style = MaterialTheme.typography.titleMedium)
        //Spacer(modifier = Modifier.height(12.dp))

        //LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            //items(monthlyData.size) { index ->
                //MonthlyDetailCard(monthlyData[index])
            //}
        //}
    }
