package com.tulibun.app.reminder

import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Test

class ReminderTimeTest {
    private val zone = ZoneId.of("Asia/Ho_Chi_Minh")

    @Test fun `schedules today before reminder and tomorrow at or after it`() {
        val now = ZonedDateTime.of(2026, 12, 17, 19, 59, 0, 0, zone)
        val time = LocalTime.of(20, 0)
        assertEquals(now.withHour(20).withMinute(0), nextReminder(now, time))
        assertEquals(now.plusDays(1).withHour(20).withMinute(0), nextReminder(now.withHour(20).withMinute(0), time))
        assertEquals(now.plusDays(1).withHour(20).withMinute(0), nextReminder(now.withHour(21), time))
    }
}
