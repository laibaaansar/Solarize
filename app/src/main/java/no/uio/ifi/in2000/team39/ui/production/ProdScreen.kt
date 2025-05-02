package no.uio.ifi.in2000.team39.ui.production

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ProdScreen(viewModel: ProdscreenViewModel) {
    val monthlyData by viewModel.monthlyCostData.collectAsState()

    // Start fetching combined data when the screen loads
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
        Text(
            text = "Månedlig Solenergi & Strømpris",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            val yearlySavings = monthlyData.sumOf { it.costEquivalent }
            val avgPrice = monthlyData.map { it.avgPrice }.takeIf { it.isNotEmpty() }?.average()

            SmallStatCard("Snittpris", avgPrice?.let { "%.2f kr/kWh".format(it) } ?: "Laster...")
            SmallStatCard("Årlig besparelse", "%.0f kr".format(yearlySavings))
        }

        Spacer(modifier = Modifier.height(24.dp))

        SavingGraph(data = monthlyData)

        Spacer(modifier = Modifier.height(24.dp))

        Text("Detaljert per måned", style = MaterialTheme.typography.titleMedium)

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(monthlyData.size) { index ->
                val item = monthlyData[index]
                MonthlyDetailCard(item)
            }
        }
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

@Composable
fun MonthlyDetailCard(data: MonthlyCostData) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Måned ${data.month}")
            Column(horizontalAlignment = Alignment.End) {
                Text("${"%.1f".format(data.energyProduced)} kWh")
                Text("${"%.2f".format(data.avgPrice)} kr/kWh")
                Text("${"%.0f".format(data.costEquivalent)} kr spart")
            }
        }
    }
}
