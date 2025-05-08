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
import androidx.hilt.navigation.compose.hiltViewModel
import no.uio.ifi.in2000.team39.ui.components.HomeSelectorBar
import no.uio.ifi.in2000.team39.ui.components.HomeDropdownMenu
import no.uio.ifi.in2000.team39.ui.SharedHomeViewModel
import no.uio.ifi.in2000.team39.ui.components.LoadingScreen

@Composable
fun ProdScreen(
    viewModel: ProdscreenViewModel,
    navController: NavController,
    sharedHomeViewModel: SharedHomeViewModel = hiltViewModel()

) {
    val monthlyData by viewModel.monthlyCostData.collectAsState()

    val homes by sharedHomeViewModel.homes.collectAsState()
    val selectedHome by sharedHomeViewModel.selectedHome.collectAsState()


    var dropdownOpen by remember { mutableStateOf(false) }
    val isLoading by viewModel.isLoading.collectAsState()

    LaunchedEffect(Unit) {
        sharedHomeViewModel.loadHomes()
    }
    LaunchedEffect(selectedHome) {
        selectedHome?.let { viewModel.loadDataForHome(it) } ?: viewModel.resetData()
    }

    if (isLoading) {
        LoadingScreen()
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp)
        ) {
            HomeSelectorBar(
                currentHome = selectedHome?.address ?: "Velg bolig",
                onClick = { dropdownOpen = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))

            if (dropdownOpen) {
                HomeDropdownMenu(
                    expanded = dropdownOpen,
                    homes = homes,
                    onDismiss = { dropdownOpen = false },
                    onSelectHome = { home ->
                        sharedHomeViewModel.selectHome(home)
                        dropdownOpen = false
                    },
                    onAddHome = { /* Gå evt. til kartskjerm */ },
                    onDeleteHome = { homeToDelete ->
                        sharedHomeViewModel.deleteHome(homeToDelete)
                    }
                )
            }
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

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 180.dp, max = 250.dp)
            ) {
                FunFactCardDeck(viewModel)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Dataene er hentet fra", style = MaterialTheme.typography.titleMedium)

            }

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


