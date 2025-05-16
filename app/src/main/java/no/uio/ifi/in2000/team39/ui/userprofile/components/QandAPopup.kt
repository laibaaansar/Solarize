package no.uio.ifi.in2000.team39.ui.userprofile.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import no.uio.ifi.in2000.team39.ui.theme.EvenLighter
import androidx.compose.material3.HorizontalDivider

@Composable
fun QandAPopup(onDismiss: () -> Unit) {

    Dialog(onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize(),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .background(color = EvenLighter)
                    .padding(20.dp)
            ) {
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Lukk informasjon",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                Text(
                    text = "Ofte stilte spørsmål",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(Modifier.height(20.dp))

                InfoSection(
                    title = "Ofte stilte spørsmål",
                    items = listOf(
                        "Hva skjer med overskuddsstrøm?\n– Du kan selge overskuddsstrøm tilbake til strømnettet og få betalt fra strømleverandøren din.",
                    )
                )
                HorizontalDivider(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    thickness = 2.dp,
                    color = MaterialTheme.colorScheme.secondary
                )
                InfoSection(
                    title = "Ofte stilte spørsmål",
                    items = listOf(
                        "Fungerer solceller på vinteren?\n– Ja, men produksjonen er lavere. Solceller fungerer faktisk best i kaldt vær, men snø og mørketid reduserer produksjonen.",
                    )
                )

                HorizontalDivider(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    thickness = 2.dp,
                    color = MaterialTheme.colorScheme.secondary
                )
                InfoSection(
                    title = "Ofte stilte spørsmål",
                    items = listOf(
                        "Hva skjer når det er overskyet?\n– Solceller produserer fortsatt strøm, men mindre enn på solrike dager.",
                    )
                )
                HorizontalDivider(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    thickness = 2.dp,
                    color = MaterialTheme.colorScheme.secondary
                )
                InfoSection(
                    title = "Ofte stilte spørsmål",
                    items = listOf(
                        "Hvor mye kan jeg spare?\n– Det varierer, men mange sparer flere tusen kroner i året, spesielt med høye strømpriser.",
                    )
                )
                HorizontalDivider(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    thickness = 2.dp,
                    color = MaterialTheme.colorScheme.secondary
                )
                InfoSection(
                    title = "Ofte stilte spørsmål",
                    items = listOf(
                        "Trenger jeg vedlikehold?\n– Nei, solceller er nesten vedlikeholdsfrie. Du bør likevel fjerne snø og smuss for best effekt.",
                    )
                )
                HorizontalDivider(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    thickness = 2.dp,
                    color = MaterialTheme.colorScheme.secondary
                )
                InfoSection(
                    title = "Ofte stilte spørsmål",
                    items = listOf(
                        "Hvor lenge varer solcellepaneler?\n– De fleste har en levetid på 25–30 år og kommer med garanti på 20–25 år.",
                    )
                )
                HorizontalDivider(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    thickness = 2.dp,
                    color = MaterialTheme.colorScheme.secondary
                )
                InfoSection(
                    title = "Ofte stilte spørsmål",
                    items = listOf(
                        "Må jeg ha batteri?\n– Nei, men batterier kan lagre strøm til senere bruk og gjøre deg mindre avhengig av strømnettet.",
                    )
                )
                HorizontalDivider(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    thickness = 2.dp,
                    color = MaterialTheme.colorScheme.secondary
                )
                InfoSection(
                    title = "Ofte stilte spørsmål",
                    items = listOf(
                        "Hva skjer når jeg ikke er hjemme?\n– Strømmen du ikke bruker, sendes til nettet automatisk – du taper ikke produksjon."
                    )
                )

                HorizontalDivider(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    thickness = 2.dp,
                    color = MaterialTheme.colorScheme.secondary
                )



            }
        }
    }
}