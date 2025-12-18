package com.example.kritidemoapplication.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.kritidemoapplication.model.Holding

@Dao
interface HoldingsDao {
    @Query("SELECT * FROM holdings")
    suspend fun getAllHoldingsList(): List<Holding>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(holdings: List<Holding>)

    @Query("DELETE FROM holdings")
    suspend fun clearAll()
}
