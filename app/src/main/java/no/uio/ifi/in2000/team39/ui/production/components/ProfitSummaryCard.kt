package no.uio.ifi.in2000.team39.ui.production.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController

@Composable
fun AnalysisSummaryCard(
    navController: NavController,
    savedAmount: Double // f.eks. 45.0
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { navController.navigate("profitability") },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)
        )
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Analyse", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Spart ${savedAmount.toInt()} kr så langt",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Normal
                )
            }

            // Valgfritt: ikonboks kan legges til her senere
            // Box(modifier = Modifier.size(40.dp).background(...)) { ... }
        }
    }
}
