package no.uio.ifi.in2000.team39.ui.map.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AddressBottomSheet(
    address: String?,
    onSave: (String, String, String) -> Unit, // Endret onSave-parameter for å inkludere retning
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    var takareal by remember { mutableStateOf("") }
    var vinkel by remember { mutableStateOf("") }
    var retning by remember { mutableStateOf("") } // Ny state for takretning

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "Legg til bolig", fontSize = 20.sp)
        address?.let {
            Text(text = "Adresse: $it", fontSize = 16.sp)
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = takareal,
            onValueChange = { takareal = it },
            label = { Text("Takareal (m²)") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = vinkel,
            onValueChange = { vinkel = it },
            label = { Text("Takvinkel (grader)") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = retning,
            onValueChange = { retning = it },
            label = { Text("Takretning (f.eks. S = 0, N = 180, Ø = -90, V = 90)") },
            modifier = Modifier.fillMaxWidth()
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
                onClick = { onSave(takareal, vinkel, retning) }, // Oppdatert onSave-kall
                modifier = Modifier.weight(1f)
            ) {
                Text("Lagre")
            }
        }
    }
}