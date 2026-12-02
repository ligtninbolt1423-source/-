package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TimeEntryDao {
    @Query("SELECT * FROM time_entries WHERE profileId = :profileId ORDER BY createdAtMs DESC, id DESC")
    fun observeEntriesForProfile(profileId: Long): Flow<List<TimeEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntry(entry: TimeEntryEntity): Long

    @Query("DELETE FROM time_entries WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM time_entries WHERE profileId = :profileId AND category = :category")
    suspend fun deleteByCategory(profileId: Long, category: String)

    @Query("DELETE FROM time_entries WHERE profileId = :profileId")
    suspend fun deleteAllForProfile(profileId: Long)
}
