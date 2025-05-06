package no.uio.ifi.in2000.team39.ui.production.savinggraph

import android.graphics.Color
import android.view.ViewGroup
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import no.uio.ifi.in2000.team39.ui.production.model.MonthlyCostData

@Composable
fun SavingGraph(data: List<MonthlyCostData>, modifier: Modifier = Modifier) {
    val context = LocalContext.current

    AndroidView(
        factory = {
            BarChart(context).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )

                // General styling
                setFitBars(true)
                description.isEnabled = false
                axisRight.isEnabled = false

                xAxis.position = XAxis.XAxisPosition.BOTTOM
                xAxis.granularity = 1f
                xAxis.setDrawGridLines(false)

                axisLeft.setDrawGridLines(false)
                axisLeft.axisMinimum = 0f

                legend.isEnabled = false
            }
        },
        update = { chart ->
            val entries = data.mapIndexed { index, item ->
                BarEntry(index.toFloat(), item.costEquivalent.toFloat())
            }

            val dataSet = BarDataSet(entries, "Besparelse").apply {
                color = Color.rgb(60, 180, 75) // green
                valueTextColor = Color.BLACK
                valueTextSize = 12f
            }

            val barData = BarData(dataSet)
            chart.data = barData

            // X-akse
            val monthLabels = listOf(
                "Jan", "Feb", "Mar", "Apr", "Mai", "Jun",
                "Jul", "Aug", "Sep", "Okt", "Nov", "Des"
            )

            chart.xAxis.valueFormatter = IndexAxisValueFormatter(
                data.map { monthLabels[it.month - 1] }
            )

            chart.invalidate() // refresh chart
        },
        modifier = modifier
            .fillMaxWidth()
            .height(250.dp)
    )
}