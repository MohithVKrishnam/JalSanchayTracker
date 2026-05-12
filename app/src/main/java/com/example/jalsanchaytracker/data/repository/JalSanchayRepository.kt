package com.example.jalsanchaytracker.data.repository

import com.example.jalsanchaytracker.data.local.RainfallDao
import com.example.jalsanchaytracker.data.local.UserProfileDao
import com.example.jalsanchaytracker.data.model.RainfallEntry
import com.example.jalsanchaytracker.data.model.UserProfile
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class JalSanchayRepository @Inject constructor(
    private val userProfileDao: UserProfileDao,
    private val rainfallDao: RainfallDao
) {
    // User Profile
    fun getUserProfile(): Flow<UserProfile?> = userProfileDao.getUserProfile()
    
    suspend fun saveUserProfile(profile: UserProfile) {
        userProfileDao.insertOrUpdate(profile)
    }

    // Rainfall Entries
    fun getAllRainfallEntries(): Flow<List<RainfallEntry>> = rainfallDao.getAllEntries()
    
    suspend fun insertRainfallEntry(entry: RainfallEntry) {
        rainfallDao.insertEntry(entry)
    }
    
    suspend fun updateRainfallEntry(entry: RainfallEntry) {
        rainfallDao.updateEntry(entry)
    }
    
    suspend fun deleteRainfallEntry(entry: RainfallEntry) {
        rainfallDao.deleteEntry(entry)
    }

    fun getTotalHarvested(): Flow<Double?> = rainfallDao.getTotalHarvested()

    fun getHarvestedToday(startOfDay: Long): Flow<Double?> = rainfallDao.getHarvestedToday(startOfDay)

    fun getEntriesForMonth(startOfMonth: Long): Flow<List<RainfallEntry>> {
        return rainfallDao.getEntriesForMonth(startOfMonth)
    }

    suspend fun clearAllData() {
        userProfileDao.clearProfile()
        rainfallDao.clearAllEntries()
    }
}

