package com.example.data

import com.example.model.GuestAvatar
import com.example.model.GuestProfile
import com.example.model.LiveTimerState
import com.example.model.TimeCategory
import com.example.model.TimeEntry
import com.example.model.TimeFormatting
import com.example.model.TrackerConstants
import com.example.model.TrackerPrefsState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map

class WeeklyTrackerRepository(
    private val entryDao: TimeEntryDao,
    private val profileDao: GuestProfileDao,
    private val preferences: TrackerPreferences,
) {
    val prefsFlow: Flow<TrackerPrefsState> = preferences.prefsFlow

    val profilesFlow: Flow<List<GuestProfile>> = profileDao.observeAllProfiles().map { list ->
        list.map { it.toDomain() }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val activeEntriesFlow: Flow<List<TimeEntry>> = combine(
        profilesFlow,
        prefsFlow.map { it.activeProfileId }.distinctUntilChanged(),
    ) { profiles, activeId ->
        profiles.firstOrNull { it.id == activeId }?.id
            ?: profiles.firstOrNull()?.id
            ?: activeId
    }.distinctUntilChanged().flatMapLatest { resolvedId ->
        entryDao.observeEntriesForProfile(resolvedId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    suspend fun ensureDefaultProfile(nowMs: Long = System.currentTimeMillis()): Long {
        val existing = profileDao.getAllProfiles()
        if (existing.isEmpty()) {
            val newId = profileDao.insertProfile(
                GuestProfileEntity(
                    name = "ضيف 1",
                    avatarKey = GuestAvatar.PERSON.name,
                    cycleStartMs = TimeFormatting.startOfTodayMs(nowMs),
                    createdAtMs = nowMs,
                )
            )
            preferences.setActiveProfileId(newId)
            return newId
        }
        val activeId = preferences.getSnapshot().activeProfileId
        val matched = existing.firstOrNull { it.id == activeId } ?: existing.first()
        if (matched.id != activeId) {
            preferences.setActiveProfileId(matched.id)
        }
        return matched.id
    }

    /**
     * Checks 7-day cycle rollover and catches up running live timers for all guest profiles.
     * Returns true if the active profile auto-reset.
     */
    suspend fun syncCycleAndTimers(nowMs: Long = System.currentTimeMillis()): Boolean {
        val activeId = ensureDefaultProfile(nowMs)
        val profiles = profileDao.getAllProfiles()
        var activeDidReset = false

        profiles.forEach { entity ->
            val elapsedSinceCycle = nowMs - entity.cycleStartMs
            if (elapsedSinceCycle >= TrackerConstants.SEVEN_DAYS_MS) {
                val elapsedCycles = elapsedSinceCycle / TrackerConstants.SEVEN_DAYS_MS
                val nextCycleStart = entity.cycleStartMs + elapsedCycles * TrackerConstants.SEVEN_DAYS_MS
                entryDao.deleteAllForProfile(entity.id)
                profileDao.updateProfile(entity.withResetTimers(nextCycleStart))
                if (entity.id == activeId) {
                    activeDidReset = true
                }
            } else {
                var updated = entity
                var changed = false
                entity.toDomain().timers.forEach { (cat, timer) ->
                    if (timer.running && timer.lastTickMs != null) {
                        val deltaSec = ((nowMs - timer.lastTickMs) / 1000L).coerceAtLeast(0L)
                        if (deltaSec > 0L) {
                            updated = updated.withTimer(
                                cat,
                                timer.copy(
                                    elapsedSec = timer.elapsedSec + deltaSec,
                                    lastTickMs = nowMs,
                                ),
                            )
                            changed = true
                        }
                    }
                }
                if (changed) {
                    profileDao.updateProfile(updated)
                }
            }
        }
        return activeDidReset
    }

    suspend fun tickRunningTimers(nowMs: Long = System.currentTimeMillis()) {
        val profiles = profileDao.getAllProfiles()
        profiles.forEach { entity ->
            var updated = entity
            var changed = false
            entity.toDomain().timers.forEach { (cat, timer) ->
                if (timer.running && timer.lastTickMs != null) {
                    val deltaSec = ((nowMs - timer.lastTickMs) / 1000L).coerceAtLeast(0L)
                    if (deltaSec > 0L) {
                        updated = updated.withTimer(
                            cat,
                            timer.copy(
                                elapsedSec = timer.elapsedSec + deltaSec,
                                lastTickMs = nowMs,
                            ),
                        )
                        changed = true
                    }
                }
            }
            if (changed) {
                profileDao.updateProfile(updated)
            }
        }
    }

    suspend fun createGuestProfile(
        name: String,
        avatar: GuestAvatar,
        nowMs: Long = System.currentTimeMillis(),
    ): Long {
        val cleanName = name.trim()
        val id = profileDao.insertProfile(
            GuestProfileEntity(
                name = cleanName,
                avatarKey = avatar.name,
                cycleStartMs = TimeFormatting.startOfTodayMs(nowMs),
                createdAtMs = nowMs,
            )
        )
        preferences.setActiveProfileId(id)
        return id
    }

    suspend fun switchProfile(profileId: Long) {
        if (profileDao.getProfileById(profileId) != null) {
            preferences.setActiveProfileId(profileId)
        }
    }

    suspend fun updateGuestProfile(profileId: Long, newName: String, avatar: GuestAvatar) {
        val entity = profileDao.getProfileById(profileId) ?: return
        profileDao.updateProfile(
            entity.copy(
                name = newName.trim(),
                avatarKey = avatar.name,
            )
        )
    }

    suspend fun deleteGuestProfile(profileId: Long): Boolean {
        val all = profileDao.getAllProfiles()
        if (all.size <= 1) return false
        entryDao.deleteAllForProfile(profileId)
        profileDao.deleteProfileById(profileId)
        val remaining = profileDao.getAllProfiles()
        val activeId = preferences.getSnapshot().activeProfileId
        if (activeId == profileId && remaining.isNotEmpty()) {
            preferences.setActiveProfileId(remaining.first().id)
        }
        return true
    }

    suspend fun addEntry(
        profileId: Long,
        category: TimeCategory,
        durationSec: Long,
        note: String,
        createdAtMs: Long = System.currentTimeMillis(),
    ) {
        if (durationSec <= 0L) return
        entryDao.insertEntry(
            TimeEntryEntity(
                profileId = profileId,
                category = category.name,
                durationSec = durationSec,
                note = note,
                createdAtMs = createdAtMs,
            )
        )
    }

    suspend fun deleteEntry(id: Long) {
        entryDao.deleteById(id)
    }

    suspend fun clearCategory(profileId: Long, category: TimeCategory) {
        entryDao.deleteByCategory(profileId, category.name)
    }

    suspend fun setDarkTheme(isDark: Boolean) {
        preferences.setDarkTheme(isDark)
    }

    suspend fun manualResetWeek(profileId: Long, nowMs: Long = System.currentTimeMillis()) {
        entryDao.deleteAllForProfile(profileId)
        val entity = profileDao.getProfileById(profileId) ?: return
        profileDao.updateProfile(entity.withResetTimers(TimeFormatting.startOfTodayMs(nowMs)))
    }

    suspend fun toggleTimer(
        profileId: Long,
        category: TimeCategory,
        nowMs: Long = System.currentTimeMillis(),
    ): Boolean {
        val entity = profileDao.getProfileById(profileId) ?: return false
        val current = entity.toDomain().timers[category] ?: LiveTimerState()
        return if (!current.running) {
            profileDao.updateProfile(
                entity.withTimer(category, current.copy(running = true, lastTickMs = nowMs))
            )
            true
        } else {
            val delta = current.lastTickMs?.let { ((nowMs - it) / 1000L).coerceAtLeast(0L) } ?: 0L
            profileDao.updateProfile(
                entity.withTimer(
                    category,
                    LiveTimerState(
                        running = false,
                        elapsedSec = current.elapsedSec + delta,
                        lastTickMs = null,
                    ),
                )
            )
            false
        }
    }

    suspend fun consumeLiveTimer(
        profileId: Long,
        category: TimeCategory,
        nowMs: Long = System.currentTimeMillis(),
    ): Long {
        val entity = profileDao.getProfileById(profileId) ?: return 0L
        val current = entity.toDomain().timers[category] ?: LiveTimerState()
        val delta = if (current.running && current.lastTickMs != null) {
            ((nowMs - current.lastTickMs) / 1000L).coerceAtLeast(0L)
        } else {
            0L
        }
        val totalSec = current.elapsedSec + delta
        profileDao.updateProfile(
            entity.withTimer(category, LiveTimerState(running = false, elapsedSec = 0L, lastTickMs = null))
        )
        return totalSec
    }
}
