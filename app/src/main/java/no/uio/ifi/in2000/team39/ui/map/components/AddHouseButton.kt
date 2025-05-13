package no.uio.ifi.in2000.team39.ui.map.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier


@Composable
fun AddHouseButton(address: String?, onClick: () -> Unit, modifier: Modifier) {
    val isValidAddress = address?.matches(Regex(".*\\d+.*")) == true
    Button(
        onClick = onClick,
        enabled = isValidAddress,
        modifier = modifier.fillMaxWidth()
    ) {
        Text("Legg til bolig")
    }
}