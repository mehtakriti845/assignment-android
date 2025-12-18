package com.example.kritidemoapplication.data

import com.example.kritidemoapplication.model.Holding
import com.example.kritidemoapplication.network.HoldingsApi

data class RepositoryResult<T>(val data: T, val isFromCache: Boolean)

interface HoldingsRepository {
    suspend fun getHoldings(): RepositoryResult<List<Holding>>
}

class HoldingsRepositoryImpl(
    private val api: HoldingsApi,
    private val dao: HoldingsDao
) : HoldingsRepository {
    override suspend fun getHoldings(): RepositoryResult<List<Holding>> {
        try {
            val response = api.getHoldings()
            val holdings = response.data?.userHolding ?: emptyList()

            if (holdings.isNotEmpty()) {
                try {
                    dao.clearAll()
                    dao.insertAll(holdings)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
            return RepositoryResult(holdings, false)
        } catch (e: Exception) {
            val cached = dao.getAllHoldingsList()
            if (cached.isNotEmpty()) {
                return RepositoryResult(cached, true)
            } else {
                throw e
            }
        }
    }
}
