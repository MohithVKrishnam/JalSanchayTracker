package com.example.jalsanchaytracker.viewmodel

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.jalsanchaytracker.data.model.*
import com.example.jalsanchaytracker.data.repository.JalSanchayRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.*
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val repository: JalSanchayRepository
) : ViewModel() {

    private val _userProfile = MutableStateFlow<UserProfile?>(null)
    val userProfile: StateFlow<UserProfile?> = _userProfile

    private val _isProfileLoading = MutableStateFlow(true)
    val isProfileLoading: StateFlow<Boolean> = _isProfileLoading

    val allRainfallEntries: StateFlow<List<RainfallEntry>> = repository.getAllRainfallEntries()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalHarvested: StateFlow<Double?> = repository.getTotalHarvested()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val harvestedToday: StateFlow<Double?> = repository.getHarvestedToday(getStartOfToday())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // Premium Features State
    val stats = allRainfallEntries.map { entries ->
        if (entries.isEmpty()) RainfallStats()
        else RainfallStats(
            highestRainfall = entries.maxOf { it.rainfallMm },
            lowestRainfall = entries.minOf { it.rainfallMm },
            averageRainfall = entries.map { it.rainfallMm }.average(),
            totalRainyDays = entries.size
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), RainfallStats())

    val insights = allRainfallEntries.map { entries ->
        generateInsights(entries)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val achievements = totalHarvested.map { total ->
        val harvested = total ?: 0.0
        listOf(
            Achievement("1", "Rain Beginner", 500.0, harvested >= 500.0, Icons.Default.WaterDrop),
            Achievement("2", "Water Guardian", 5000.0, harvested >= 5000.0, Icons.Default.Shield),
            Achievement("3", "Eco Hero", 10000.0, harvested >= 10000.0, Icons.Default.Eco)
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val usageSuggestions = combine(totalHarvested, userProfile) { total, profile ->
        val tankCapacity = profile?.tankCapacity ?: 5000.0
        val saved = total ?: 0.0
        val currentLiters = saved.coerceAtMost(tankCapacity)
        val familyMembers = profile?.familyMembers ?: 1
        
        generateUsageSuggestions(currentLiters, familyMembers)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dailyQuote = flow {
        val quotes = listOf(
            "Every drop saved is a future secured.",
            "Conserve water, conserve life.",
            "The harvest of the sky is the wealth of the earth.",
            "Be the change you want to see in the environment.",
            "Pure water is the world's first and foremost medicine."
        )
        val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        emit(quotes[dayOfYear % quotes.size])
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "Every drop saved is a future secured.")

    // Evaporation Calculation State
    val evaporationInfo: StateFlow<EvaporationResult?> = combine(totalHarvested, userProfile) { total, profile ->
        val harvested = total ?: 0.0
        val temp = profile?.avgTemperature ?: 25.0
        val evaporated = harvested * temp * 0.001
        val netSaved = (harvested - evaporated).coerceAtLeast(0.0)
        
        EvaporationResult(
            evaporatedLiters = evaporated,
            netSavedLiters = netSaved,
            temperature = temp
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    init {
        viewModelScope.launch {
            repository.getUserProfile().collect { profile ->
                _userProfile.value = profile
                _isProfileLoading.value = false
            }
        }
        viewModelScope.launch {
            delay(5000)
            _isProfileLoading.value = false
        }
    }

    private fun generateInsights(entries: List<RainfallEntry>): List<Insight> {
        if (entries.isEmpty()) return emptyList()
        val list = mutableListOf<Insight>()
        
        val maxEntry = entries.maxByOrNull { it.rainfallMm }
        if (maxEntry != null) {
            list.add(Insight("Highest Rainfall", "${maxEntry.rainfallMm}mm recorded recently.", Icons.Default.TrendingUp))
        }

        val monthlyCount = entries.filter { it.date >= getStartOfMonth() }.size
        list.add(Insight("Activity", "$monthlyCount rainy days logged this month.", Icons.Default.Event))
        
        return list
    }

    private fun generateUsageSuggestions(liters: Double, familyMembers: Int): List<Insight> {
        val list = mutableListOf<Insight>()
        
        // Tier 1: Small amounts (< 100L)
        if (liters in 10.0..100.0) {
            list.add(Insight("Plant Watering", "Perfect for watering your indoor plants today.", Icons.Default.LocalFlorist))
            list.add(Insight("Mopping", "Enough for cleaning floors of 2 rooms.", Icons.Default.CleaningServices))
        }
        
        // Tier 2: Medium amounts (100L - 500L)
        if (liters > 100.0) {
            val gardeningDays = (liters / 20).toInt()
            if (gardeningDays > 0) {
                list.add(Insight("Gardening", "Can support garden for $gardeningDays days.", Icons.Default.Grass))
            }
            list.add(Insight("Vehicle Wash", "Enough to wash a car or two bikes.", Icons.Default.DirectionsCar))
        }
        
        // Tier 3: Large amounts (> 500L)
        if (liters > 500.0) {
            val flushingDays = (liters / (familyMembers * 15)).toInt() // Avg 15L per person for flushing
            if (flushingDays > 0) {
                list.add(Insight("Toilet Flushing", "Supports your family for $flushingDays days.", Icons.Default.Wc))
            }
        }
        
        // Tier 4: Significant Storage (> 1000L)
        if (liters > 1000.0) {
            list.add(Insight("General Purpose", "Significant wealth! Use for laundry or cleaning.", Icons.Default.Water))
        }

        return if (list.isEmpty()) listOf(Insight("Start Logging", "Add rainfall to see how you can use your water.", Icons.Default.Info)) else list
    }

    private fun getStartOfToday(): Long {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }

    private fun getStartOfMonth(): Long {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.DAY_OF_MONTH, 1)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }

    fun saveProfile(name: String, roofArea: Double, tankCapacity: Double, runoff: Double, familyMembers: Int, monthlyGoal: Double = 5000.0) {
        viewModelScope.launch {
            val current = _userProfile.value
            repository.saveUserProfile(
                UserProfile(
                    userName = name,
                    roofArea = roofArea,
                    tankCapacity = tankCapacity,
                    runoffCoefficient = runoff,
                    familyMembers = familyMembers,
                    monthlyGoal = monthlyGoal,
                    currentStreak = current?.currentStreak ?: 0,
                    lastLogDate = current?.lastLogDate ?: 0
                )
            )
        }
    }

    fun updateMonthlyGoal(goal: Double) {
        viewModelScope.launch {
            _userProfile.value?.let {
                repository.saveUserProfile(it.copy(monthlyGoal = goal))
            }
        }
    }

    fun updateAverageTemperature(temp: Double) {
        viewModelScope.launch {
            _userProfile.value?.let {
                repository.saveUserProfile(it.copy(avgTemperature = temp))
            }
        }
    }

    fun addRainfallEntry(rainfallMm: Double, date: Long, notes: String, harvested: Double) {
        viewModelScope.launch {
            repository.insertRainfallEntry(
                RainfallEntry(
                    rainfallMm = rainfallMm,
                    date = date,
                    notes = notes,
                    harvestedLiters = harvested
                )
            )
            updateStreak()
        }
    }

    private suspend fun updateStreak() {
        val profile = _userProfile.value ?: return
        val today = getStartOfToday()
        val yesterday = today - 86400000

        val newStreak = when (profile.lastLogDate) {
            today -> profile.currentStreak // Already logged today
            yesterday -> profile.currentStreak + 1
            else -> 1
        }
        repository.saveUserProfile(profile.copy(currentStreak = newStreak, lastLogDate = today))
    }
    
    fun deleteEntry(entry: RainfallEntry) {
        viewModelScope.launch {
            repository.deleteRainfallEntry(entry)
        }
    }

    fun clearAllData(onComplete: () -> Unit) {
        viewModelScope.launch {
            repository.clearAllData()
            onComplete()
        }
    }
}

