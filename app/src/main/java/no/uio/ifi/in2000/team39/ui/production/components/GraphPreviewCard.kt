package no.uio.ifi.in2000.team39.ui.production.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import no.uio.ifi.in2000.team39.ui.theme.BrownText
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.res.painterResource
import no.uio.ifi.in2000.team39.R


@Composable
fun GraphPreviewCard(onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .clickable { onClick() }
            .border(
                width = 2.dp,
                color = BrownText,
                shape = MaterialTheme.shapes.medium),

        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Besparelse per måned",
                style = MaterialTheme.typography.titleMedium,
                color = BrownText
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val translucentBrown = BrownText.copy(alpha = 0.4f) // Gjennomsiktig brun

                // Første bilde med brun ramme
                Box(
                    modifier = Modifier
                        .size(160.dp)
                        .border(2.dp, translucentBrown, RoundedCornerShape(8.dp)) // Brun kant
                        .padding(8.dp) // Innvendig padding (valgfritt)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.chart),
                        contentDescription = "Søylegraf",
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Andre bilde med brun ramme
                Box(
                    modifier = Modifier
                        .size(160.dp)
                        .border(2.dp, translucentBrown, RoundedCornerShape(8.dp))
                        .padding(8.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.graph),
                        contentDescription = "Linjegraf",
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

        }
    }
}
