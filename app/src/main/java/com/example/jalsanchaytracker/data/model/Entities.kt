package com.example.jalsanchaytracker.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 1, // Only one profile allowed
    val userName: String,
    val roofArea: Double,
    val tankCapacity: Double,
    val runoffCoefficient: Double = 0.85,
    val familyMembers: Int = 1,
    val monthlyGoal: Double = 5000.0,
    val currentStreak: Int = 0,
    val lastLogDate: Long = 0,
    val avgTemperature: Double = 25.0,
    val location: String = "Bangalore"
)

@Entity(tableName = "rainfall_entries")
data class RainfallEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val rainfallMm: Double,
    val date: Long, // Timestamp
    val notes: String = "",
    val harvestedLiters: Double
)

data class RainfallStats(
    val highestRainfall: Double = 0.0,
    val lowestRainfall: Double = 0.0,
    val averageRainfall: Double = 0.0,
    val totalRainyDays: Int = 0
)

data class Insight(
    val title: String,
    val description: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

data class EvaporationResult(
    val evaporatedLiters: Double,
    val netSavedLiters: Double,
    val temperature: Double
)

data class Achievement(
    val id: String,
    val title: String,
    val requirement: Double,
    val isUnlocked: Boolean = false,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

data class ChatMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val text: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

