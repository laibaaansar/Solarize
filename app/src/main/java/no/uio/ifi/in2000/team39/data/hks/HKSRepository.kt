package no.uio.ifi.in2000.team39.data.hks

import android.util.Log
import no.uio.ifi.in2000.team39.model.hks.HKSParams
import no.uio.ifi.in2000.team39.model.hks.HKSPriceData
import java.util.Calendar
import javax.inject.Inject

class HKSRepository @Inject constructor(
    private val dataSource: HKSDataSource
) {
    private var cachedResponse: List<HKSPriceData>? = null

    suspend fun getElectricityPrices(params: HKSParams): List<HKSPriceData> {
        return cachedResponse ?: run {
            val response = dataSource.fetchElectricityPrices(params)
            cachedResponse = response
            response
        }
    }

    suspend fun getCalculatedMonthlyAveragePrices(params: HKSParams): List<Double> {
        val year = params.year.toInt()

        val monthlyPrices = MutableList(12) { mutableListOf<Double>() }
        val calendar = Calendar.getInstance()

        for (month in 1..12) {
            calendar.set(year, month - 1, 1)
            val daysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)

            for (day in 1..daysInMonth) {
                val dayParams = HKSParams(
                    year = year.toString(),
                    month = "%02d".format(month),
                    day = "%02d".format(day),
                    area = params.area
                )
                try {
                    val prices = getElectricityPrices(dayParams)
                    Log.d("api", "Resultat $prices")
                    Log.d("api", "Gjort api kall for $year-${"%02d".format(month)}-${"%02d".format(day)}")
                    prices.forEach { monthlyPrices[month - 1].add(it.NOK_per_kWh) }
                } catch (e: Exception) {
                    Log.e("HKSRepository", "Feil ved henting av priser for $year-${"%02d".format(month)}-${"%02d".format(day)}: ${e.message}")
                    // Ignore this day if there's an error
                }
            }
        }

        return monthlyPrices.map {
            if (it.isNotEmpty()) it.average() else 1.0
        }


    }
}
