package no.uio.ifi.in2000.team39.ui.map.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp


@Composable
fun LayerToggleButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    IconButton(
        onClick = onClick,
        modifier = modifier
            .size(48.dp)
            .background(MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(12.dp))
    ) {
        Icon(
            imageVector = Icons.Filled.Place,
            contentDescription = "Bytt kartlag",
            tint = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}