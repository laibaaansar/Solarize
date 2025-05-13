package no.uio.ifi.in2000.team39.ui.production.components

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.navigation.NavController
import no.uio.ifi.in2000.team39.ui.theme.BrownText
import no.uio.ifi.in2000.team39.ui.theme.OrangePrimary
import no.uio.ifi.in2000.team39.ui.theme.OrangeLight
import no.uio.ifi.in2000.team39.ui.util.formatNumber


@Composable
fun ProfitSummaryCard(
    navController: NavController,
    savedAmount: Double // hentet fra grafen
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)
            .border(
                width = 2.dp,
                color = OrangePrimary,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable { navController.navigate("profitability") },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = OrangeLight)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Analyse",
                    style = MaterialTheme.typography.titleMedium,
                    color = BrownText
                )
                Text(
                    "Spar potensielt ${formatNumber (savedAmount.toInt())} kr per år",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Normal,
                    color = BrownText
                )
            }
        }
    }
}
