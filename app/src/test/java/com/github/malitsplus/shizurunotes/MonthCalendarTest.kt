package com.github.malitsplus.shizurunotes

import com.github.malitsplus.shizurunotes.data.EventSchedule
import com.github.malitsplus.shizurunotes.data.EventType
import com.github.malitsplus.shizurunotes.ui.calendar.CalendarFilter
import com.github.malitsplus.shizurunotes.ui.calendar.MonthCalendar
import com.github.malitsplus.shizurunotes.ui.calendar.gameDay
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth

class MonthCalendarTest {
    private val december = YearMonth.of(2026, 12)

    private fun schedule(start: String, end: String, type: EventType = EventType.Tower) =
        EventSchedule(1, "", type, LocalDateTime.parse(start), LocalDateTime.parse(end))

    @Test
    fun dayStartsAtFive() {
        assertEquals(LocalDate.of(2026, 12, 1), gameDay(LocalDateTime.parse("2026-12-02T04:59")))
        assertEquals(LocalDate.of(2026, 12, 2), gameDay(LocalDateTime.parse("2026-12-02T05:00")))
    }

    @Test
    fun weeksCoverTheMonthFromSunday() {
        val weeks = MonthCalendar(emptyList(), december).weeks
        assertEquals(5, weeks.size)
        assertEquals(LocalDate.of(2026, 11, 29), weeks.first().days.first())
        assertEquals(LocalDate.of(2027, 1, 2), weeks.last().days.last())
    }

    @Test
    fun scheduleEndsTheDayBeforeFive() {
        listOf("2026-12-07T04:59:59", "2026-12-07T05:00").forEach { end ->
            val calendar = MonthCalendar(listOf(schedule("2026-12-02T12:00", end)), december)
            val days = (1..31).filter { calendar.schedules(december.atDay(it)).isNotEmpty() }
            assertEquals((2..6).toList(), days)
        }
    }

    @Test
    fun barIsSplitByWeekAndUsesFreeLanes() {
        val calendar = MonthCalendar(
            listOf(
                schedule("2026-12-02T12:00", "2026-12-08T04:59"),
                schedule("2026-12-03T12:00", "2026-12-04T04:59"),
                schedule("2026-12-05T12:00", "2026-12-06T04:59")
            ), december
        )
        assertEquals(listOf(Triple(3, 6, 0), Triple(4, 4, 1), Triple(6, 6, 1)), calendar.weeks[0].bars.map { Triple(it.first, it.last, it.lane) })
        assertEquals(listOf(Triple(0, 1, 0)), calendar.weeks[1].bars.map { Triple(it.first, it.last, it.lane) })
        assertEquals(1, calendar.weeks[0].hidden(4, 1))
        assertEquals(0, calendar.weeks[0].hidden(5, 1))
    }

    @Test
    fun filterAndAlwaysOpen() {
        val clanBattle = schedule("2026-12-02T12:00", "2026-12-07T04:59", EventType.ClanBattle)
        val always = schedule("2020-01-01T05:00", "2030-12-31T04:59")
        val day = december.atDay(3)
        assertEquals(listOf(clanBattle), MonthCalendar(listOf(clanBattle, always), december).schedules(day))
        assertTrue(MonthCalendar(listOf(clanBattle), december, setOf(CalendarFilter.CLAN_BATTLE)).schedules(day).isEmpty())
    }
}
