package no.uio.ifi.in2000.team39.ui.production

import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import no.uio.ifi.in2000.team39.ui.production.savinggraph.SavingGraph
import no.uio.ifi.in2000.team39.ui.production.components.SmallStatCard
import androidx.hilt.navigation.compose.hiltViewModel
import no.uio.ifi.in2000.team39.R
import no.uio.ifi.in2000.team39.ui.SharedHomeViewModel
import no.uio.ifi.in2000.team39.ui.production.components.ProfitSummaryCard
import no.uio.ifi.in2000.team39.ui.components.HomeSelectorBar
import no.uio.ifi.in2000.team39.ui.components.HomeDropdownMenu

@Composable
fun ProdScreen(
    viewModel: ProdscreenViewModel = hiltViewModel(),
    sharedHomeViewModel: SharedHomeViewModel = hiltViewModel(),
    navController: NavController
) {
    val monthlyData by viewModel.monthlyCostData.collectAsState()
    val selectedHome by sharedHomeViewModel.selectedHome.collectAsState()
    val homes by sharedHomeViewModel.homes.collectAsState()

    var dropdownOpen by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        sharedHomeViewModel.loadHomes()
    }

    LaunchedEffect(selectedHome) {
        selectedHome?.let { viewModel.loadDataForHome(it) } ?: viewModel.resetData()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        //bakgrunnsbilde
        Image(
            painter = painterResource(id = R.drawable.background_house),
            contentDescription = "Bakgrunn med hus",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()) // Gjør innholdet scrollbart
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(32.dp))
            HomeSelectorBar(
                currentHome = selectedHome?.address ?: "Velg bolig",
                onClick = { dropdownOpen = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
            )

            if (dropdownOpen) {
                HomeDropdownMenu(
                    expanded = dropdownOpen,
                    homes = homes,
                    onDismiss = { dropdownOpen = false },
                    onSelectHome = { home ->
                        sharedHomeViewModel.selectHome(home)
                        dropdownOpen = false
                    },
                    onAddHome = {},
                    onDeleteHome = { homeToDelete ->
                        sharedHomeViewModel.deleteHome(homeToDelete)
                    }
                )
            }
//tilpasses for å passe under huset i bakgrunnsbilde
            Spacer(modifier = Modifier.height(240.dp))


            // Clickable graph
            Text("Besparelse per måned", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
            ) {
                SavingGraph(data = monthlyData)

                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable {
                            println("Overlay clicked!")
                            navController.navigate("savingGraphDetails")
                        }
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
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

            ProfitSummaryCard(
                navController = navController,
                savedAmount = yearlySavings
            )
            Spacer(modifier = Modifier.height(16.dp))
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { navController.navigate("profitability") },
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Se lønnsomhetsanalyse",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "Spar potensielt ${yearlySavings.toInt()} kr per år",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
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
    }
}
