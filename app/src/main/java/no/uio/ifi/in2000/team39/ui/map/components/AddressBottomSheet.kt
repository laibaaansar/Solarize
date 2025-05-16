package no.uio.ifi.in2000.team39.ui.map.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import no.uio.ifi.in2000.team39.model.map.GeocodingResult
import no.uio.ifi.in2000.team39.model.map.components.AddressInputValidator as Validator

@Composable
fun AddressBottomSheet(
    geocodingResult: GeocodingResult?,
    onSave: (String, String, String, String, String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    var lengde by remember { mutableStateOf("") }
    var bredde by remember { mutableStateOf("") }
    var vinkel by remember { mutableStateOf("") }
    var retning by remember { mutableStateOf("") }

    val address = geocodingResult?.address
    val display = geocodingResult?.displayName ?: ""
    val displayWords = display.split(",").firstOrNull()?.trim()?.split(" ") ?: emptyList()

    val parsedNumber = address?.house_number ?: displayWords.lastOrNull { it.any { c -> c.isDigit() } }
    val parsedRoad = address?.road ?: displayWords.dropLast(1).joinToString(" ").takeIf { it.isNotBlank() }

    val isLengdeValid = Validator.isPositiveDouble(lengde)
    val isBreddeValid = Validator.isPositiveDouble(bredde)
    val isVinkelValid = Validator.isAngleValid(vinkel)
    val isRetningValid = Validator.isDirectionValid(retning)
    val isAddressValid = !parsedRoad.isNullOrBlank()
    val isValid = isAddressValid && isLengdeValid && isBreddeValid && isVinkelValid && isRetningValid

    val fullAddress = buildString {
        if (!parsedRoad.isNullOrBlank()) {
            append(parsedRoad)
            if (!parsedNumber.isNullOrBlank()) {
                append(" $parsedNumber")
            }
        }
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
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Legg til bolig", style = MaterialTheme.typography.headlineSmall, color= MaterialTheme.colorScheme.primary)

        if (fullAddress.isNotBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text("Adresse: $fullAddress", style = MaterialTheme.typography.bodyLarge,color = MaterialTheme.colorScheme.primary)
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = lengde,
            onValueChange = {
                if (Validator.isDigitsOrDot(it)) lengde = it
            },
            label = { Text("Taklengde (m)") },
            isError = !isLengdeValid && lengde.isNotBlank(),
            supportingText = {
                if (!isLengdeValid && lengde.isNotBlank())
                    Text("Taklengde må være positiv")
            },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions.Default.copy(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Next
            ),
            colors = OutlinedTextFieldDefaults.colors( focusedTextColor = MaterialTheme.colorScheme.primary,)
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = bredde,
            onValueChange = {
                if (Validator.isDigitsOrDot(it)) bredde = it
            },
            label = { Text("Takbredde (m)") },
            isError = !isBreddeValid && bredde.isNotBlank(),
            supportingText = {
                if (!isBreddeValid && bredde.isNotBlank())
                    Text("Takbredde må være positiv")
            },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions.Default.copy(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Next
            ),
            colors = OutlinedTextFieldDefaults.colors( focusedTextColor = MaterialTheme.colorScheme.primary,)
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = vinkel,
            onValueChange = {
                if (Validator.isDigitsOnly(it)) vinkel = Validator.clampAngle(it)
            },
            label = { Text("Takvinkel (i grader)") },
            supportingText = {
                if (vinkel == "180") Text("180° er maks for takvinkel")
            },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions.Default.copy(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Next
            ),
            colors = OutlinedTextFieldDefaults.colors(       )
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = retning,
            onValueChange = {
                if (Validator.isDigitsOnly(it)) retning = Validator.clampDirection(it)
            },
            label = { Text("Takretning (N = 0°, Ø = 90°, S = 180°, V = 270°)") },
            supportingText = {
                if (retning == "359") Text("359° er maks for kompassretning")
            },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions.Default.copy(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done,
              ),
            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = MaterialTheme.colorScheme.primary)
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
                Text("Avbryt", color = MaterialTheme.colorScheme.primary)
            }

            OutlinedButton(
                onClick = {
                    onSave(fullAddress, lengde, bredde, vinkel, retning)
                },
                enabled = isValid,
                modifier = Modifier.weight(1f)
            ) {
                Text("Lagre", color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}