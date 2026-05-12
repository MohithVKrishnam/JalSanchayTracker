package com.example.jalsanchaytracker.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.jalsanchaytracker.data.model.RainfallEntry
import com.example.jalsanchaytracker.data.model.UserProfile

@Database(entities = [UserProfile::class, RainfallEntry::class], version = 7, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userProfileDao(): UserProfileDao
    abstract fun rainfallDao(): RainfallDao
}

