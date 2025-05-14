package no.uio.ifi.in2000.team39.ui.map.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import no.uio.ifi.in2000.team39.model.map.GeocodingResult
import no.uio.ifi.in2000.team39.model.map.components.AddressInputValidator as Validator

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

    val displayWords = display.split(",").firstOrNull()?.trim()?.split(" ") ?: emptyList()

    val parsedNumber = address?.house_number ?: displayWords.lastOrNull { it.any { c -> c.isDigit() } }
    val parsedRoad = address?.road ?: displayWords.dropLast(1).joinToString(" ").takeIf { it.isNotBlank() }

    val isTakarealValid = Validator.isPositiveInt(takareal)
    val isVinkelValid = Validator.isAngleValid(vinkel)
    val isRetningValid = Validator.isDirectionValid(retning)

    val isAddressValid = !parsedRoad.isNullOrBlank() && !parsedNumber.isNullOrBlank()
    val isValid = isAddressValid && isTakarealValid && isVinkelValid && isRetningValid

    val fullAddress = buildString {
        if (!parsedRoad.isNullOrBlank() && !parsedNumber.isNullOrBlank()) append("$parsedRoad $parsedNumber")
        address?.let { addr ->
            if (!addr.postcode.isNullOrBlank()) append(", ${addr.postcode}")
            if (!addr.city.isNullOrBlank()) append(", ${addr.city}")
            else if (!addr.town.isNullOrBlank()) append(", ${addr.town}")
            else if (!addr.village.isNullOrBlank()) append(", ${addr.village}")
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Legg til bolig", style = MaterialTheme.typography.headlineSmall)

        if (fullAddress.isNotBlank()) {
            Text("Adresse: $fullAddress", fontSize = 16.sp)
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = takareal,
            onValueChange = {
                if (Validator.isDigitsOnly(it)) {
                    takareal = Validator.clampArea(it)
                }
            },
            label = { Text("Takareal (m²)") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions.Default.copy(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done
            )
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = vinkel,
            onValueChange = {
                if (Validator.isDigitsOnly(it)) {
                    vinkel = Validator.clampAngle(it)
                }
            },
            label = { Text("Takvinkel (i grader)") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions.Default.copy(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done
            )
        )
        if (vinkel == "180") {
            Text(
                "180° er maks for takvinkel",
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.fillMaxWidth().padding(start = 4.dp),
                style = MaterialTheme.typography.bodyMedium
            )
        } else if (vinkel.isNotBlank() && !isVinkelValid) {
            Text(
                "Vinkel må være mellom 0 og 180!",
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.fillMaxWidth().padding(start = 4.dp),
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = retning,
            onValueChange = {
                if (Validator.isDigitsOnly(it)) {
                    retning = Validator.clampDirection(it)
                }
            },
            label = { Text("Takretning (N = 0°, Ø = 90°, S = 180°, V = 270°)") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions.Default.copy(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done
            )
        )
        if (retning == "359") {
            Text(
                "359° er maks for kompassretning",
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.fillMaxWidth().padding(start = 4.dp),
                style = MaterialTheme.typography.bodyMedium
            )
        } else if (retning.isNotBlank() && !isRetningValid) {
            Text(
                "Retning må være mellom 0 og 359!",
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.fillMaxWidth().padding(start = 4.dp),
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier.weight(1f)
            ) {
                Text("Avbryt")
            }

            Button(
                onClick = {
                    onSave(fullAddress, takareal, vinkel, retning)
                },
                enabled = isValid,
                modifier = Modifier.weight(1f)
            ) {
                Text("Lagre")
            }
        }
    }
}