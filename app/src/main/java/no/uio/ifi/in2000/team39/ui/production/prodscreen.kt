package no.uio.ifi.in2000.team39.ui.production


import android.view.View
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.Card
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

@Composable
fun Prodscreen(viewmodel : ProdscreenViewModel) {
    val prodscreenViewModel = viewmodel

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
            .padding(16.dp)
    ) {




        Text("Power", style = MaterialTheme.typography.subtitle1)


        // GRAF
        Spacer(modifier = Modifier.height(8.dp))
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp),
            shape = MaterialTheme.shapes.large,
            elevation = 4.dp
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text("📈 Graf kommer her")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // MINI STATS

        Spacer(modifier = Modifier.height(24.dp))

        Text("Statistics", style = MaterialTheme.typography.subtitle1)

        Spacer(modifier = Modifier.height(8.dp))

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                SmallStatCard("Current Weather", "15 °C")
                SmallStatCard("Annual Saving", "12 000 kr")
            }
    
    
    
    
        }

        Spacer(modifier = Modifier.height(24.dp))
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp),
            shape = MaterialTheme.shapes.large,
            elevation = 4.dp
        ){
            Box(contentAlignment = Alignment.Center) {   
                Text("potensiell kwh produksjon")
        }
        }
       
        
        }
    }




@Composable
fun SmallStatCard(title: String, value: String) {
    Card(
        modifier = Modifier
            .width(160.dp)
            .height(80.dp),
        backgroundColor = Color.White,
        shape = MaterialTheme.shapes.medium,
        elevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(title, style = MaterialTheme.typography.body2, modifier = Modifier)
            Text(value, style = MaterialTheme.typography.h6)
        }
    }
}






@Preview(showBackground = true)
@Composable
fun prodscreenPreview() {
    MaterialTheme {
        val fakeViewModel = ProdscreenViewModel()
        Prodscreen(fakeViewModel)
    }
}
