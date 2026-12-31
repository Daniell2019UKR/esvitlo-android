package ua.pp.yesvitlo

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ScheduleAvailabilityTest {
    private val today = LocalDate.parse("2026-12-31")
    private val empty = Schedule(emptyList(), null, true, emptySet(), null, true)

    @Test fun showsConfirmedAbsenceForTheReportedDay() {
        val download = Download(empty.copy(unpublishedDate = today), false)
        assertEquals("ДТЕК ще не опублікував графік на сьогодні.", download.availabilityMessage(today))
        assertNull(download.availabilityMessage(today.plusDays(1)))
        assertNull(download.copy(offline = true).availabilityMessage(today))
        assertNull(download.copy(retryAfterMillis = 60_000).availabilityMessage(today))
    }

    @Test fun showsAnUpstreamFailureSeparately() {
        val error = "Джерело тимчасово недоступне."
        assertEquals(error, Download(empty.copy(sourceError = error), false).availabilityMessage(today))
        assertNull(Download(empty, false).availabilityMessage(today))
    }
}
