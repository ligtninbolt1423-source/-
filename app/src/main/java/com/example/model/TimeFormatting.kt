package com.example.model

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs

object TimeFormatting {
    private val arabicLocale = Locale("ar", "EG")

    fun startOfTodayMs(nowMs: Long = System.currentTimeMillis()): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMs
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    fun formatHMS(totalSec: Long): String {
        val sign = if (totalSec < 0L) "-" else ""
        val absSec = abs(totalSec)
        val hours = absSec / 3600L
        val minutes = (absSec % 3600L) / 60L
        val seconds = absSec % 60L
        return String.format(Locale.US, "%s%02d:%02d:%02d", sign, hours, minutes, seconds)
    }

    fun formatHMText(totalSec: Long): String {
        val safeSec = totalSec.coerceAtLeast(0L)
        val hours = safeSec / 3600L
        val minutes = (safeSec % 3600L) / 60L
        return "${hours}س ${minutes}د"
    }

    fun formatArabicFullDate(epochMs: Long): String {
        val formatter = SimpleDateFormat("EEEE، d MMMM yyyy", arabicLocale)
        return formatter.format(Date(epochMs))
    }

    fun formatArabicShortDate(epochMs: Long): String {
        val formatter = SimpleDateFormat("EEE d MMM", arabicLocale)
        return formatter.format(Date(epochMs))
    }

    fun formatArabicEntryTime(epochMs: Long): String {
        val datePart = SimpleDateFormat("EEE d/M", arabicLocale).format(Date(epochMs))
        val timePart = SimpleDateFormat("hh:mm a", arabicLocale).format(Date(epochMs))
        return "$datePart • $timePart"
    }

    fun formatArabicExportDate(epochMs: Long): String {
        val formatter = SimpleDateFormat("yyyy/MM/dd", Locale.US)
        return formatter.format(Date(epochMs))
    }
}
