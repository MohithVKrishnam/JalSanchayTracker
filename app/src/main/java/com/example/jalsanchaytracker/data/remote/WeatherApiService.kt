package com.example.jalsanchaytracker.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherApiService {
    @GET("current")
    suspend fun getCurrentWeather(
        @Query("access_key") apiKey: String,
        @Query("query") location: String,
        @Query("units") units: String = "m" // 'm' for Metric
    ): WeatherstackResponse
}

