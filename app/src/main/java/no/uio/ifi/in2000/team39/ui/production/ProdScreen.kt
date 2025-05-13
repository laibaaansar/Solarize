package no.uio.ifi.in2000.team39.ui.production

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.hilt.navigation.compose.hiltViewModel
import com.patrykandpatrick.vico.compose.cartesian.rememberVicoZoomState
import no.uio.ifi.in2000.team39.R
import no.uio.ifi.in2000.team39.ui.SharedHomeViewModel
import no.uio.ifi.in2000.team39.ui.production.components.ProfitSummaryCard
import no.uio.ifi.in2000.team39.ui.components.HomeSelectorBarDropdown
import no.uio.ifi.in2000.team39.ui.production.components.GraphPreviewCard
import no.uio.ifi.in2000.team39.ui.production.funfactcards.FunFactCardDeck
import no.uio.ifi.in2000.team39.ui.production.model.MonthlyData
import no.uio.ifi.in2000.team39.ui.production.savinggraph.SavingGraph
import no.uio.ifi.in2000.team39.ui.production.savinggraph.SavingLineGraph
import java.time.LocalDate

@Composable
fun ProdScreen(
    viewModel: ProdscreenViewModel = hiltViewModel(),
    sharedHomeViewModel: SharedHomeViewModel = hiltViewModel(),
    navController: NavController
) {
    val monthlyData by viewModel.monthlyProductionData.collectAsState()
    val selectedHome by sharedHomeViewModel.selectedHome.collectAsState()
    val homes by sharedHomeViewModel.homes.collectAsState()
    val selectedDataSource by viewModel.selectedDataSource.collectAsState()

    val scrollState = rememberScrollState()

    LaunchedEffect(Unit) {
        sharedHomeViewModel.loadHomes()
    }

    LaunchedEffect(selectedHome) {
        selectedHome?.let { viewModel.loadDataForHome(it) } ?: viewModel.resetData()
    }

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

        Column(
            modifier = Modifier
                .verticalScroll(scrollState)
                .fillMaxSize()
                .padding(horizontal = 10.dp)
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

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("PVGIS", modifier = Modifier.clickable { viewModel.setSelectedDataSource(DataSource.PVGIS) }, color = if (selectedDataSource == DataSource.PVGIS) MaterialTheme.colorScheme.primary else LocalContentColor.current)
                Switch(
                    checked = selectedDataSource == DataSource.FROST,
                    onCheckedChange = { viewModel.setSelectedDataSource(if (it) DataSource.FROST else DataSource.PVGIS) }
                )
                Text("FROST", modifier = Modifier.clickable { viewModel.setSelectedDataSource(DataSource.FROST) }, color = if (selectedDataSource ==DataSource.FROST) MaterialTheme.colorScheme.primary else LocalContentColor.current)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                GraphPreviewCard(
                    title = getCurrentMonthMonthlySavedData(monthlyData),
                    subTitle = "Spares denne mnd",
                    graphContent = {
                        if (monthlyData.isNotEmpty()) {
                            SavingGraph(
                                monthlyCostData = monthlyData,
                                showAxis = false,
                                columnThickness = 4.dp,
                                zoomState = rememberVicoZoomState(zoomEnabled = false))
                        } else {
                            Text("Laster graf...")
                        }
                    },
                    onClick = { viewModel.onGraphPreviewClicked(GraphType.COLUMN, navController) }
                )
                GraphPreviewCard(
                    title = getCurrentMonthKwhData(monthlyData),
                    subTitle = "Produseres denne mnd",
                    graphContent = {
                        if (monthlyData.isNotEmpty()) {
                            SavingLineGraph(
                                monthlyCostData = monthlyData,
                                showAxis = false,
                                pointSpacing = 4.dp,
                                zoomState = rememberVicoZoomState(zoomEnabled = false))
                        } else {
                            Text("Laster graf...")
                        }
                    },
                    onClick = { viewModel.onGraphPreviewClicked(GraphType.LINE, navController) }
                )


            }


            Spacer(modifier = Modifier.height(24.dp))

            Text("Energioversikt", style = MaterialTheme.typography.titleLarge)

            Spacer(modifier = Modifier.height(16.dp))


            val yearlySavings = monthlyData.sumOf { it.costEquivalent  ?:0.0}

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)

            ) {
                /*SmallStatCard(
                    "Snittpris",
                    avgPrice?.let { "%.2f kr/kWh".format(it) } ?: "Laster…",
                    modifier = Modifier.weight(1f))
                SmallStatCard(
                    "Årlig besparelse",
                    "%.0f kr".format(yearlySavings),
                    modifier = Modifier.weight(1f)
                )
                 */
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

fun getCurrentMonthMonthlySavedData(monthlyData: List<MonthlyData>) : String {
    if (monthlyData.isEmpty()) return "Data ikke tilgjengelig"
    val currentMonthValue = getMonthValue()

    val currentMonthData = monthlyData.find {
        it.month == currentMonthValue
    }

    return if (currentMonthData != null) {
        "${"%.2f".format(currentMonthData.costEquivalent)} kr"
    } else {
        "Data ikke tilgjengelig"
    }
}

fun getCurrentMonthKwhData(monthlyData: List<MonthlyData>) : String {
    if (monthlyData.isEmpty()) return "Data ikke tilgjengelig"
    val currentMonthValue = getMonthValue()

    val currentMonthData = monthlyData.find {
        it.month == currentMonthValue
    }

    return if (currentMonthData != null) {
        "${"%.2f".format(currentMonthData.energyProduced)} kWh"
    } else {
        "Data ikke tilgjengelig"
    }
}
fun getMonthValue(): Int = LocalDate.now().month.value


