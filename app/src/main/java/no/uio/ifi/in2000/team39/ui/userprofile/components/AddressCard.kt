package no.uio.ifi.in2000.team39.ui.userprofile.components

import androidx.compose.foundation.border
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import no.uio.ifi.in2000.team39.R
import no.uio.ifi.in2000.team39.model.databaseEntities.Home

@Composable
fun AddressCard(home: Home, modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier = modifier) {
        val iconSize = maxWidth * 0.35f
        Card(
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .border(
                    width = 2.dp,
                    color = MaterialTheme.colorScheme.outline,
                    shape = RoundedCornerShape(16.dp)
                ),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiary)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = home.address,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Lengde: ${home.roofAreal} m²", color = MaterialTheme.colorScheme.onBackground)
                    Text("Bredde: ${home.roofAreal} m²", color = MaterialTheme.colorScheme.onBackground)
                    Text("Areal: ${home.roofAreal} m²", color = MaterialTheme.colorScheme.onBackground)
                    Text("Vinkel: ${home.roofAngle}°", color = MaterialTheme.colorScheme.onBackground)
                    Text("Retning: ${home.roofDirection}", color = MaterialTheme.colorScheme.onBackground)
                    Text("Antall paneler det er plass til på taket ditt: ${home.roofDirection}", color = MaterialTheme.colorScheme.onBackground)

                }

                Spacer(modifier = Modifier.width(16.dp))
                Image(
                    painter = painterResource(id = R.drawable.logoimage),
                    contentDescription = "Hus bilde",
                    modifier = Modifier
                        .size(iconSize)
                )
            }
        }

    }
}
