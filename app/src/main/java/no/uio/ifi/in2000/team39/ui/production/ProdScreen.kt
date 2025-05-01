package no.uio.ifi.in2000.team39.ui.production

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun ProdScreen(viewModel: ProdscreenViewModel) {
    val avgPrice = viewModel.gjennomsnittligPris.collectAsState().value

    // Example: Trigger fetch on composition
    LaunchedEffect(Unit) {
        viewModel.getMonthlyAveragePrice(2025, 4, "NO1") // Replace with dynamic values if needed
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {

        Text("Månedlig inkommende solenergi", style = MaterialTheme.typography.titleMedium)

        Spacer(modifier = Modifier.height(12.dp))


        Spacer(modifier = Modifier.height(24.dp))

        Text("Statistics", style = MaterialTheme.typography.titleMedium)

        Spacer(modifier = Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            SmallStatCard("Snittpris (kr/kWh)", avgPrice?.let { "%.2f".format(it) } ?: "Laster...")
            SmallStatCard("Årlig Besparelse", "12 000 kr") // TODO: Dynamisk kalkulering
        }

        Spacer(modifier = Modifier.height(24.dp))

    }
}

@Composable
fun SmallStatCard(title: String, value: String) {
    Card(
        modifier = Modifier
            .width(160.dp)
            .height(80.dp),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(title, style = MaterialTheme.typography.bodySmall)
            Text(value, style = MaterialTheme.typography.titleMedium)
        }
    }
}
