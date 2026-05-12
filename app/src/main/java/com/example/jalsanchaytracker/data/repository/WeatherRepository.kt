package com.example.jalsanchaytracker.data.repository

import com.example.jalsanchaytracker.data.remote.WeatherApiService
import com.example.jalsanchaytracker.data.remote.WeatherstackResponse
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WeatherRepository @Inject constructor(
    private val weatherApiService: WeatherApiService
) {
    private val apiKey = "XXXXXXXXXXXXXXXXXX"

    suspend fun fetchWeather(location: String): Result<WeatherstackResponse> {
        return try {
            val response = weatherApiService.getCurrentWeather(apiKey, location)
            if (response.success == false) {
                val errorMsg = response.error?.info ?: "Unknown Weatherstack error"
                android.util.Log.e("WeatherRepository", "API Error: $errorMsg")
                Result.failure(Exception(errorMsg))
            } else {
                Result.success(response)
            }
        } catch (e: Exception) {
            android.util.Log.e("WeatherRepository", "Network error for $location: ${e.message}", e)
            Result.failure(e)
        }
    }
}

