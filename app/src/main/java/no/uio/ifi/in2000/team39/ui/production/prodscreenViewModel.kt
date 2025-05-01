package no.uio.ifi.in2000.team39.ui.production

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team39.data.hks.HKSRepository
import no.uio.ifi.in2000.team39.data.map.MapRepository
import no.uio.ifi.in2000.team39.data.pvgis.PVGISRepository
import javax.inject.Inject

@HiltViewModel
class ProdscreenViewModel @Inject constructor(
    private val hksRepository: HKSRepository,
    private val pvgisRepository: PVGISRepository
) : ViewModel() {




}




fun gjennomsnittlig_kWh_pris(){

}

fun maanedlig_besparelse_kroner(){

}

