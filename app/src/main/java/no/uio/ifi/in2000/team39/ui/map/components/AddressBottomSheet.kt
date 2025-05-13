package no.uio.ifi.in2000.team39.ui.map.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import no.uio.ifi.in2000.team39.model.map.GeocodingResult

@Composable
fun AddressBottomSheet(
    geocodingResult: GeocodingResult?,
    onSave: (String, String, String, String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    var takareal by remember { mutableStateOf("") }
    var vinkel by remember { mutableStateOf("") }
    var retning by remember { mutableStateOf("") }

    val address = geocodingResult?.address
    val display = geocodingResult?.displayName ?: ""

// Try to extract road and number from displayName as fallback
// Example input: "Ravnkroken 60C, 1254, Oslo, Norway"
    val displayParts = display.split(",").firstOrNull()?.trim() ?: ""
    val displayWords = displayParts.split(" ")

    val parsedNumber = displayWords.lastOrNull { it.any { c -> c.isDigit() } }
    val parsedRoad = displayWords.dropLast(1).joinToString(" ").takeIf { it.isNotBlank() }

// Prefer structured fields if present
    val road = address?.road ?: parsedRoad
    val number = address?.house_number ?: parsedNumber

    val isValid = !road.isNullOrBlank() && !number.isNullOrBlank()


    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Legg til bolig", fontSize = 20.sp)

        Spacer(modifier = Modifier.height(16.dp))

        // DEBUG info
        Text("DEBUG: road=$road, number=$number", fontSize = 12.sp)

        OutlinedTextField(
            value = takareal,
            onValueChange = { takareal = it },
            label = { Text("Takareal") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = vinkel,
            onValueChange = { vinkel = it },
            label = { Text("Vinkel") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = retning,
            onValueChange = { retning = it },
            label = { Text("Retning") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            OutlinedButton(onClick = onDismiss) {
                Text("Avbryt")
            }

            Button(
                onClick = {
                    onSave("$road $number", takareal, vinkel, retning)
                },
                enabled = isValid
            ) {
                Text("Legg til bolig")
            }
        }
    }
}