package no.uio.ifi.in2000.team39.ui.production.funfactcards

import android.content.Context
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.forEach
import no.uio.ifi.in2000.team39.ui.production.ProdscreenViewModel

@Composable
fun FunFactCardDeck(viewModel: ProdscreenViewModel){
    val funFacts = viewModel.funFacts.collectAsState()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)

    ) {
        Spacer(modifier = Modifier.width(8.dp)) // Start padding

        funFacts.value.forEach {
            FunFactCard(title = it.title, fact = it.fact)
        }
        Spacer(modifier = Modifier.width(8.dp)) // End padding

    }
}
