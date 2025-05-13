package no.uio.ifi.in2000.team39.ui.production.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import no.uio.ifi.in2000.team39.ui.theme.BrownText
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

@Composable
fun SmallStatCard(
    title: String,
    value: String,
    infoTitle: String,
    infoMessage: String,
    modifier: Modifier = Modifier
) {

    var showInfo by remember { mutableStateOf(false) }

    Card(
        modifier = modifier
            .width(170.dp)
            .clickable { showInfo = true },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(title, style = MaterialTheme.typography.bodySmall, color = Color.White)
            Text(value, style = MaterialTheme.typography.titleMedium, color = Color.White)
        }
    }
    if (showInfo) {
        AlertDialog(
            onDismissRequest = { showInfo = false },
            title = { Text(infoTitle, color = BrownText) },
            text = { Text(infoMessage, color = BrownText) },
            confirmButton = {
                TextButton(onClick = { showInfo = false }) {
                    Text("Skjønner", color = BrownText)
                }
            }
        )
    }
}


