package com.example.jalsanchaytracker.data.repository

import com.example.jalsanchaytracker.data.model.ChatMessage
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChatRepository @Inject constructor(
    private val weatherRepository: WeatherRepository,
    private val generativeModel: GenerativeModel
) {
    suspend fun fetchWeatherForChat(location: String): String {
        val result = weatherRepository.fetchWeather(location)
        return result.fold(
            onSuccess = { response ->
                val temp = response.current.temperature
                val humidity = response.current.humidity
                val windSpeed = response.current.windSpeed
                val description = response.current.weatherDescriptions.firstOrNull() ?: "clear"
                
                val crops = suggestCrops(temp, humidity, description)

                """
                Weather in ${response.location.name}:
                • Temperature: ${temp}°C
                • Humidity: $humidity%
                • Wind: $windSpeed km/h
                • Condition: $description
                
                Suggested Crops:
                $crops
                """.trimIndent()
            },
            onFailure = { error -> 
                "I couldn't fetch the weather for $location right now. Error: ${error.message}"
            }
        )
    }

    private fun suggestCrops(temp: Double, humidity: Int, description: String): String {
        return when {
            temp > 30 -> "• Millets, Sorghum, Cowpea (Heat tolerant)"
            temp < 20 -> "• Mustard, Wheat, Barley (Cool climate)"
            description.contains("rain", ignoreCase = true) -> "• Rice, Sugarcane, Jute (High moisture)"
            humidity > 70 -> "• Maize, Soybeans (High humidity)"
            else -> "• Pulses, Oilseeds, Vegetables"
        }
    }

    fun getGeminiResponse(
        userMessage: String, 
        history: List<ChatMessage>,
        systemPrompt: String? = null
    ): Flow<Result<String>> = flow {
        try {
            android.util.Log.d("ChatRepository", "Fetching Gemini response for: $userMessage")
            
            val instructions = """
                You are the 'Water Assistant' for the Jal-Sanchay Tracker app. 
                Your goal is to help users with water conservation, rainwater harvesting, irrigation, farming, and sustainability.
                
                Rules:
                1. Always be helpful, polite, and encouraging.
                2. If a user asks a general question, answer it naturally using your knowledge.
                3. Keep responses concise and action-oriented.
                4. Use bullet points for steps or tips.
                5. Avoid technical jargon; use simple English.
            """.trimIndent()
            
            // Fix: Gemini SDK history MUST start with 'user' role.
            // We drop any leading 'model' messages (like the initial greeting)
            val filteredHistory = history.dropWhile { !it.isUser }.takeLast(6)
            
            val chatHistory = filteredHistory.map { 
                content(role = if (it.isUser) "user" else "model") { text(it.text) }
            }

            val chat = generativeModel.startChat(chatHistory)
            
            // If it's the very first message from the user, prepend instructions
            val fullPrompt = if (filteredHistory.isEmpty()) {
                "$instructions\n\nUser Question: $userMessage"
            } else {
                userMessage
            }

            val response = chat.sendMessage(fullPrompt)
            val botResponse = response.text
            
            if (!botResponse.isNullOrBlank()) {
                emit(Result.success(botResponse))
            } else {
                emit(Result.failure(Exception("AI returned an empty response.")))
            }
        } catch (e: Exception) {
            android.util.Log.e("ChatRepository", "Gemini SDK failure: ${e.message}", e)
            emit(Result.failure(e))
        }
    }
}

