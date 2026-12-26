package com.github.malitsplus.shizurunotes.ui.calendar

import androidx.annotation.StringRes
import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.data.CampaignSchedule
import com.github.malitsplus.shizurunotes.data.EventSchedule
import com.github.malitsplus.shizurunotes.data.ScheduleGroup
import com.github.malitsplus.shizurunotes.ui.today.Timeline
import com.github.malitsplus.shizurunotes.ui.today.TimelineBar
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth
import java.time.temporal.TemporalAdjusters

/** A day of the game starts at 5:00 */
private const val DAY_START_HOUR = 5L

fun gameDay(time: LocalDateTime): LocalDate = time.minusHours(DAY_START_HOUR).toLocalDate()

/** The filters of the calendar in display order */
enum class CalendarFilter(@StringRes val label: Int) {
    EVENT(R.string.schedule_group_event),
    PICK_UP(R.string.schedule_group_pick_up),
    CAMPAIGN(R.string.quest_campaign),
    CLAN_BATTLE(R.string.schedule_group_clan_battle),
    BATTLE(R.string.calendar_battle);

    /** Setting of the notifications, off by default */
    val notificationKey: String
        get() = "scheduleNotification_$name"

    companion object {
        fun of(schedule: EventSchedule): CalendarFilter = if (schedule is CampaignSchedule) CAMPAIGN else when (schedule.group) {
            ScheduleGroup.Event -> EVENT
            ScheduleGroup.PickUp, ScheduleGroup.Gacha -> PICK_UP
            ScheduleGroup.ClanBattle -> CLAN_BATTLE
            ScheduleGroup.TowerTdf, ScheduleGroup.DomeAbyssSecret -> BATTLE
            else -> CAMPAIGN
        }
    }
}

/** @param first index of the first day in the week */
class CalendarBar(val bar: TimelineBar, val first: Int, val last: Int, val lane: Int)

class CalendarWeek(val days: List<LocalDate>, val bars: List<CalendarBar>) {
    /** Bars of the day that don't fit in [lanes] */
    fun hidden(day: Int, lanes: Int): Int = bars.count { it.lane >= lanes && day in it.first..it.last }
}

/***
 * The weeks of a month, starting on Sunday, with the schedules as bars
 */
class MonthCalendar(schedules: List<EventSchedule>, val month: YearMonth, hidden: Set<CalendarFilter> = emptySet()) {
    // Pickups take several rows, so the others come first
    private val bars = Timeline.bars(schedules.filter { !it.isAlwaysOpen && CalendarFilter.of(it) !in hidden })
        .sortedBy { BAR_ORDER.indexOf(CalendarFilter.of(it.schedules.first())) }

    val weeks: List<CalendarWeek> = generateSequence(
        month.atDay(1).with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY))
    ) { it.plusWeeks(1) }
        .takeWhile { it <= month.atEndOfMonth() }
        .map { week(it) }.toList()

    fun schedules(day: LocalDate): List<EventSchedule> = bars.filter { day in it.days }.flatMap { it.schedules }

    private fun week(sunday: LocalDate): CalendarWeek {
        val days = (0L..6L).map { sunday.plusDays(it) }
        val laneEnds = mutableListOf<Int>()
        return CalendarWeek(days, bars.mapNotNull { bar ->
            val first = days.indexOfFirst { it in bar.days }
            if (first == -1) return@mapNotNull null
            val last = days.indexOfLast { it in bar.days }
            val lane = laneEnds.indexOfFirst { it < first }.takeIf { it != -1 } ?: laneEnds.size.also { laneEnds.add(-1) }
            laneEnds[lane] = last
            CalendarBar(bar, first, last, lane)
        })
    }

    /** The end isn't part of the schedule */
    private val TimelineBar.days: ClosedRange<LocalDate>
        get() = gameDay(start).let { it..maxOf(it, gameDay(end.minusSeconds(1))) }

    private companion object {
        val BAR_ORDER = listOf(
            CalendarFilter.EVENT, CalendarFilter.CLAN_BATTLE, CalendarFilter.BATTLE, CalendarFilter.PICK_UP, CalendarFilter.CAMPAIGN
        )
    }
}
