package com.example.kritidemoapplication.domain

import com.example.kritidemoapplication.model.Holding
import org.junit.Assert.assertEquals
import org.junit.Test

class CalculatePortfolioMetricsUseCaseTest {

    private val useCase = CalculatePortfolioMetricsUseCase()

    @Test
    fun `calculate metrics correctly`() {
        val holdings = listOf(
            Holding(symbol = "TCS", quantity = 10, ltp = 120.0, avgPrice = 100.0, close = 125.0),
            Holding(symbol = "INFY", quantity = 5, ltp = 200.0, avgPrice = 250.0, close = 210.0)
        )

        val metrics = useCase(holdings)

        assertEquals(2200.0, metrics.currentValue, 0.0)
        assertEquals(2250.0, metrics.totalInvestment, 0.0)
        assertEquals(-50.0, metrics.totalPNL, 0.0)
        assertEquals(100.0, metrics.todayPNL, 0.0)
    }

    @Test
    fun `handle null values gracefully`() {
        val holdings = listOf(
            Holding(symbol = "NULL", quantity = null, ltp = null, avgPrice = null, close = null)
        )

        val metrics = useCase(holdings)

        assertEquals(0.0, metrics.currentValue, 0.0)
        assertEquals(0.0, metrics.totalInvestment, 0.0)
        assertEquals(0.0, metrics.totalPNL, 0.0)
        assertEquals(0.0, metrics.todayPNL, 0.0)
    }
}
