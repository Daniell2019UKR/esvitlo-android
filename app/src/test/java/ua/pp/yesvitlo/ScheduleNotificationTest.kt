package ua.pp.yesvitlo

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ScheduleNotificationTest {
    @Test fun firstMorningScheduleAfterKnownAbsence() {
        val date = "2026-12-26"
        val signature = "$date:08:00"
        assertEquals("publication", scheduleChangeType(null, signature, date, true))
        assertEquals("publication", scheduleChangeType("2026-12-24:09:00", signature, date, true))
        assertNull(scheduleChangeType(null, signature, date, false))
        assertNull(scheduleChangeType(signature, signature, date, true))
        assertEquals("schedule", scheduleChangeType("$date:09:00", signature, date, true))
    }
}
