package com.example.kritidemoapplication.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.kritidemoapplication.util.ConnectivityObserver
import com.example.kritidemoapplication.data.HoldingsRepository
import com.example.kritidemoapplication.domain.CalculatePortfolioMetricsUseCase
import com.example.kritidemoapplication.domain.PortfolioMetrics
import com.example.kritidemoapplication.model.Holding
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException

data class HoldingsUiState(
    val holdings: List<Holding> = emptyList(),
    val metrics: PortfolioMetrics = PortfolioMetrics(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val isOffline: Boolean = false
)

class HoldingsViewModel(
    private val repository: HoldingsRepository,
    private val calculateMetricsUseCase: CalculatePortfolioMetricsUseCase,
    private val connectivityObserver: ConnectivityObserver
) : ViewModel() {

    private val _uiState = MutableStateFlow(HoldingsUiState())
    val uiState: StateFlow<HoldingsUiState> = _uiState.asStateFlow()

    init {
        observeConnectivity()
        fetchHoldings()
    }

    private fun observeConnectivity() {
        viewModelScope.launch {
            connectivityObserver.observe().collect { status ->
                val isOffline = status != ConnectivityObserver.Status.Available
                _uiState.value = _uiState.value.copy(
                    isOffline = isOffline
                )
                // Optional: Auto-refresh when back online
                if (!isOffline && _uiState.value.holdings.isEmpty()) {
                    fetchHoldings()
                }
            }
        }
    }

    fun fetchHoldings() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                val result = repository.getHoldings()
                val holdings = result.data
                val metrics = calculateMetricsUseCase(holdings)

                val isOfflineData = result.isFromCache 
                
                _uiState.value = _uiState.value.copy(
                    holdings = holdings,
                    metrics = metrics,
                    isLoading = false,
                    isOffline = isOfflineData || _uiState.value.isOffline 
                )
            } catch (_: IOException) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Network Error: Please check your connection."
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Error: ${e.localizedMessage}"
                )
            }
        }
    }
}

class HoldingsViewModelFactory(
    private val repository: HoldingsRepository,
    private val calculateMetricsUseCase: CalculatePortfolioMetricsUseCase,
    private val connectivityObserver: ConnectivityObserver
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HoldingsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return HoldingsViewModel(repository, calculateMetricsUseCase, connectivityObserver) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
