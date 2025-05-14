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

    // Attempt to extract street + number
    val displayParts = display.split(",").firstOrNull()?.trim() ?: ""
    val displayWords = displayParts.split(" ")

    val parsedNumber = address?.house_number ?: displayWords.lastOrNull { it.any { c -> c.isDigit() } }
    val parsedRoad = address?.road ?: displayWords.dropLast(1).joinToString(" ").takeIf { it.isNotBlank() }

    // Endringer for validness
    val takArealInt = takareal.toIntOrNull()
    val vinkelInt = vinkel.toIntOrNull()

    val isTakarealValid = takArealInt != null && takArealInt > 0
    val isVinkelValid = vinkelInt != null && vinkelInt in 0..360
    val isRetningValid = retning.isNotBlank()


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
        Text(text = "Legg til bolig", fontSize = 20.sp)

        if (fullAddress.isNotBlank()) {
            Text(text = "Adresse: $fullAddress", fontSize = 16.sp)
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = takareal,
            onValueChange = { if (it.all { char -> char.isDigit() }) takareal = it },
            label = { Text("Takareal (m²)") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done)
        )
        if (takareal.isNotBlank() && !isTakarealValid) {
            Text(
                "Takareal må kun være et positivt heltall!",
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 4.dp),
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = vinkel,
            onValueChange = { if (it.all { char -> char.isDigit() }) vinkel = it },
            label = { Text("Takvinkel (i grader)") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done)
        )
        if (vinkel.isNotBlank() && !isVinkelValid) {
            Text(
                "Vinkel kan kun være mellom 0 og 360!",
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 4.dp),
                style = MaterialTheme.typography.bodyMedium
            )
        }


        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = retning,
            onValueChange = { if (it.all { char -> char.isDigit() }) retning = it },
            label = { Text("Takretning (N = 0°, Ø = 90°, S = 180°, V = 270°)") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done)
        )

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