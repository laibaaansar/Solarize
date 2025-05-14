package no.uio.ifi.in2000.team39.ui.production.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

@Composable
fun ShowInfoPopUp(
    title: String,
    message: String,
) {
    var showInfo by remember { mutableStateOf(true) }

    if (showInfo) {
        AlertDialog(
            onDismissRequest = {showInfo = false},
            title = { Text(title) },
            text = { Text(message) },
            confirmButton = {
                TextButton(onClick = { showInfo = false }) {
                    Text("Skjønner")
                }
            }
        )
    }
}
