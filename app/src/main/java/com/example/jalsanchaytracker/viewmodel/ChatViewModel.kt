package com.example.jalsanchaytracker.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.jalsanchaytracker.data.model.ChatMessage
import com.example.jalsanchaytracker.data.repository.ChatRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val chatRepository: ChatRepository,
) : ViewModel() {

    private val _messages = MutableStateFlow(
        listOf(
            ChatMessage(
                text = "Hello! I am your Weather Assistant. Please enter a city name to get the current weather and crop suggestions.",
                isUser = false
            )
        )
    )
    val messages: StateFlow<List<ChatMessage>> = _messages

    private val _isTyping = MutableStateFlow(value = false)
    val isTyping: StateFlow<Boolean> = _isTyping

    private val allSuggestions = listOf<String>()

    private val _suggestions = MutableStateFlow(allSuggestions)
    val suggestions: StateFlow<List<String>> = _suggestions

    fun refreshSuggestions() {}

    fun sendMessage(text: String) {
        if (text.isBlank()) return
        
        val userMessage = ChatMessage(text = text, isUser = true)
        val currentHistory = _messages.value
        _messages.value = currentHistory + userMessage
        
        // Exclusively handle weather/location queries
        handleWeatherQuery(text)
    }

    private fun handleWeatherQuery(text: String) {
        viewModelScope.launch {
            _isTyping.value = true
            
            val defaultLocation = "Bangalore"
            
            val wordsToRemove = listOf(
                "weather", "temperature", "temp", "forecast", "rain", "humidity",
                "in", "at", "for", "what's", "is", "the", "show", "me", "how", "it"
            )
            
            var location = text.lowercase()
            wordsToRemove.forEach { word ->
                val pattern = "\\b$word(?:'s)?\\b".toRegex()
                location = location.replace(pattern, "")
            }
            
            location = location.trim()
                .replace("\\s+".toRegex(), " ")
                .ifBlank { defaultLocation }

            try {
                val weatherResponse = chatRepository.fetchWeatherForChat(location)
                _messages.value = _messages.value + ChatMessage(text = weatherResponse, isUser = false)
            } catch (e: Exception) {
                _messages.value = _messages.value + ChatMessage(text = "I couldn't fetch the weather right now.", isUser = false)
            }
            _isTyping.value = false
        }
    }

    private fun fetchGeminiResponse(userText: String, history: List<ChatMessage>) {
        viewModelScope.launch {
            _isTyping.value = true
            
            val systemPrompt = "You are a smart water conservation assistant for the Jal-Sanchay Tracker app. " +
                    "Helping users with rainwater harvesting, farming water advice, sustainability, irrigation guidance, and environmental awareness. " +
                    "Use simple practical language and give actionable suggestions. " +
                    "Keep responses very short, clear, and action-oriented. Use bullet points where appropriate."
            
            chatRepository.getGeminiResponse(userText, history, systemPrompt).collect { result ->
                result.onSuccess { botResponse ->
                    _messages.value = _messages.value + ChatMessage(text = botResponse, isUser = false)
                }.onFailure { error ->
                    // Show the specific error if it's not a general fallback
                    val errorMessage = error.message ?: "Unknown error"
                    val fallback = if (errorMessage.contains("401") || errorMessage.contains("403") || errorMessage.contains("429")) {
                        "I am having trouble connecting to the AI service. Error: $errorMessage"
                    } else {
                        getOfflineFallback(userText)
                    }
                    _messages.value = _messages.value + ChatMessage(text = fallback, isUser = false)
                }
                _isTyping.value = false
            }
        }
    }

    private fun getOfflineFallback(userText: String): String {
        return when {
            userText.contains("Save Water", ignoreCase = true) || userText.contains("waste", ignoreCase = true) -> 
                "• Fix leaks immediately. A small drip wastes 50L/day.\n• Use a bucket instead of a hose.\n• Turn off taps while brushing."
            userText.contains("Rainwater", ignoreCase = true) || userText.contains("harvest", ignoreCase = true) -> 
                "• Clean your roof filters before the first rain.\n• Ensure storage tanks are covered.\n• Direct overflow to a recharge well."
            userText.contains("Irrigation", ignoreCase = true) || userText.contains("farm", ignoreCase = true) -> 
                "• Water plants early morning to reduce evaporation.\n• Use drip irrigation for better efficiency.\n• Mulch soil to retain moisture."
            else -> "Every drop counts. Start by tracking your daily rainfall!"
        }
    }
}

