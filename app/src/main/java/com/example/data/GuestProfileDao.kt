package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface GuestProfileDao {
    @Query("SELECT * FROM guest_profiles ORDER BY createdAtMs ASC, id ASC")
    fun observeAllProfiles(): Flow<List<GuestProfileEntity>>

    @Query("SELECT * FROM guest_profiles ORDER BY createdAtMs ASC, id ASC")
    suspend fun getAllProfiles(): List<GuestProfileEntity>

    @Query("SELECT * FROM guest_profiles WHERE id = :id LIMIT 1")
    suspend fun getProfileById(id: Long): GuestProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: GuestProfileEntity): Long

    @Update
    suspend fun updateProfile(profile: GuestProfileEntity)

    @Query("DELETE FROM guest_profiles WHERE id = :id")
    suspend fun deleteProfileById(id: Long)
}
