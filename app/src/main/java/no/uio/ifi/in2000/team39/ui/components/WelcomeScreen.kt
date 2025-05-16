package no.uio.ifi.in2000.team39.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import no.uio.ifi.in2000.team39.R

@Composable
fun WelcomeScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 1f),
                        MaterialTheme.colorScheme.background.copy(alpha = 0.9f)
                    )
                )
            ),
        contentAlignment = Alignment.Center // Sentrerer innholdet i Box-en
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp) // Avstand mellom tekstelementene
        ) {
            Text(
                "Velkommen til SolariZe!",
                style = MaterialTheme.typography.headlineLarge.copy(fontSize = 32.sp),
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                textAlign = TextAlign.Center
            )

            Image(
                painter = painterResource(id = R.drawable.background_house),
                contentDescription = "Bakgrunnsbilde av hus",
                contentScale = ContentScale.Inside, // Tilpass bildet inne i tilgjengelig plass
                modifier = Modifier.size(200.dp) // Juster størrelsen etter ønske
            )

            Text(
                "Bla til kartet til høyre for å legge til din første bolig.\nKom deretter tilbake hit for å se produksjonsdata.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
                textAlign = TextAlign.Center
            )
        }
    }
}