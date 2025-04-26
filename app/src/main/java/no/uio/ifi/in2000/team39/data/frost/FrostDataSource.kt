package no.uio.ifi.in2000.team39.data.frost

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get

import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.json

import kotlinx.serialization.json.Json
import no.uio.ifi.in2000.team39.model.frost.FrostStationResponse
import no.uio.ifi.in2000.team39.model.frost.FrostWeatherResponse
import javax.inject.Inject
import javax.inject.Named


class FrostDataSource @Inject constructor(
    @Named("FrostHttpClient") private val ktorHttpClient: HttpClient
) {

    suspend fun getNearestStationIdResponse(
        lat : Double,
        lon : Double
    ) : FrostStationResponse {
        return ktorHttpClient.get("sources/v0.jsonld?") {
            parameter("types", "SensorSystem")
            parameter("geometry", "nearest(POINT($lon $lat))")
        }.body()
    }

    suspend fun getWeatherObservationsResponse(
        stationId: String,
        elements: List<String>,
        startDate: String,
        endDate: String
    ): FrostWeatherResponse {
        return ktorHttpClient.get("observations/v0.jsonld") {
            parameter("sources", stationId)
            parameter("elements", elements.joinToString(","))
            parameter("referencetime", "$startDate/$endDate")
        }.body()
    }
/// FIKS KANKSJE LEVEL TIL DEFAULT
}

/// KAN LAGE EN APISERVICE OGSÅ
