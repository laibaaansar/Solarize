package no.uio.ifi.in2000.team39.ui.production

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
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

@Composable
fun ProfitabilityScreen(
    viewModel: ProdscreenViewModel = hiltViewModel(),
    navController: NavController
) {
    // henter direkte fra grafen og displayer
    val yearlySavings by viewModel.monthlyCostData.collectAsState().let {
        derivedStateOf { it.value.sumOf { item -> item.costEquivalent } }
    }

    // om du sender overskuddsstrøm tilbake til strømnettet eller ikke
    val sendsBack by viewModel.sendsBack.collectAsState()

    // regner med standard innstlasjons kostnad på 100 000 kkr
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
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        IconButton(
            onClick = { navController.popBackStack() },
            modifier = Modifier.align(Alignment.Start)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Tilbake"
            )
        }


        Spacer(modifier = Modifier.height(16.dp))

        Text(
            "Er installasjon lønnsomt for meg?",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            "Basert på din plassering og takforhold",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Toggle med ikon og popup
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Skal du sende overskuddsstrøm tilbake til strømnettet?",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.width(8.dp))

                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "Hva betyr dette?",
                    modifier = Modifier
                        .size(18.dp)
                        .clickable { showInfo = true }
                )
            }

            Switch(
                checked = sendsBack,
                onCheckedChange = { viewModel.toggleSendBack(it) }
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        ResultRow(
            iconRes = painterResource(id = R.drawable.sun),
            title = "Forventet årlig produksjon",
            value = "6600 kWh/år",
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

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            ResultRow(
                iconRes = painterResource(id = R.drawable.pil),
                title = "Besparelse over 30 år",
                value = "${totalSavings.toInt()} kr",
                subtitle = "Forventet levetid for solcelleanlegget",
                isHighlighted = true
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { /* lenke til støtteordning */ },
                modifier = Modifier.weight(1f)
            ) {
                Text("Les om Enova støtte")
            }

            OutlinedButton(
                onClick = { /* lenke til info */ },
                modifier = Modifier.weight(1f)
            ) {
                Text("Les mer om solceller")
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Popup forklaring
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
                                "Da får du betalt for strømmen du deler, og kan få støtte fra Enova (opptil 27 500 kr)."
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
            tint = MaterialTheme.colorScheme.primary
        )

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = if (isHighlighted)
                    MaterialTheme.colorScheme.primary
                else
                    MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }
    }
}
