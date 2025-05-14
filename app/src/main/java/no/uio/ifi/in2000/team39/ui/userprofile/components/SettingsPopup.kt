package no.uio.ifi.in2000.team39.ui.userprofile.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import no.uio.ifi.in2000.team39.ui.theme.OrangeLight

@Composable
fun SettingsPopup(
    onDismiss: () -> Unit,
    onSave: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false) // gjør dialogen full bredde
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize(), // tar hele høyden
            color = MaterialTheme.colorScheme.surface, // eller en annen bakgrunnsfarge
            tonalElevation = 8.dp
        ) {
            Box {
                // 1) Tilbake‐pil øverst til venstre
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .padding(16.dp)
                        .size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Tilbake",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }

                // 2) Innholdet i popup
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 72.dp, start = 16.dp, end = 16.dp, bottom = 16.dp)
                ) {
                    Text(
                        text = "Innstillinger",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(Modifier.height(16.dp))

                    // Her putter du dine toggles/sliders osv.
                    Text("Her kan du justere app-innstillinger.",
                        color = MaterialTheme.colorScheme.onBackground)

                    Spacer(Modifier.height(8.dp))
                    HorizontalDivider(
                        thickness = 2.dp,
                        color = MaterialTheme.colorScheme.outline
                    )
                    Spacer(Modifier.height(16.dp))

                    Spacer(Modifier.padding(32.dp)) // skyv lagre‐knapp til bunn

                    // 3) Lagre‐knapp nederst
                    Button(
                        onClick = onSave,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onBackground
                    ),
                    border = BorderStroke(
                        width = 2.dp,
                        color = MaterialTheme.colorScheme.outline
                    )
                    ) {
                        Text("Lagre")
                    }
                }
            }
        }
    }
}
