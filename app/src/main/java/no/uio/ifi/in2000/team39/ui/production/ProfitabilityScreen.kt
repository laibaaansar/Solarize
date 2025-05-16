package no.uio.ifi.in2000.team39.ui.production

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import no.uio.ifi.in2000.team39.R
import no.uio.ifi.in2000.team39.ui.theme.*
import no.uio.ifi.in2000.team39.ui.util.formatNumber

@Composable
fun ProfitabilityScreen(
    viewModel: ProdscreenViewModel = hiltViewModel(),
    navController: NavController
) {
    val yearlySavings by viewModel.monthlyProductionData.collectAsState().let {
        derivedStateOf { it.value.sumOf { item -> item.costEquivalent ?: 0.0 } }
    }

    val yearlyProduction by viewModel.monthlyProductionData.collectAsState().let {
        derivedStateOf { it.value.sumOf { month -> month.energyProduced } }
    }

    val sendsBack by viewModel.sendsBack.collectAsState()

    val installCost = 100_000.0

    // prisøkning, for totalSavings
    val inflationRate = 0.026

    val enovaSupport = if (sendsBack) 27_500.0 else 0.0
    val paybackYears = if (yearlySavings != 0.0) (installCost - enovaSupport) / yearlySavings else 0.0

    // regner ut hvor mye du sparer i løpet av 30 år med 2.6% inlasjonsrate slik OTOVO gjør
    val totalSavings = (0 until 30).fold(0.0) { acc, year ->
        acc + yearlySavings * Math.pow(1 + inflationRate, year.toDouble())
    }

    var showInfo by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(color = EvenLighter)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        IconButton(
            onClick = { navController.popBackStack() },
            modifier = Modifier.align(Alignment.Start)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Tilbake",
                tint = MaterialTheme.colorScheme.outline
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            "Potensiell besparelse med solceller",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.outline
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            "Basert på din plassering og takforhold",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.outline
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Toggle med ikon og popup
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Vil du sende strøm tilbake til nettet?",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.outline
                )

                Spacer(modifier = Modifier.width(8.dp))

                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "Hva betyr dette?",
                    modifier = Modifier
                        .size(20.dp)
                        .clickable { showInfo = true },
                    tint = MaterialTheme.colorScheme.outline
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Switch(
                checked = sendsBack,
                onCheckedChange = { viewModel.toggleSendBack(it) }
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = White)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                ResultRow(painterResource(id = R.drawable.sun_face), "Forventet årlig produksjon", "${formatNumber(yearlyProduction.toInt())} kWh/år", "Basert på din lokasjon")
                ResultRow(painterResource(id = R.drawable.money), "Årlig besparelse", "${formatNumber(yearlySavings.toInt())} kr", "Din reduserte strømregning")
                ResultRow(painterResource(id = R.drawable.home), "Enova-støtte", "${formatNumber(enovaSupport.toInt())} kr", "Statlig støtte du kan søke")
                ResultRow(painterResource(id = R.drawable.time), "Tilbakebetalingstid", "%.1f år".format(paybackYears), "Når investeringen har betalt seg selv")
                ResultRow(painterResource(id = R.drawable.pil), "Besparelse over 30 år", "${formatNumber(totalSavings.toInt())} kr", "Forventet levetid for solcelleanlegget")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Popup forklaring
        if (showInfo) {
            AlertDialog(
                onDismissRequest = { showInfo = false },
                title = { Text("Hva betyr det å sende strøm tilbake?", color = MaterialTheme.colorScheme.outline) },
                text = {
                    Text(
                        "Hvis du produserer mer strøm enn du bruker (f.eks. på solrike dager), " +
                                "kan overskuddet sendes tilbake til strømnettet. \n\n For å gjøre dette må du:\n\n" +
                                "• Ha et solcelleanlegg koblet til strømnettet\n" +
                                "• Inngå en plusskunde-avtale med nettselskapet ditt\n" +
                                "• Ha en digital (AMS) strømmåler\n\n" +
                                "Da får du betalt for strømmen du deler, og kan få støtte fra Enova (opptil 27 500 kr).",
                        color = MaterialTheme.colorScheme.outline
                    )
                },
                confirmButton = {
                    TextButton(onClick = { showInfo = false }) {
                        Text("Skjønner", color = MaterialTheme.colorScheme.outline)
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
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = iconRes,
            contentDescription = title,
            modifier = Modifier
                .size(32.dp)
                .padding(end = 12.dp),
            tint = OrangePrimary
        )

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.outline
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.outline
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.outline
            )
        }
    }
}
