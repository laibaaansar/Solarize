package no.uio.ifi.in2000.team39.ui.solar

import no.uio.ifi.in2000.team39.data.pvgis.PVGISRepository
import no.uio.ifi.in2000.team39.data.pvgis.SolarParams


import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope


import kotlinx.coroutines.launch
class SolarViewModel(
    private val repository: PVGISRepository = PVGISRepository()
) : ViewModel() {

    fun loadProduction() {
        val params = SolarParams(lat = 59.91, lon = 10.75) // harkodet oslo for nå

        viewModelScope.launch {

            Log.d("PVGIS", "Starter API-kall…")
            try {
                val result = repository.getSolarData(params)
                val ey = result.outputs.totals.fixed.E_y
                Log.d("PVGIS", "E_y: $ey kWh")
            } catch (e: Exception) {
                Log.e("PVGIS", "Feil: ${e.message}")
            }
        }
    }
}