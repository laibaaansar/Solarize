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

//for priview
import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview

import kotlin.random.Random

// Grafen skal vise:
// Spotpris – altså den faktiske prisen fra strømleverandøren (uten strømstøtte).
// Effektiv pris etter strømstøtte – prisen husholdningen faktisk betaler etter at støtte er trukket fra.
@Composable
fun StromGraf() {
    val context = LocalContext.current
    val chartView = remember { LineChart(context) }
    val coroutineScope = rememberCoroutineScope()

    AndroidView(factory = { chartView }) { chart ->
        coroutineScope.launch {
            val entries = mutableListOf<Entry>()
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
                    // Hopp over manglende data
                }

                tempCalendar.add(Calendar.DAY_OF_MONTH, 1)

            }

            setupLineChart(
                chart = chart,
                spotEntries = spotEntries,
                effektiveEntries = effektiveEntries,
                description = "Strømpris og effektiv pris med støtte (12 mnd)"
            )
        }
    }
}



//En Compose Preview som viser hvordan grafen ser ut


@Composable
fun StrømGrafPreview(modifier: Modifier = Modifier) {
}

@Preview(showBackground = true, widthDp = 400, heightDp = 300)
@Composable
fun PreviewStrømGraf() {
    StrømGrafPreview()
}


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
