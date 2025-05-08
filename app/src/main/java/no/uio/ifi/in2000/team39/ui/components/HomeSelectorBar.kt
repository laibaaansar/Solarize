package no.uio.ifi.in2000.team39.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Home
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import no.uio.ifi.in2000.team39.model.databaseEntities.Home


@Composable
fun HomeSelectorBar(
    currentHome: String,
    onClick: () -> Unit,
    modifier : Modifier
) {
    Surface(
        modifier = modifier
            .height(56.dp),
        color = Color(0xFFEFF3F4)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable { onClick() },
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Home,
                    contentDescription = "Hus",
                    tint = Color(0xFF5F6368)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = currentHome,
                    color = Color(0xFF5F6368),
                    fontWeight = FontWeight.Medium,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = "Velg bolig",
                    tint = Color(0xFF5F6368)
                )
            }
        }
    }
}
/**
 * Dropdown-meny som vises når bruker trykker på HomeSelectorBar.
 * Skal kobles til HomeRepository og vise faktiske Home-objekter.
 */
@Composable
fun HomeDropdownMenu(
    expanded: Boolean,
    homes: List<Home>,
    onDismiss: () -> Unit,
    onSelectHome: (Home) -> Unit,
    onAddHome: () -> Unit,
    onDeleteHome: (Home) -> Unit //fjerne bolig
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        modifier = Modifier.width(280.dp)
    ) {
        homes.forEach { home ->
            DropdownMenuItem(
                text = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    )
                    {
                        Text(
                            text = home.address,
                    modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = {
                            onDeleteHome(home)
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Slett bolig"
                        )
                    }
                }
        },
        onClick = {
            onSelectHome(home)
            onDismiss()
        }
        )
    }

        HorizontalDivider()

        DropdownMenuItem(
            text = {
                Row {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Legg til bolig"
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Legg til bolig")
                }
            },
            onClick = {
                onDismiss()
                onAddHome()
            }
        )
    }
}

/*
@Preview(showBackground = true)
@Composable
fun HomeSelectorWithDropdownPreview() {
    var showDropdown by remember { mutableStateOf(true) }
    var selectedHome by remember { mutableStateOf("Bolig") }

    Column {
        HomeSelectorBar(
            currentHome = selectedHome,
            onClick = { showDropdown = !showDropdown },
                    modifier = Modifier
                    .fillMaxWidth()
                .weight(0.2f) // Større bar øverst
        )

        HomeDropdownMenu(
            expanded = showDropdown,
            homes = listOf("Solveien 12", "Haugenstien 3", "Energigata 45"),
            onDismiss = { showDropdown = false },
            onSelectHome = { home -> selectedHome = home },
            onAddHome = { /* TODO: Naviger til boligregistrering */ }
        )
    }
}
*/