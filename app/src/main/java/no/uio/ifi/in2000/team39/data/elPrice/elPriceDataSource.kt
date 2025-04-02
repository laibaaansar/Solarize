package no.uio.ifi.in2000.team39.data.elPrice

import no.uio.ifi.in2000.team39.model.ElectricityPrice
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path

interface ElPriceApi {
    @GET("api/v1/prices/{year}/{date}_{area}.json")
    suspend fun getDailyPrices(
        @Path("year") year: Int,
        @Path("date") date: String,
        @Path("area") area: String = "NO5"
    ): List<ElectricityPrice>
}


object ElPriceApiClient {
    private const val BASE_URL = "https://www.hvakosterstrommen.no/"

    val retrofitService: ElPriceApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ElPriceApi::class.java)
    }
}
