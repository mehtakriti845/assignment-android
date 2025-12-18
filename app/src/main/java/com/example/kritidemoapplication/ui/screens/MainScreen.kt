package com.example.kritidemoapplication.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.kritidemoapplication.ui.viewmodel.HoldingsUiState

@Composable
fun MainScreen(
    uiState: HoldingsUiState,
    onRefresh: () -> Unit
) {
    var selectedBottomTab by remember { mutableIntStateOf(2) }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = Color(0xFFEEEEEE)
            ) {
                val items = listOf(
                    BottomNavItem("Watchlist", Icons.AutoMirrored.Filled.List),
                    BottomNavItem("Orders", Icons.Default.ShoppingCart),
                    BottomNavItem("Portfolio", Icons.Default.Home),
                    BottomNavItem("Funds", Icons.Default.Star),
                    BottomNavItem("Invest", Icons.Default.Person)
                )

                items.forEachIndexed { index, item ->
                    NavigationBarItem(
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label) },
                        selected = selectedBottomTab == index,
                        onClick = { selectedBottomTab = index },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.secondaryContainer
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (selectedBottomTab) {
                2 -> PortfolioScreen(uiState, onRefresh)
                else -> PlaceholderScreen("Coming Soon: ${listOf("Watchlist", "Orders", "Portfolio", "Funds", "Invest")[selectedBottomTab]}")
            }
        }
    }
}



@Composable
fun PlaceholderScreen(text: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text = text)
    }
}

data class BottomNavItem(val label: String, val icon: ImageVector)
