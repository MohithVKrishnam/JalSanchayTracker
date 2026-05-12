package com.example.jalsanchaytracker.utils

object WaterCalculationUtils {
    /**
     * Formula: Water Harvested (L) = Roof Area (sq.ft) * Rainfall (mm) * 0.0929 * Runoff Coefficient
     */
    fun calculateHarvestedWater(
        roofArea: Double,
        rainfallMm: Double,
        runoffCoefficient: Double = 0.85
    ): Double {
        return roofArea * rainfallMm * 0.0929 * runoffCoefficient
    }
}

