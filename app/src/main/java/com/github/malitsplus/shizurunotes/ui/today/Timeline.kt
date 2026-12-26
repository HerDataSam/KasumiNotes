package com.github.malitsplus.shizurunotes.ui.today

import com.github.malitsplus.shizurunotes.data.CampaignSchedule
import com.github.malitsplus.shizurunotes.data.EventSchedule
import com.github.malitsplus.shizurunotes.data.ScheduleGroup
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime

/***
 * One bar of the timeline. Campaigns of the same group and time are merged into one
 */
class TimelineBar(
    val group: ScheduleGroup,
    val schedules: List<EventSchedule>
) {
    val start: LocalDateTime = schedules.first().startTime
    val end: LocalDateTime = schedules.first().endTime
}

/***
 * Timeline of My Page. Positions are in days, 0 is midnight of [from]
 */
class Timeline(
    allSchedules: List<EventSchedule>,
    val now: LocalDateTime
) {
    val from: LocalDate = now.toLocalDate().minusDays(DAYS_BEFORE)

    /** Each element is a row, and the items in a row don't overlap */
    val lanes: List<List<TimelineBar>>
    val campaignLanes: List<List<TimelineBar>>

    init {
        val (campaigns, events) = allSchedules
            .filter { !it.isAlwaysOpen && position(it.startTime) < DAYS && position(it.endTime) > 0f }
            .partition { it is CampaignSchedule }
        lanes = pack(bars(events))
        campaignLanes = pack(bars(campaigns))
    }

    private fun position(time: LocalDateTime): Float {
        return (Duration.between(from.atStartOfDay(), time).seconds / SECONDS_PER_DAY).coerceIn(0f, DAYS.toFloat())
    }

    val nowPosition: Float
        get() = position(now)

    fun left(bar: TimelineBar): Float = position(bar.start)

    /** Keep very short items wide enough to tap */
    fun right(bar: TimelineBar): Float = maxOf(position(bar.end), left(bar) + MIN_BAR_DAYS)

    private fun pack(bars: List<TimelineBar>): List<List<TimelineBar>> {
        return bars.groupBy { it.group }
            .toSortedMap(compareBy { GROUP_ORDER.indexOf(it) })
            .values.flatMap { sameGroup ->
                val result = mutableListOf<MutableList<TimelineBar>>()
                sameGroup.sortedWith(compareBy({ it.start }, { it.end })).forEach { bar ->
                    val lane = result.firstOrNull { right(it.last()) <= left(bar) }
                        ?: mutableListOf<TimelineBar>().also { result.add(it) }
                    lane.add(bar)
                }
                result
            }
    }

    companion object {
        const val DAYS_BEFORE = 3L
        const val DAYS = 34
        const val DAY_WIDTH_DP = 36

        /** 48dp */
        const val MIN_BAR_DAYS = 48f / DAY_WIDTH_DP
        private const val SECONDS_PER_DAY = 86400f

        private val GROUP_ORDER = listOf(
            ScheduleGroup.PickUp,
            ScheduleGroup.Gacha,
            ScheduleGroup.Event,
            ScheduleGroup.ClanBattle,
            ScheduleGroup.TowerTdf,
            ScheduleGroup.DomeAbyssSecret,
            ScheduleGroup.QuestDrop,
            ScheduleGroup.MasterCoin,
            ScheduleGroup.Mana,
            ScheduleGroup.ShrineTemple,
            ScheduleGroup.Others
        )

        /** In the order of the rows, campaigns last */
        fun bars(schedules: List<EventSchedule>): List<TimelineBar> {
            val (campaigns, events) = schedules.partition { it is CampaignSchedule }
            val order = compareBy<TimelineBar>({ GROUP_ORDER.indexOf(it.group) }, { it.start }, { it.end })
            return events
                // Events split into parts have the same title and time
                .distinctBy { if (it.group == ScheduleGroup.Event) listOf(it.type, it.title, it.startTime, it.endTime) else it }
                .map { TimelineBar(it.group, listOf(it)) }.sortedWith(order) + merge(campaigns.filterIsInstance<CampaignSchedule>()).sortedWith(order)
        }

        private fun merge(campaigns: List<CampaignSchedule>): List<TimelineBar> {
            // campaign_schedule contains fully identical schedules
            return campaigns.distinctBy { listOf(it.category, it.value, it.startTime, it.endTime) }
                .groupBy { Triple(it.group, it.startTime, it.endTime) }
                .map { (key, schedules) -> TimelineBar(key.first, schedules.sortedBy { it.importance }) }
        }
    }
}
