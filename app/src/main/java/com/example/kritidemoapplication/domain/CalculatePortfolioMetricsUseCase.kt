package com.example.kritidemoapplication.domain

import com.example.kritidemoapplication.model.Holding

data class PortfolioMetrics(
    val currentValue: Double = 0.0,
    val totalInvestment: Double = 0.0,
    val totalPNL: Double = 0.0,
    val todayPNL: Double = 0.0
)


/**
 * UseCase to calculate various portfolio metrics from a list of holdings.
 *
 * **Formulas:**
 * 1. **Current Value** = sum of (Last traded price * quantity)
 * 2. **Total Investment** = sum of (Average Price * quantity)
 * 3. **Total PNL** = Current Value - Total Investment
 * 4. **Today's PNL** = sum of ((Close - LTP) * quantity)
 *
 * **Example Calculation:**
 *
 * Given Holdings:
 * - TCS: Qty: 10, LTP: 120.0, Avg: 100.0, Close: 125.0
 * - INFY: Qty: 5, LTP: 200.0, Avg: 250.0, Close: 210.0
 *
 * **Calculations:**
 * 1. **Current Value** = (120 * 10) + (200 * 5) = 1200 + 1000 = **2200.0**
 * 2. **Total Investment** = (100 * 10) + (250 * 5) = 1000 + 1250 = **2250.0**
 * 3. **Total PNL** = 2200 - 2250 = **-50.0**
 * 4. **Today's PNL**:
 *    - TCS: (125 - 120) * 10 = 5 * 10 = 50.0
 *    - INFY: (210 - 200) * 5 = 10 * 5 = 50.0
 *    - **Total** = 50 + 50 = **100.0**
 */
class CalculatePortfolioMetricsUseCase {
    operator fun invoke(holdings: List<Holding>): PortfolioMetrics {
        var currentValue = 0.0
        var totalInvestment = 0.0
        var todayPNL = 0.0

        for (holding in holdings) {
            val quantity = holding.quantity ?: 0
            val ltp = holding.ltp ?: 0.0
            val avgPrice = holding.avgPrice ?: 0.0
            val close = holding.close ?: 0.0

            currentValue += (ltp * quantity)

            totalInvestment += (avgPrice * quantity)

            todayPNL += ((close - ltp) * quantity)
        }

        val totalPNL = currentValue - totalInvestment

        return PortfolioMetrics(
            currentValue = currentValue,
            totalInvestment = totalInvestment,
            totalPNL = totalPNL,
            todayPNL = todayPNL
        )
    }
}
