package com.example.kritidemoapplication.network

import com.example.kritidemoapplication.model.HoldingsResponse
import retrofit2.http.GET

interface HoldingsApi {
    @GET("/")
    suspend fun getHoldings(): HoldingsResponse
}
