package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.GuestAvatar
import com.example.model.GuestProfile
import com.example.model.LiveTimerState
import com.example.model.TimeCategory

@Entity(tableName = "guest_profiles")
data class GuestProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val avatarKey: String = GuestAvatar.PERSON.name,
    val cycleStartMs: Long,
    val pcRunning: Boolean = false,
    val pcElapsedSec: Long = 0L,
    val pcLastTickMs: Long = -1L,
    val studyRunning: Boolean = false,
    val studyElapsedSec: Long = 0L,
    val studyLastTickMs: Long = -1L,
    val homeRunning: Boolean = false,
    val homeElapsedSec: Long = 0L,
    val homeLastTickMs: Long = -1L,
    val createdAtMs: Long,
) {
    fun toDomain(): GuestProfile = GuestProfile(
        id = id,
        name = name,
        avatar = GuestAvatar.fromKey(avatarKey),
        cycleStartMs = cycleStartMs,
        timers = mapOf(
            TimeCategory.PC to LiveTimerState(
                running = pcRunning,
                elapsedSec = pcElapsedSec,
                lastTickMs = if (pcLastTickMs > 0L) pcLastTickMs else null,
            ),
            TimeCategory.STUDY to LiveTimerState(
                running = studyRunning,
                elapsedSec = studyElapsedSec,
                lastTickMs = if (studyLastTickMs > 0L) studyLastTickMs else null,
            ),
            TimeCategory.HOME to LiveTimerState(
                running = homeRunning,
                elapsedSec = homeElapsedSec,
                lastTickMs = if (homeLastTickMs > 0L) homeLastTickMs else null,
            ),
        ),
        createdAtMs = createdAtMs,
    )

    fun withTimer(category: TimeCategory, state: LiveTimerState): GuestProfileEntity {
        val tick = state.lastTickMs ?: -1L
        return when (category) {
            TimeCategory.PC -> copy(
                pcRunning = state.running,
                pcElapsedSec = state.elapsedSec,
                pcLastTickMs = tick,
            )
            TimeCategory.STUDY -> copy(
                studyRunning = state.running,
                studyElapsedSec = state.elapsedSec,
                studyLastTickMs = tick,
            )
            TimeCategory.HOME -> copy(
                homeRunning = state.running,
                homeElapsedSec = state.elapsedSec,
                homeLastTickMs = tick,
            )
        }
    }

    fun withResetTimers(newCycleStartMs: Long): GuestProfileEntity = copy(
        cycleStartMs = newCycleStartMs,
        pcRunning = false,
        pcElapsedSec = 0L,
        pcLastTickMs = -1L,
        studyRunning = false,
        studyElapsedSec = 0L,
        studyLastTickMs = -1L,
        homeRunning = false,
        homeElapsedSec = 0L,
        homeLastTickMs = -1L,
    )
}
