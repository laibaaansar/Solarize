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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import no.uio.ifi.in2000.team39.model.databaseEntities.Home
import no.uio.ifi.in2000.team39.ui.components.HomeSelectorBarDropdown

@Composable
fun SettingsPopup(
    homes: List<Home>,
    selectedHome: Home?,
    onHomeSelected: (Home) -> Unit,
    onDeleteHome: (Home) -> Unit,
    onDismiss: () -> Unit,
    onSave: () -> Unit,
    onResetAppData: () -> Unit
) {
    // Lokale states
    var darkModeEnabled by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showHomeSelectorDialog by remember { mutableStateOf(false) }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.surface
        ) {
            Box {
                // Tilbake‐pil
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .padding(16.dp)
                        .size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Tilbake",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }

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

                    // 1) App-versjon
                    SettingItem(label = "App-versjon", content = {
                        Text("1.0.0", color = MaterialTheme.colorScheme.onBackground)
                    })

                    // 2) Mørk modus
                    SettingItem(label = "Mørk modus", content = {
                        Switch(
                            checked = darkModeEnabled,
                            onCheckedChange = { darkModeEnabled = it }
                        )
                    })

                    // 3) Standard bolig
                    SettingItem(label = "Standard bolig", content = {
                        TextButton(onClick = { showHomeSelectorDialog = true }) {
                            Text("Velg")
                        }
                    })

                    // 4) Personvernpolicy (åpner egen popup)
                    SettingItem(label = "Personvernpolicy", content = {
                        TextButton(onClick = { showPrivacyDialog = true }) {
                            Text("Les")
                        }
                    })

                    // 5) Tilbakestill appdata
                    SettingItem(label = "Tilbakestill appdata", content = {
                        TextButton(
                            onClick = onResetAppData,
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            )
                        ) {
                            Text("Slett alle data")
                        }
                    })

                    Spacer(Modifier.padding(32.dp))

                    // Lagre-knapp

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

    // Personvern-popup
    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = { Text("Personvernpolicy") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()).height(200.dp)) {
                    Text("Her kommer hele teksten i privacy‐policy…\n\n" +
                            "Lorem ipsum dolor sit amet, consectetur adipiscing elit…",
                        style = MaterialTheme.typography.bodyMedium)
                }
            },
            confirmButton = {
                TextButton(onClick = { showPrivacyDialog = false }) {
                    Text("Lukk")
                }
            }
        )
    }

    if (showHomeSelectorDialog) {
        AlertDialog(
            onDismissRequest = { showHomeSelectorDialog = false },
            title = { Text("Velg standard bolig") },
            text = {
                Column {
                    HomeSelectorBarDropdown(
                        selectedHome = selectedHome,
                        homes = homes,
                        onHomeSelected = {
                            onHomeSelected(it)
                            showHomeSelectorDialog = false
                        },
                        onDeleteHome = onDeleteHome,
                        showSnackBar = {},
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showHomeSelectorDialog = false }) {
                    Text("Lukk")
                }
            }
        )
    }

}

@Composable
private fun SettingItem(
    label: String,
    content: @Composable RowScope.() -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        content()
    }
}
