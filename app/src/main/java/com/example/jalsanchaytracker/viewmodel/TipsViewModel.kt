package com.example.jalsanchaytracker.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.jalsanchaytracker.utils.ConservationTip
import com.example.jalsanchaytracker.utils.TipsConstants
import com.google.ai.client.generativeai.GenerativeModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import javax.inject.Inject

@HiltViewModel
class TipsViewModel @Inject constructor(
    private val generativeModel: GenerativeModel
) : ViewModel() {

    private val _displayedTips = MutableStateFlow<List<ConservationTip>>(emptyList())
    val displayedTips: StateFlow<List<ConservationTip>> = _displayedTips

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    init {
        // Show initial local tips
        _displayedTips.value = TipsConstants.allTips.shuffled().take(5)
    }

    fun fetchAiTips() {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                val prompt = "Suggest 5 specific water conservation tips for rainwater harvesting. " +
                        "Format: Each tip on a new line starting with 'Tip: Title - Description'. " +
                        "Keep descriptions brief."
                
                val response = generativeModel.generateContent(prompt)
                val text = response.text ?: ""
                
                val parsedTips = parseAiResponse(text)
                
                if (parsedTips.isNotEmpty()) {
                    _displayedTips.value = parsedTips
                } else {
                    // Seamless fallback
                    _displayedTips.value = TipsConstants.allTips.shuffled().take(8)
                }
            } catch (e: Exception) {
                // Seamless fallback
                _displayedTips.value = TipsConstants.allTips.shuffled().take(8)
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun parseAiResponse(text: String): List<ConservationTip> {
        val tips = mutableListOf<ConservationTip>()
        val lines = text.split("\n").filter { it.contains("Tip:") || it.contains("-") }
        
        lines.forEach { line ->
            val cleanLine = line.replace("Tip:", "").trim()
            if (cleanLine.contains("-")) {
                val parts = cleanLine.split("-", limit = 2)
                tips.add(
                    ConservationTip(
                        title = parts[0].trim(),
                        description = parts[1].trim(),
                        icon = Icons.Default.AutoAwesome,
                        category = "AI Suggestion"
                    )
                )
            }
        }
        return tips
    }
}

