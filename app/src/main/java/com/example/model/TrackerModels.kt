package com.example.model

enum class GuestAvatar {
    PERSON,
    GAMER,
    SCHOLAR,
    ROCKET,
    STAR,
    COFFEE;

    companion object {
        fun fromKey(key: String): GuestAvatar =
            entries.firstOrNull { it.name.equals(key, ignoreCase = true) } ?: PERSON
    }
}

data class GuestProfile(
    val id: Long = 1L,
    val name: String,
    val avatar: GuestAvatar = GuestAvatar.PERSON,
    val cycleStartMs: Long = TimeFormatting.startOfTodayMs(),
    val timers: Map<TimeCategory, LiveTimerState> = mapOf(
        TimeCategory.PC to LiveTimerState(),
        TimeCategory.STUDY to LiveTimerState(),
        TimeCategory.HOME to LiveTimerState(),
    ),
    val createdAtMs: Long = 0L,
)

data class TimeEntry(
    val id: Long = 0L,
    val profileId: Long = 1L,
    val category: TimeCategory,
    val durationSec: Long,
    val note: String,
    val createdAtMs: Long,
)

data class LiveTimerState(
    val running: Boolean = false,
    val elapsedSec: Long = 0L,
    val lastTickMs: Long? = null,
)

data class TrackerPrefsState(
    val isDarkTheme: Boolean = true,
    val activeProfileId: Long = 1L,
)
