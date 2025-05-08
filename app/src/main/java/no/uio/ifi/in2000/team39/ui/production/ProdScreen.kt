package no.uio.ifi.in2000.team39.ui.production

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import no.uio.ifi.in2000.team39.ui.production.savinggraph.SavingGraph
import no.uio.ifi.in2000.team39.ui.production.components.SmallStatCard
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.hilt.navigation.compose.hiltViewModel
import no.uio.ifi.in2000.team39.R
import no.uio.ifi.in2000.team39.ui.SharedHomeViewModel


@Composable
fun ProdScreen(
    viewModel: ProdscreenViewModel = hiltViewModel(),
    sharedHomeViewModel: SharedHomeViewModel = hiltViewModel(),
    navController: NavController
) {
    val monthlyData by viewModel.monthlyCostData.collectAsState()
    val selectedHome by sharedHomeViewModel.selectedHome.collectAsState()

    LaunchedEffect(selectedHome) {
        selectedHome?.let { viewModel.loadDataForHome(it) } ?: viewModel.resetData()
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

        // dere kan kanskje flytte komponenten lenger ned?
        ProfitabilityComponent(
            yearlyProduction = 6600.0,
            yearlySavings = yearlySavings,
            sendsBack = viewModel.sendsBack.collectAsState().value,
            onToggleSendBack = { viewModel.toggleSendBack(it) }
        )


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

@Composable
fun ProfitabilityComponent(
    yearlyProduction: Double, // årlig solprodukksjon basert på lokasjon fra fros/pvgis
    yearlySavings: Double, // henter direkte fra grafen og displayer
    sendsBack: Boolean, // om du sender overskuddsstrøm tilbake til strømnettet eller ikke
    onToggleSendBack: (Boolean) -> Unit,
    installCost: Double = 100_000.0, // regner med standard innstlasjons kostnad på 100 000 kkr
    inflationRate: Double = 0.026 // prisøkning, for totalSavings
) {
    var showInfo by remember { mutableStateOf(false) }

    val enovaSupport = if (sendsBack) 27_500.0 else 0.0
    val paybackYears = (installCost - enovaSupport) / yearlySavings

    val totalSavings = (0 until 30).fold(0.0) { acc, year -> // regner ut hvor mye du sparer i løpet av 30 år med 2.6% inlasjonsrate slik OTOVO gjør
        acc + yearlySavings * Math.pow(1 + inflationRate, year.toDouble())
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(0.dp)) {

                // Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.primary)
                        .padding(16.dp)
                ) {
                    Column {
                        Text(
                            "Er installasjon lønnsomt for meg?",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                        Text(
                            "Basert på din plassering og takforhold",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                }

                // Toggle switch section
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "Skal du sende overskudds strøm tilbake til strøm-nettet?",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium
                        )

                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Info om overskudd",
                            modifier = Modifier
                                .size(18.dp)
                                .clickable { showInfo = true }
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Switch(
                            checked = sendsBack,
                            onCheckedChange = onToggleSendBack,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = MaterialTheme.colorScheme.primary,
                                checkedTrackColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        )
                    }
                }

                // Resultat
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // sender verdier til funksjonen resultRow
                        ResultRow(
                            iconRes = painterResource(id = R.drawable.sun),
                            title = "Forventet årlig produksjon",
                            value = "${yearlyProduction.toInt()} kWh/år",
                            subtitle = "Basert på din lokasjon"
                        )

                        ResultRow(
                            iconRes = painterResource(id = R.drawable.money),
                            title = "Årlig besparelse",
                            value = "${yearlySavings.toInt()} kr",
                            subtitle = "Din reduserte strømregning"
                        )

                        ResultRow(
                            iconRes = painterResource(id = R.drawable.home),
                            title = "Enova-støtte",
                            value = "${enovaSupport.toInt()} kr",
                            subtitle = "Statlig støtte du kan søke"
                        )

                        ResultRow(
                            iconRes = painterResource(id = R.drawable.time),
                            title = "Tilbakebetalingstid",
                            value = "%.1f år".format(paybackYears),
                            subtitle = "Når investeringen har betalt seg selv"
                        )

                        // Highlighted årlig besparelse
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            ResultRow(
                                iconRes = painterResource(id = R.drawable.pil),
                                title = "Besparelse over 30 år",
                                value = "${totalSavings.toInt()} kr",
                                subtitle = "Forventet levetid for solcelleanlegget",
                                isHighlighted = true
                            )
                        }
                    }
                }

                // Action buttons
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { /* sende deg til lenke om støtte ordninger*/ },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Text("Les om Enova støtte")
                    }

                    OutlinedButton(
                        onClick = { /* random nettside om støtte */ },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Text("Les mer om solceller")
                    }
                }
            }
        }

        // mågruppen er nybegynnere: forklaring på å sende overkuddsstrøm
        if (showInfo) {
            AlertDialog(
                onDismissRequest = { showInfo = false },
                title = { Text("Hva betyr det å sende strøm tilbake?") },
                text = {
                    Text(
                        "Hvis du produserer mer strøm enn du bruker (f.eks. på solrike dager), " +
                                "kan overskuddet sendes tilbake til strømnettet. For å gjøre dette må du:\n\n" +
                                "• Ha et solcelleanlegg koblet til strømnettet\n" +
                                "• Inngå en plusskunde-avtale med nettselskapet\n" +
                                "• Ha en digital (AMS) strømmåler\n\n" +
                                "Da får du betalt for strømmen du deler, og kan få støtte fra Enova (opptil 27 500 kr).\n\n" +
                                "Dette gjør solcelleanlegget ditt mer lønnsomt på sikt."
                    )
                },
                confirmButton = {
                    TextButton(onClick = { showInfo = false }) {
                        Text("Skjønner")
                    }
                }
            )
        }

    }
}


@Composable
private fun ResultRow(
    iconRes: Painter,
    title: String,
    value: String,
    subtitle: String,
    isHighlighted: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter  = iconRes,
            contentDescription = title,
            modifier = Modifier
                .size(32.dp)
                .padding(end = 12.dp),
            tint = MaterialTheme.colorScheme.primary
        )

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = if (isHighlighted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )

            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (isHighlighted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewProfitabilityComponent() {
    MaterialTheme {
        ProfitabilityComponent(
            yearlyProduction = 6600.0,
            yearlySavings = 11880.0,
            sendsBack = true,
            onToggleSendBack = {} // tom handler for forhåndsvisning
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewProdScreen() {
    MaterialTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp)
        ) {
            Text("Energioversikt", style = MaterialTheme.typography.titleLarge)

            Spacer(modifier = Modifier.height(16.dp))

            // Simulert data for preview
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                SampleSmallStatCard("Snittpris", "1.25 kr/kWh")
                Spacer(modifier = Modifier.width(16.dp))
                SampleSmallStatCard("Årlig besparelse", "11880 kr")
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text("Besparelse per måned", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))

            // Placeholder for graf
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
                    .background(Color.LightGray.copy(alpha = 0.3f))
            ) {
                Text(
                    "Graf vil vises her",
                    modifier = Modifier.align(Alignment.Center),
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            ProfitabilityComponent(
                yearlyProduction = 6600.0,
                yearlySavings = 11880.0,
                sendsBack = true,
                onToggleSendBack = {}
            )
        }
    }
}

// Hjelpefunksjon kun for preview
@Composable
private fun SampleSmallStatCard(title: String, value: String) {
    Card(
        modifier = Modifier.width(150.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(title, style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}