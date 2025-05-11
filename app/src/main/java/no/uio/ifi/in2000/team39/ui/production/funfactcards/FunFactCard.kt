package no.uio.ifi.in2000.team39.ui.production.funfactcards


import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.clickable
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import no.uio.ifi.in2000.team39.ui.theme.BrownText
import no.uio.ifi.in2000.team39.ui.theme.White
import androidx.compose.foundation.border


@Composable
fun FunFactCard(title: String, fact: String) {
    Card(
        modifier = Modifier
            .padding(8.dp)
            .width(240.dp)
            .shadow(4.dp, RoundedCornerShape(16.dp))
            .border(
                BorderStroke(2.dp, BrownText),
                shape = RoundedCornerShape(16.dp)
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = BrownText)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = fact, fontSize = 14.sp, color = BrownText)
        }
    }
}


@Preview
@Composable
fun cardpreveiw(){
    FunFactCard("hei", "info")
}




