package com.example.kritidemoapplication.model

import com.google.gson.annotations.SerializedName

data class HoldingsResponse(
    @SerializedName("data")
    val data: Data? = null
)

data class Data(
    @SerializedName("userHolding")
    val userHolding: List<Holding>? = null
)

@androidx.room.Entity(tableName = "holdings")
data class Holding(
    @androidx.room.PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    @SerializedName("symbol")
    val symbol: String? = null,

    @SerializedName("quantity")
    val quantity: Int? = null,

    @SerializedName("ltp")
    val ltp: Double? = null,

    @SerializedName("avgPrice")
    val avgPrice: Double? = null,

    @SerializedName("close")
    val close: Double? = null
)
