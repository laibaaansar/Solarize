package no.uio.ifi.in2000.team39.ui.map.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

@Composable
fun AddHouseButton(address: String?, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val isValidAddress = address?.matches(Regex(".*\\d+.*")) == true

    Button(
        onClick = onClick,
        enabled = isValidAddress,
        modifier = modifier.fillMaxWidth(),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isValidAddress) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surface.copy(alpha = 0.4f),
            contentColor = if (isValidAddress) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            //disabledContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.4f),
            //disabledContentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )
    ) {
        Text("Legg til bolig")
    }
}
