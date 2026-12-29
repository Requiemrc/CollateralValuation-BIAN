package com.urp.collateralvaluation.data

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class Valuation(
    val collateralassetadministrationid: String,
    val valuationid: String,
    val collateralAssetType: String? = null,
    val valuationType: String? = null,
    val valuationDate: String? = null,
    val valuationAmount: Double? = null,
    val currency: String? = null,
    val appraiser: String? = null,
    val status: String? = null
)

sealed interface ValuationResult {
    data class Success(val valuation: Valuation) : ValuationResult
    data object NotFound : ValuationResult
    data class Error(val message: String) : ValuationResult
}

class ValuationApi(private val baseUrl: String) {

    private val client = HttpClient(OkHttp) {
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true })
        }
    }

    // BIAN: GET /CollateralAssetAdministration/{cr-id}/Valuation/{bq-id}/Retrieve
    suspend fun retrieve(assetId: String, valuationId: String): ValuationResult = try {
        val response = client.get(
            "$baseUrl/CollateralAssetAdministration/${assetId.trim()}/Valuation/${valuationId.trim()}/Retrieve"
        )
        when (response.status) {
            HttpStatusCode.OK -> ValuationResult.Success(response.body())
            HttpStatusCode.NotFound -> ValuationResult.NotFound
            else -> ValuationResult.Error("Error del servidor (${response.status.value})")
        }
    } catch (e: Exception) {
        ValuationResult.Error("No se pudo conectar. Intentalo de nuevo: ${e.message}")
    }
}