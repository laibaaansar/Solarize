package no.uio.ifi.in2000.team39.ui.userprofile.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import no.uio.ifi.in2000.team39.ui.userprofile.components.InfoSection
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties


@Composable
fun InfoPopup(onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(),
            shape = RoundedCornerShape(0.dp),
            tonalElevation = 8.dp,
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.surface,
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)
                            )
                        )
                    )
                    .padding(20.dp)
            ) {
                Text(
                    text = "📘 Alt du trenger å vite om solcellepaneler",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(Modifier.height(20.dp))

                InfoSection(
                    title = "Fordeler i Norge",
                    emoji = "🌞",
                    items = listOf(
                        "Solceller fungerer bedre i kaldt klima – optimalt ved -5°C.",
                        "Lange, lyse sommerdager gir høy produksjon.",
                        "Sør-Norge kan gi bedre effekt enn land nær ekvator, så lenge det ikke er snø på panelet."
                    )
                )

                InfoSection(
                    title = "Økonomi og støtteordninger",
                    emoji = "💸",
                    items = listOf(
                        "Enova gir støtte opptil 32.500 kr for produksjon til strømnettet.",
                        "Gjelder både helårs- og fritidsboliger.",
                        "Du kan også få støtte til energilagring og batteriløsninger."
                    )
                )

                InfoSection(
                    title = "Kostnad og lønnsomhet",
                    emoji = "📉",
                    items = listOf(
                        "Installering koster typisk mellom 60.000–140.000 kr.",
                        "Lønnsomhet avhenger av strømpris, areal og innstråling.",
                        "Virkningsgrad for paneler ligger ofte mellom 15–22 %."
                    )
                )

                InfoSection(
                    title = "Hva appen hjelper deg med",
                    emoji = "📱",
                    items = listOf(
                        "Estimerer produksjon (kWh) basert på takdata og posisjon.",
                        "Henter værdata fra Frost og PVGIS for nøyaktighet.",
                        "Viser forventet årlig besparelse med strømpriser."
                    )
                )

                InfoSection(
                    title = "Vanlige solcellepaneler",
                    emoji = "⚡",
                    items = listOf(
                        "Monokrystallinske paneler (Mono-Si): høy effekt og lang levetid.",
                        "Perfekt for små tak med høyt energibehov.",
                        "Takvinkel 30–40° og retning sør (180°) gir best resultat.",
                        "Husk å vurdere snø, skygger og trær/nabobygg."
                    )
                )

                Spacer(Modifier.height(24.dp))

                Button(
                    onClick = onDismiss,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("Lukk")
                }
            }
        }
    }
}