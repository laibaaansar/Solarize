package no.uio.ifi.in2000.team39.ui.production.savinggraph

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import no.uio.ifi.in2000.team39.ui.production.ProdscreenViewModel
import no.uio.ifi.in2000.team39.ui.production.components.MonthlyDetailCard
import no.uio.ifi.in2000.team39.ui.production.components.SmallStatCard
import no.uio.ifi.in2000.team39.ui.theme.BrownText

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavingGraphDetailScreen(
    viewModel: ProdscreenViewModel,
    navController: NavController
) {
    val monthlyData by viewModel.monthlyCostData.collectAsState()

    val max = monthlyData.maxByOrNull { it.costEquivalent }
    val min = monthlyData.minByOrNull { it.costEquivalent }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Besparelsesgraf", color = BrownText) },
                navigationIcon = {
                    IconButton(onClick = { // Dette er for at man ikke skal spamme tilbakeknappen og få hvit skjerm
                        if (!navController.popBackStack()) {
                            navController.navigate("production")
                        }
                    }) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Tilbake"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            Text("Detaljert besparelse", style = MaterialTheme.typography.titleLarge, color = BrownText)
            Spacer(modifier = Modifier.height(16.dp))

            SavingGraph(data = monthlyData)

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
//                if (min != null) {
//                    SmallStatCard("Laveste besparelse", "%.1f kr".format(min.costEquivalent))
//                    Spacer(modifier = Modifier.width(16.dp))
//                }
                if (max != null) {
                    SmallStatCard("Høyeste besparelse", "%.1f kr".format(max.costEquivalent))
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text("Detaljer per måned", style = MaterialTheme.typography.titleMedium, color = BrownText)
            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(monthlyData) { month ->
                    MonthlyDetailCard(month)
                }
            }
        }
    }
}
