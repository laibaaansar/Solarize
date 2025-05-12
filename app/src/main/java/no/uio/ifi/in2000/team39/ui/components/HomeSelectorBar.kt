package no.uio.ifi.in2000.team39.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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
import no.uio.ifi.in2000.team39.ui.theme.BrownText
import no.uio.ifi.in2000.team39.ui.theme.White

@Composable
fun HomeSelectorBarDropdown(
    selectedHome: Home?,
    homes: List<Home>,
    onHomeSelected: (Home) -> Unit,
    onAddHome: () -> Unit,
    onDeleteHome: (Home) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        Surface(
            color = White,
            border = BorderStroke(2.dp, BrownText),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = 8.dp)
                .clickable { expanded = true }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Home,
                    contentDescription = "Hus",
                    tint = BrownText
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = selectedHome?.address ?: "Velg bolig",
                    color = BrownText,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = "Åpne meny",
                    tint = BrownText
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .background(White, shape = RoundedCornerShape(12.dp))
        ) {
            homes.forEach { home ->
                DropdownMenuItem(
                    text = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = home.address,
                                modifier = Modifier.weight(1f),
                                color = BrownText
                            )
                            IconButton(onClick = {
                                onDeleteHome(home)
                                expanded = false
                            }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Slett",
                                    tint = BrownText
                                )
                            }
                        }
                    },
                    onClick = {
                        onHomeSelected(home)
                        expanded = false
                    }
                )
            }

            HorizontalDivider(color = BrownText.copy(alpha = 0.3f))

            DropdownMenuItem(
                text = {
                    Row {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            tint = BrownText
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Legg til bolig", color = BrownText)

                    }
                },
                onClick = {
                    onAddHome()
                    expanded = false
                }
            )
        }
    }
}
