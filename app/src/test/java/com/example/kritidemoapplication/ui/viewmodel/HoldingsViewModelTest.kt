package com.example.kritidemoapplication.ui.viewmodel

import com.example.kritidemoapplication.data.HoldingsRepository
import com.example.kritidemoapplication.data.RepositoryResult
import com.example.kritidemoapplication.domain.CalculatePortfolioMetricsUseCase
import com.example.kritidemoapplication.domain.PortfolioMetrics
import com.example.kritidemoapplication.model.Holding
import com.example.kritidemoapplication.util.ConnectivityObserver
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class HoldingsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: HoldingsRepository
    private lateinit var calculateMetricsUseCase: CalculatePortfolioMetricsUseCase
    private lateinit var connectivityObserver: ConnectivityObserver

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        repository = mockk()
        calculateMetricsUseCase = CalculatePortfolioMetricsUseCase()
        connectivityObserver = mockk()
        every { connectivityObserver.observe() } returns flowOf(ConnectivityObserver.Status.Available)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `fetchHoldings success updates UI state with holdings`() = runTest {
        val holdings = listOf(
            Holding(id = 1, symbol = "TCS", quantity = 10, ltp = 100.0, avgPrice = 90.0, close = 105.0)
        )
        coEvery { repository.getHoldings() } returns RepositoryResult(holdings, false)

        val viewModel = HoldingsViewModel(repository, calculateMetricsUseCase, connectivityObserver)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(1, state.holdings.size)
        assertEquals("TCS", state.holdings[0].symbol)
        assertFalse(state.isLoading)
        assertNull(state.error)
    }

    @Test
    fun `fetchHoldings with cached data shows offline indicator`() = runTest {
        val holdings = listOf(
            Holding(id = 1, symbol = "INFY", quantity = 5, ltp = 200.0, avgPrice = 180.0, close = 210.0)
        )
        coEvery { repository.getHoldings() } returns RepositoryResult(holdings, true)

        val viewModel = HoldingsViewModel(repository, calculateMetricsUseCase, connectivityObserver)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.isOffline)
        assertEquals(1, state.holdings.size)
    }

    @Test
    fun `fetchHoldings network error shows error message`() = runTest {
        coEvery { repository.getHoldings() } throws IOException("No network")

        val viewModel = HoldingsViewModel(repository, calculateMetricsUseCase, connectivityObserver)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals("Network Error: Please check your connection.", state.error)
    }

    @Test
    fun `fetchHoldings generic error shows error message`() = runTest {
        coEvery { repository.getHoldings() } throws RuntimeException("Something went wrong")

        val viewModel = HoldingsViewModel(repository, calculateMetricsUseCase, connectivityObserver)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertTrue(state.error?.contains("Error:") == true)
    }

    @Test
    fun `metrics are calculated correctly`() = runTest {
        val holdings = listOf(
            Holding(id = 1, symbol = "TCS", quantity = 10, ltp = 120.0, avgPrice = 100.0, close = 125.0),
            Holding(id = 2, symbol = "INFY", quantity = 5, ltp = 200.0, avgPrice = 250.0, close = 210.0)
        )
        coEvery { repository.getHoldings() } returns RepositoryResult(holdings, false)

        val viewModel = HoldingsViewModel(repository, calculateMetricsUseCase, connectivityObserver)
        advanceUntilIdle()

        val metrics = viewModel.uiState.value.metrics
        assertEquals(2200.0, metrics.currentValue, 0.01)
        assertEquals(2250.0, metrics.totalInvestment, 0.01)
        assertEquals(-50.0, metrics.totalPNL, 0.01)
        assertEquals(100.0, metrics.todayPNL, 0.01)
    }
}
