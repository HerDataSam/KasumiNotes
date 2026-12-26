package com.github.malitsplus.shizurunotes

import com.github.malitsplus.shizurunotes.common.ScheduleNotifications.due
import com.github.malitsplus.shizurunotes.common.ScheduleNotifications.next
import com.github.malitsplus.shizurunotes.common.ScheduleNotifications.notices
import com.github.malitsplus.shizurunotes.data.EventSchedule
import com.github.malitsplus.shizurunotes.data.EventType
import com.github.malitsplus.shizurunotes.ui.calendar.CalendarFilter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDateTime

class ScheduleNotificationsTest {
    private val all = CalendarFilter.entries.toSet()

    private fun time(text: String) = LocalDateTime.parse(text)

    private fun schedule(start: String, end: String, type: EventType = EventType.Tower) = EventSchedule(1, "", type, time(start), time(end))

    private val tower = schedule("2026-12-02T12:00", "2026-12-10T04:59")

    @Test
    fun startAndTheEveningBeforeTheEnd() {
        val notices = notices(listOf(tower), all)
        assertEquals(listOf(time("2026-12-02T12:00"), time("2026-12-09T20:00")), notices.map { it.time })
        assertEquals(listOf(false, true), notices.map { it.isEnd })
    }

    @Test
    fun noEndNoticeBeforeTheStart() {
        assertEquals(listOf(false), notices(listOf(schedule("2026-12-09T21:00", "2026-12-10T04:59")), all).map { it.isEnd })
    }

    @Test
    fun onlyTurnedOnTypesAndNothingPermanent() {
        val permanent = schedule("2026-12-02T12:00", "2030-01-01T00:00")
        val clanBattle = schedule("2026-12-25T05:00", "2026-12-29T23:59", EventType.ClanBattle)
        assertEquals(0, notices(listOf(permanent), all).size)
        assertEquals(listOf(clanBattle, clanBattle), notices(listOf(tower, clanBattle), setOf(CalendarFilter.CLAN_BATTLE)).map { it.schedule })
        assertEquals(0, notices(listOf(tower), emptySet()).size)
    }

    @Test
    fun lateNoticesAreShownOnceAndNotAfterTwelveHours() {
        val notices = notices(listOf(tower), all)
        val before = time("2026-12-01T00:00")
        assertEquals(1, due(notices, before, time("2026-12-02T12:10")).size)
        assertEquals(time("2026-12-02T12:00"), next(notices, before, time("2026-12-02T12:10")))
        // Already shown
        assertEquals(0, due(notices, time("2026-12-02T12:10"), time("2026-12-02T12:20")).size)
        assertEquals(time("2026-12-09T20:00"), next(notices, time("2026-12-02T12:10"), time("2026-12-02T12:20")))
        // Too late
        assertEquals(0, due(notices, before, time("2026-12-03T00:00")).size)
        // The schedule has ended
        assertEquals(0, due(notices, before, time("2026-12-10T05:00")).size)
        assertNull(next(notices, before, time("2026-12-10T05:00")))
    }
}
