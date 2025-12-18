package com.example.kritidemoapplication.data

import com.example.kritidemoapplication.model.Data
import com.example.kritidemoapplication.model.Holding
import com.example.kritidemoapplication.model.HoldingsResponse
import com.example.kritidemoapplication.network.HoldingsApi
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class HoldingsRepositoryTest {

    private lateinit var api: HoldingsApi
    private lateinit var dao: HoldingsDao
    private lateinit var repository: HoldingsRepositoryImpl

    @Before
    fun setup() {
        api = mockk()
        dao = mockk(relaxed = true)
        repository = HoldingsRepositoryImpl(api, dao)
    }

    @Test
    fun `getHoldings success returns API data and caches it`() = runTest {
        val holdings = listOf(
            Holding(id = 1, symbol = "TCS", quantity = 10, ltp = 100.0, avgPrice = 90.0, close = 105.0)
        )
        val response = HoldingsResponse(data = Data(userHolding = holdings))
        coEvery { api.getHoldings() } returns response

        val result = repository.getHoldings()

        assertEquals(1, result.data.size)
        assertEquals("TCS", result.data[0].symbol)
        assertFalse(result.isFromCache)
        coVerify { dao.clearAll() }
        coVerify { dao.insertAll(holdings) }
    }

    @Test
    fun `getHoldings API failure returns cached data`() = runTest {
        val cachedHoldings = listOf(
            Holding(id = 1, symbol = "CACHED", quantity = 5, ltp = 50.0, avgPrice = 45.0, close = 55.0)
        )
        coEvery { api.getHoldings() } throws Exception("Network error")
        coEvery { dao.getAllHoldingsList() } returns cachedHoldings

        val result = repository.getHoldings()

        assertEquals(1, result.data.size)
        assertEquals("CACHED", result.data[0].symbol)
        assertTrue(result.isFromCache)
    }

    @Test(expected = Exception::class)
    fun `getHoldings API failure with empty cache throws exception`() = runTest {
        coEvery { api.getHoldings() } throws Exception("Network error")
        coEvery { dao.getAllHoldingsList() } returns emptyList()

        repository.getHoldings()
    }

    @Test
    fun `getHoldings with empty API response does not cache`() = runTest {
        val response = HoldingsResponse(data = Data(userHolding = emptyList()))
        coEvery { api.getHoldings() } returns response

        val result = repository.getHoldings()

        assertTrue(result.data.isEmpty())
        coVerify(exactly = 0) { dao.clearAll() }
        coVerify(exactly = 0) { dao.insertAll(any()) }
    }

    @Test
    fun `getHoldings with null data returns empty list`() = runTest {
        val response = HoldingsResponse(data = null)
        coEvery { api.getHoldings() } returns response

        val result = repository.getHoldings()

        assertTrue(result.data.isEmpty())
        assertFalse(result.isFromCache)
    }
}
