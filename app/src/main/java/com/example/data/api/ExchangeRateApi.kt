package com.example.data.api

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Url

@JsonClass(generateAdapter = true)
data class FawazCurrencyResponse(
    val date: String? = null,
    val jod: Map<String, Double>? = null
)

@JsonClass(generateAdapter = true)
data class OpenErApiResponse(
    val result: String? = null,
    val time_last_update_unix: Long? = null,
    val base_code: String? = null,
    val rates: Map<String, Double>? = null
)

@JsonClass(generateAdapter = true)
data class ExchangeRateApiResponse(
    val base: String? = null,
    val date: String? = null,
    val rates: Map<String, Double>? = null
)

interface ExchangeRateApi {

    @GET
    suspend fun getOpenErRates(
        @Url url: String = "https://open.er-api.com/v6/latest/USD"
    ): Response<OpenErApiResponse>

    @GET
    suspend fun getRatesForBase(
        @Url url: String
    ): Response<OpenErApiResponse>

    @GET
    suspend fun getStandardExchangeRates(
        @Url url: String = "https://api.exchangerate-api.com/v4/latest/USD"
    ): Response<ExchangeRateApiResponse>
}

