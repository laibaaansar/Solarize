package no.uio.ifi.in2000.team39.data.elPrice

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
import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlin.random.Random

// Grafen skal vise:
// Spotpris – altså den faktiske prisen fra strømleverandøren (uten strømstøtte).
// Effektiv pris etter strømstøtte – prisen husholdningen faktisk betaler etter at støtte er trukket fra.

// grafen viser ikke dato enda, bare tall for de 365 dagene det siste året.
@Composable
fun StromGraf() {
    val context = LocalContext.current
    val chartView = remember { LineChart(context) }
    val coroutineScope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(true) }
    var isError by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "Strømpriser siste 12 måneder",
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
                    .weight(1f) // grafen tar resten av høyden
            )
        }
    }


    LaunchedEffect(Unit) {
        coroutineScope.launch {
            try {
                val api = ElPriceApiClient.retrofitService

                val calendar = Calendar.getInstance()
                val endDate = calendar.time
                calendar.add(Calendar.YEAR, -1)
                val startDate = calendar.time

                val tempCalendar = Calendar.getInstance()
                tempCalendar.time = startDate

                var index = 0f

                val spotEntries = mutableListOf<Entry>()
                val effektiveEntries = mutableListOf<Entry>()

                while (!tempCalendar.time.after(endDate)) {
                    val year = tempCalendar.get(Calendar.YEAR)
                    val month = tempCalendar.get(Calendar.MONTH) + 1
                    val day = tempCalendar.get(Calendar.DAY_OF_MONTH)

                    val dateStr = String.format("%02d-%02d", month, day)

                    try {
                        val response = api.getDailyPrices(year, dateStr)
                        if (response.isNotEmpty()) {
                            val avg = response.map { it.nokPerKWh }.average()
                            spotEntries.add(Entry(index, avg.toFloat()))

                            val terskel = 0.75
                            val støtteandel = 0.90
                            val effektivPris = if (avg > terskel) {
                                terskel + (avg - terskel) * (1 - støtteandel)
                            } else {
                                avg
                            }
                            effektiveEntries.add(Entry(index, effektivPris.toFloat()))
                            index++
                        }
                    } catch (_: Exception) {
                        // hopp over dag med feil
                    }

                    tempCalendar.add(Calendar.DAY_OF_MONTH, 1)
                }

                setupLineChart(
                    chart = chartView,
                    spotEntries = spotEntries,
                    effektiveEntries = effektiveEntries,
                    description = "Strømpris og effektiv pris med støtte (12 mnd)"
                )

                isLoading = false
            } catch (e: Exception) {
                isError = true
                isLoading = false
            }
        }
    }
}

//En Compose Preview som viser hvordan grafen ser ut



@Composable
fun rememberLineChart(context: Context): LineChart {
    return remember { LineChart(context) }
}

fun setupLineChart(
    chart: LineChart,
    spotEntries: List<Entry>,
    effektiveEntries: List<Entry>,
    description: String
) {
    val spotDataSet = LineDataSet(spotEntries, "Spotpris (kr/kWh)").apply {
        color = Color.BLUE
        setDrawCircles(false)
        lineWidth = 2f
    }

    val støtteDataSet = LineDataSet(effektiveEntries, "Effektiv pris etter strømstøtte").apply {
        color = Color.GREEN
        setDrawCircles(false)
        lineWidth = 2f
    }

    chart.data = LineData(spotDataSet, støtteDataSet)
    chart.description.text = description
    chart.axisRight.isEnabled = false
    chart.invalidate()
}



@Composable
fun StromGrafPreview() {
    val context = LocalContext.current
    val chartView = remember { LineChart(context) }

    // Fyll med tilfeldig dummy data for preview
    val spotEntries = List(30) { index ->
        Entry(index.toFloat(), Random.nextDouble(0.6, 1.2).toFloat())
    }
    val effektiveEntries = spotEntries.map {
        val pris = it.y
        val terskel = 0.75f
        val støtteandel = 0.90f
        val effektivPris = if (pris > terskel) {
            terskel + (pris - terskel) * (1 - støtteandel)
        } else {
            pris
        }
        Entry(it.x, effektivPris)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "Strømpriser siste 30 dager (Dummy)",
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(16.dp)
        )

        AndroidView(
            factory = { chartView },
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
        ) {
            setupLineChart(
                chart = it,
                spotEntries = spotEntries,
                effektiveEntries = effektiveEntries,
                description = "Dummy strømpris og støtte"
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 400, heightDp = 400)
@Composable
fun PreviewStrømGraf() {
    StromGrafPreview()}
