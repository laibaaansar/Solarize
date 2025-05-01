package no.uio.ifi.in2000.team39.ui.production.graphscreen


import android.graphics.Color
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import kotlinx.coroutines.launch
import java.util.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlin.random.Random

@Composable
fun kr_saving_graph() {
    val context = LocalContext.current
    val chartView = remember { LineChart(context) }
    val coroutineScope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(true) }
    var isError by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "Forventet besparelse siste 30 dager",
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(16.dp)
        )

        if (isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (isError) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Kunne ikke laste data. Prøv igjen senere.",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        } else {
            AndroidView(
                factory = { chartView },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )
        }
    }

    LaunchedEffect(Unit) {
        coroutineScope.launch {
            try {
                val hksRepo = HKSRepository()
                val calendar = Calendar.getInstance()
                val endDate = calendar.time
                calendar.add(Calendar.DAY_OF_YEAR, -30) // siste 30 dager
                val startDate = calendar.time

                val tempCalendar = Calendar.getInstance()
                tempCalendar.time = startDate

                var index = 0f
                val besparelseEntries = mutableListOf<Entry>()

                while (!tempCalendar.time.after(endDate)) {
                    val year = tempCalendar.get(Calendar.YEAR).toString()
                    val month = String.format("%02d", tempCalendar.get(Calendar.MONTH) + 1)
                    val day = String.format("%02d", tempCalendar.get(Calendar.DAY_OF_MONTH))

                    val params = HKSParams(
                        year = year,
                        month = month,
                        day = day,
                        area = "NO1" // Sett område (Oslo/Østlandet her som eksempel)
                    )

                    try {
                        val prices = hksRepo.getElectricityPrices(params)

                        // La oss anta fake produksjon 0.5 - 5.0 kWh/time
                        prices.forEachIndexed { hourIndex, price ->
                            val producedKWh = Random.nextDouble(0.5, 5.0) // <-- Fake produksjon
                            val besparelseNOK = price.NOK_per_kWh * producedKWh
                            besparelseEntries.add(Entry(index + hourIndex, besparelseNOK.toFloat()))
                        }
                        index += 24f // 24 timer per dag

                    } catch (_: Exception) {
                        // Feil for den dagen, hopp over
                    }

                    tempCalendar.add(Calendar.DAY_OF_MONTH, 1)
                }

                setupSavingsLineChart(
                    chart = chartView,
                    savingsEntries = besparelseEntries,
                    description = "Forventet besparelse siste 30 dager"
                )

                isLoading = false
            } catch (e: Exception) {
                isError = true
                isLoading = false
            }
        }
    }
}



fun setupSavingsLineChart(
    chart: LineChart,
    savingsEntries: List<Entry>,
    description: String
) {
    val savingsDataSet = LineDataSet(savingsEntries, "Beregnet besparelse (NOK)").apply {
        color = Color.MAGENTA
        setDrawCircles(false)
        lineWidth = 2f
    }

    chart.data = LineData(savingsDataSet)
    chart.description.text = description
    chart.axisRight.isEnabled = false
    chart.invalidate()
}



fun gjennomsnittlig_kWh_pris(){

}

fun maanedlig_besparelse_kroner(){

}


