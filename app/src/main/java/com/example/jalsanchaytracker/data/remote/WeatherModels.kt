package com.example.jalsanchaytracker.data.remote

import com.google.gson.annotations.SerializedName

data class WeatherstackResponse(
    @SerializedName("location") val location: Location,
    @SerializedName("current") val current: Current,
    @SerializedName("success") val success: Boolean? = true,
    @SerializedName("error") val error: WeatherError? = null
)

data class Location(
    @SerializedName("name") val name: String,
    @SerializedName("country") val country: String,
    @SerializedName("region") val region: String
)

data class Current(
    @SerializedName("temperature") val temperature: Double,
    @SerializedName("weather_descriptions") val weatherDescriptions: List<String>,
    @SerializedName("wind_speed") val windSpeed: Double,
    @SerializedName("humidity") val humidity: Int,
    @SerializedName("feelslike") val feelslike: Double
)

data class WeatherError(
    @SerializedName("code") val code: Int,
    @SerializedName("type") val type: String,
    @SerializedName("info") val info: String
)

// Keep the old one if needed or just replace it if you're sure
data class WeatherResponse(
    @SerializedName("main") val main: Main,
    @SerializedName("wind") val wind: Wind,
    @SerializedName("weather") val weather: List<Weather>,
    @SerializedName("name") val name: String
)

data class Main(
    @SerializedName("temp") val temp: Double,
    @SerializedName("humidity") val humidity: Int
)

data class Wind(
    @SerializedName("speed") val speed: Double
)

data class Weather(
    @SerializedName("main") val main: String,
    @SerializedName("description") val description: String
)

