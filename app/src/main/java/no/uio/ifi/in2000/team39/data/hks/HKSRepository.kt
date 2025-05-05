package no.uio.ifi.in2000.team39.data.hks

import android.util.Log
import no.uio.ifi.in2000.team39.model.hks.HKSParams
import no.uio.ifi.in2000.team39.model.hks.HKSPriceData
import java.util.Calendar
import javax.inject.Inject

class HKSRepository @Inject constructor(
    private val dataSource: HKSDataSource
) {

    suspend fun getElectricityPrices(params: HKSParams): List<HKSPriceData> {
        return dataSource.fetchElectricityPrices(params)
    }

    suspend fun getCalculatedMonthlyAveragePrices(params: HKSParams): List<Double> {
        val year = params.year.toInt()

        val monthlyPrices = MutableList(12) { mutableListOf<Double>() }
        val calendar = Calendar.getInstance()

        for (month in 1..12) {
            calendar.set(year, month - 1, 1)
                val dayParams = HKSParams(
                    year = year.toString(),
                    month = "%02d".format(month),
                    day = 10.toString(),
                    area = params.area
                )
                Log.d("api", "Sender dayParams: $dayParams")
                try {
                    val prices = getElectricityPrices(dayParams)
                    Log.d("api", "Resultat $prices")
                    Log.d("api", "Gjort api kall for $year-${"%02d".format(month)}-15")
                    prices.forEach { monthlyPrices[month - 1].add(it.NOK_per_kWh) }
                } catch (e: Exception) {
                    Log.e("HKSRepository", "Feil ved henting av priser for $year-${"%02d".format(month)}-15}: ${e.message}")
                }
        }

        return monthlyPrices.map {
            if (it.isNotEmpty()) it.average() else 1.0
        }


    }
}
