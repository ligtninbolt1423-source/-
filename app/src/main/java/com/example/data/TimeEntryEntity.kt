package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.TimeCategory
import com.example.model.TimeEntry

@Entity(tableName = "time_entries")
data class TimeEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val profileId: Long = 1L,
    val category: String,
    val durationSec: Long,
    val note: String,
    val createdAtMs: Long,
) {
    fun toDomain(): TimeEntry = TimeEntry(
        id = id,
        profileId = profileId,
        category = TimeCategory.fromKey(category),
        durationSec = durationSec,
        note = note,
        createdAtMs = createdAtMs,
    )
}
