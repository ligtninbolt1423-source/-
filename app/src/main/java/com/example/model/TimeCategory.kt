package com.example.model

enum class TimeCategory {
    PC,
    STUDY,
    HOME;

    companion object {
        fun fromKey(key: String): TimeCategory =
            entries.firstOrNull { it.name.equals(key, ignoreCase = true) } ?: PC
    }
}

object TrackerConstants {
    const val SEVEN_DAYS_MS: Long = 7L * 24L * 60L * 60L * 1000L
    const val ONE_DAY_MS: Long = 24L * 60L * 60L * 1000L
    const val PC_LIMIT_SEC: Long = 12L * 3600L
    const val STUDY_GOAL_SEC: Long = 20L * 3600L
    const val HOME_GOAL_SEC: Long = 7L * 3600L
}
