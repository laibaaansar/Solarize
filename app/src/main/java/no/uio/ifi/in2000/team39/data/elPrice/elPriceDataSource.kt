package no.uio.ifi.in2000.team39.data.elPrice

import no.uio.ifi.in2000.team39.model.ElectricityPrice
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

interface ElPriceApi {
    @GET("api/v1/prices/2022/10-17_NO1.json")
    suspend fun getElectricityPrices(): List<ElectricityPrice>
}

object ElPriceApiClient {
    private const val BASE_URL = "https://www.hvakosterstrommen.no/"

    val retrofitService: ElPriceApi by lazy {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())  // eller Moshi om du foretrekker
            .build()

        retrofit.create(ElPriceApi::class.java)
    }
}
