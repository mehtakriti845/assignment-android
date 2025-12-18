package com.example.kritidemoapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModelProvider
import com.example.kritidemoapplication.data.HoldingsRepositoryImpl
import com.example.kritidemoapplication.domain.CalculatePortfolioMetricsUseCase
import com.example.kritidemoapplication.network.RetrofitClient
import com.example.kritidemoapplication.ui.screens.MainScreen
import com.example.kritidemoapplication.ui.theme.KritiDemoApplicationTheme
import com.example.kritidemoapplication.ui.viewmodel.HoldingsViewModel
import com.example.kritidemoapplication.ui.viewmodel.HoldingsViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Manual DI
        val api = RetrofitClient.getInstance(applicationContext)
        val database = com.example.kritidemoapplication.data.AppDatabase.getDatabase(applicationContext)
        val repository = HoldingsRepositoryImpl(api, database.holdingsDao())
        val calculateMetricsUseCase = CalculatePortfolioMetricsUseCase()
        val connectivityObserver = com.example.kritidemoapplication.util.NetworkConnectivityObserver(applicationContext)
        val factory = HoldingsViewModelFactory(repository, calculateMetricsUseCase, connectivityObserver)
        val viewModel = ViewModelProvider(this, factory)[HoldingsViewModel::class.java]

        setContent {
            KritiDemoApplicationTheme {
                val uiState by viewModel.uiState.collectAsState()
                MainScreen(
                    uiState = uiState,
                    onRefresh = { viewModel.fetchHoldings() }
                )
            }
        }
    }
}