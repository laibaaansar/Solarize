package no.uio.ifi.in2000.team39.ui.userprofile.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
fun InfoPopup(onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(),
            shape = RoundedCornerShape(0.dp),
            tonalElevation = 8.dp,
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
                    text = "Lær mer om solcellepaneler",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(Modifier.height(20.dp))

                InfoSection(
                    title = "Fordeler i Norge",
                    emoji = "",
                    items = listOf(
                        "Kaldt klima vil si høyere effektivitet. Solcellepaneler yter faktisk bedre når de er kalde. -5°C er nærmest ideelt." ,
                        "Lange, lyse sommerdager gir høy produksjon."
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
                    title = "Økonomi og støtteordninger",
                    emoji = "",
                    items = listOf(
                        "Enova gir støtte opptil 32.500 kr for å produsere din egen strøm.",
                        "Gjelder både helårsboliger og fritidsboliger.",
                        "Ekstra støtte mulig for batteri og energilagring, dersom du også ønsker å lagre strømmen du produserer.",
                        "Les mer på enova.no for oppdatert informasjon."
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
                    title = "Kostnad og lønnsomhet",
                    emoji = "",
                    items = listOf(
                        "Installering koster typisk mellom 60.000–140.000 kr.",
                        "Lønnsomhet avhenger av strømpris, panelareal og innstråling.",
                        "Virkningsgraden til en solcelle angir hvor effektivt den konverterer sollys til elektrisitet. Virkningsgrad for paneler ligger ofte mellom 18–22 %."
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
                    title = "Hva appen hjelper deg med",
                    emoji = "",
                    items = listOf(
                        "Estimerer produksjon (kWh) basert på takdata og geografisk plassering.",
                        "Henter værdata fra Frost og PVGIS for nøyaktighet.",
                        "Beregner besparelse sammenlignet med strømprisene"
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
                    title = "Forskjellige typene solceller",
                    emoji = "",
                    items = listOf(
                        "Monokrystallinske paneler: De er mørke i fargen, krever lite plass og passer godt på små tak med høyt energibehov.",
                        "Tynnfilmssolceller (amorfe): Veldig fleksible og lette. Lavere effektivitet, men kan være nyttige på buede eller spesielle overflater. ",
                        "Polykrystallinske solceller: Litt lavere effekt, men ofte billigere. De har en blålig farge og passer best der det er god plass på taket.",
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
                    title = "Hvordan komme i gang?",
                    emoji = "",
                    items = listOf(
                        "1. Finn ut om det kan være aktuelt å installere solcellepaneler på din bolig",
                        "3. Få en befaring eller vurdering av takets egnethet",
                        "4. Installatøren fester solcellepanelene til taket ditt",
                        "5. Få det godkjent og søk støtte fra Enova",
                        "Start å produsere din egen strøm!"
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
                    title = "Navigering i appen",
                    emoji = "",
                    items = listOf(
                        "Legg til bolig fra kartskjermen: Søk på ønsket adresse og fyll inn takets lengde, bredde, vinkel og retning.",
                        "Hovedsiden viser estimert strømproduksjon og besparelse basert bolig og værdata. Trykk på grafen for detaljerte analyser måned for måned.\",",
                        "På profilsiden finner du informasjon om valgt bolig, med mulighet for å bytte eller slette bolig.",
                        "Gå til Innstillinger for å aktivere mørk modus, lese personvernpolicy eller tilbakestille appdata."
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
                    emoji = "",
                    items = listOf(
                        "Hva skjer med overskuddsstrøm?\n– Du kan selge overskuddsstrøm tilbake til strømnettet og få betalt fra strømleverandøren din.",
                        "Fungerer solceller på vinteren?\n– Ja, men produksjonen er lavere. Solceller fungerer faktisk best i kaldt vær, men snø og mørketid reduserer produksjonen.",
                        "Hva skjer når det er overskyet?\n– Solceller produserer fortsatt strøm, men mindre enn på solrike dager.",
                        "Hvor mye kan jeg spare?\n– Det varierer, men mange sparer flere tusen kroner i året, spesielt med høye strømpriser.",
                        "Trenger jeg vedlikehold?\n– Nei, solceller er nesten vedlikeholdsfrie. Du bør likevel fjerne snø og smuss for best effekt.",
                        "Hvor lenge varer solcellepaneler?\n– De fleste har en levetid på 25–30 år og kommer med garanti på 20–25 år.",
                        "Må jeg ha batteri?\n– Nei, men batterier kan lagre strøm til senere bruk og gjøre deg mindre avhengig av strømnettet.",
                        "Hva skjer når jeg ikke er hjemme?\n– Strømmen du ikke bruker, sendes til nettet automatisk – du taper ikke produksjon."
                    )
                )
            }
        }
    }
}