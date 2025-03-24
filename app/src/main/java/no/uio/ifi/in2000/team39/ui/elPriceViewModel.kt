package no.uio.ifi.in2000.team39.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team39.data.elPrice.ElPriceApiClient
import no.uio.ifi.in2000.team39.data.elPrice.ElPriceRepository
import no.uio.ifi.in2000.team39.model.ElectricityPrice

//  hente strømprisene fra API-et og gjøre dem tilgjengelige for UI-et


class elPriceViewModel : ViewModel() {


    //  private val repository
    //Kobler ViewModel til datastrømmen (fra API via repository).
        private val repository = ElPriceRepository(ElPriceApiClient.retrofitService)


    // private val _prices og val prices
    //_prices er en intern MutableLiveData (kan endres innenfra).
    //prices er den eksponerte, "read-only" versjonen som UI kan observere.
    // Når _prices.value settes, får UI-et automatisk beskjed.
        private val _prices = MutableLiveData<List<ElectricityPrice>>()
        val prices: LiveData<List<ElectricityPrice>> = _prices

    // Kalles av UI (for eksempel i onCreate()).
    //
    //Kjører i en coroutine (viewModelScope.launch) slik at nettverkskallet ikke blokkerer hovedtråden.
    //
    //Henter strømprisene fra repository og setter resultatet inn i _prices, som automatisk pusher det videre til UI.
        fun fetchPrices() {
            viewModelScope.launch {
                try {
                    val result = repository.getPrices()
                    _prices.value = result
                } catch (e: Exception) {
                    // Log error
                }
            }
        }



    }
