package no.uio.ifi.in2000.team39.ui.production.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import no.uio.ifi.in2000.team39.ui.theme.White


@Composable
fun SmallStatCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier
            .border(
                width = 2.dp,
                color = BrownText,
                shape = MaterialTheme.shapes.medium)
           .height(80.dp),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(title, style = MaterialTheme.typography.bodySmall, color = BrownText)
            Text(value, style = MaterialTheme.typography.titleMedium, color = BrownText)
        }
    }
}


