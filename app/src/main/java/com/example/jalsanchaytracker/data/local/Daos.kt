package com.example.jalsanchaytracker.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.jalsanchaytracker.data.model.RainfallEntry
import com.example.jalsanchaytracker.data.model.UserProfile
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun getUserProfile(): Flow<UserProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(profile: UserProfile)

    @Query("DELETE FROM user_profile")
    suspend fun clearProfile()
}

@Dao
interface RainfallDao {
    @Query("SELECT * FROM rainfall_entries ORDER BY date DESC")
    fun getAllEntries(): Flow<List<RainfallEntry>>

    @Insert
    suspend fun insertEntry(entry: RainfallEntry)

    @Update
    suspend fun updateEntry(entry: RainfallEntry)

    @Delete
    suspend fun deleteEntry(entry: RainfallEntry)

    @Query("SELECT SUM(harvestedLiters) FROM rainfall_entries")
    fun getTotalHarvested(): Flow<Double?>

    @Query("SELECT SUM(harvestedLiters) FROM rainfall_entries WHERE date >= :startOfDay")
    fun getHarvestedToday(startOfDay: Long): Flow<Double?>

    @Query("SELECT * FROM rainfall_entries WHERE date >= :startOfMonth")
    fun getEntriesForMonth(startOfMonth: Long): Flow<List<RainfallEntry>>

    @Query("DELETE FROM rainfall_entries")
    suspend fun clearAllEntries()
}

