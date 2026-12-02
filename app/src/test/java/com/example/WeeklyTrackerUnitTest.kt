package com.example

import com.example.model.GuestAvatar
import com.example.model.TimeCategory
import com.example.model.TimeFormatting
import com.example.model.TrackerConstants
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar

class WeeklyTrackerUnitTest {

    @Test
    fun formatHMS_handlesZeroPositiveAndNegative() {
        assertEquals("00:00:00", TimeFormatting.formatHMS(0L))
        assertEquals("12:00:00", TimeFormatting.formatHMS(TrackerConstants.PC_LIMIT_SEC))
        assertEquals("-01:30:05", TimeFormatting.formatHMS(-(1 * 3600L + 30 * 60L + 5L)))
    }

    @Test
    fun formatHMText_formatsArabicHoursAndMinutes() {
        assertEquals("0س 0د", TimeFormatting.formatHMText(0L))
        assertEquals("1س 45د", TimeFormatting.formatHMText(3600L + 45 * 60L))
        assertEquals("0س 0د", TimeFormatting.formatHMText(-120L))
    }

    @Test
    fun startOfTodayMs_zeroesTimeFields() {
        val cal = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 1, 16, 45, 30)
            set(Calendar.MILLISECOND, 500)
        }
        val start = TimeFormatting.startOfTodayMs(cal.timeInMillis)
        val resultCal = Calendar.getInstance().apply { timeInMillis = start }
        assertEquals(0, resultCal.get(Calendar.HOUR_OF_DAY))
        assertEquals(0, resultCal.get(Calendar.MINUTE))
        assertEquals(0, resultCal.get(Calendar.SECOND))
        assertEquals(0, resultCal.get(Calendar.MILLISECOND))
    }

    @Test
    fun timeCategory_fromKeyResolvesSafely() {
        assertEquals(TimeCategory.STUDY, TimeCategory.fromKey("study"))
        assertEquals(TimeCategory.HOME, TimeCategory.fromKey("HOME"))
        assertEquals(TimeCategory.PC, TimeCategory.fromKey("unknown"))
    }

    @Test
    fun guestAvatar_fromKeyResolvesSafely() {
        assertEquals(GuestAvatar.GAMER, GuestAvatar.fromKey("gamer"))
        assertEquals(GuestAvatar.SCHOLAR, GuestAvatar.fromKey("SCHOLAR"))
        assertEquals(GuestAvatar.PERSON, GuestAvatar.fromKey("invalid"))
    }
}
