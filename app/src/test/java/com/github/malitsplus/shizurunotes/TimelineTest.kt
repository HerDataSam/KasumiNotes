package com.github.malitsplus.shizurunotes

import com.github.malitsplus.shizurunotes.data.CampaignSchedule
import com.github.malitsplus.shizurunotes.data.CampaignType
import com.github.malitsplus.shizurunotes.data.EventSchedule
import com.github.malitsplus.shizurunotes.data.EventType
import com.github.malitsplus.shizurunotes.data.GachaExchangeLineup
import com.github.malitsplus.shizurunotes.data.GachaSchedule
import com.github.malitsplus.shizurunotes.data.ScheduleGroup
import com.github.malitsplus.shizurunotes.db.GachaPickup
import com.github.malitsplus.shizurunotes.ui.today.Timeline
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime

class TimelineTest {
    private val now = LocalDateTime.of(2026, 12, 26, 12, 0)

    /** Times are given in days from [now] */
    private fun event(type: EventType, start: Long, end: Long) =
        EventSchedule(1, "", type, now.plusDays(start), now.plusDays(end))

    private fun campaign(category: Int, start: Long = -1, end: Long = 5, id: Int = 1) = CampaignSchedule(
        id, "", EventType.Campaign, now.plusDays(start), now.plusDays(end), category, CampaignType.parse(category), 2000.0, 0
    )

    private fun gacha(id: Int, pickups: List<Int> = emptyList(), lineup: List<Int> = emptyList()) = GachaSchedule(
        id, "", EventType.PickUp, now.minusDays(1), now.plusDays(1), "",
        lineup.map { GachaExchangeLineup(0, 0, it, 3, 0) }, 0, 0, pickups.map { GachaPickup(it) }
    )

    private fun timeline(vararg schedules: EventSchedule, at: LocalDateTime = now) = Timeline(schedules.toList(), at)

    @Test
    fun positionsAreDaysFromTheFirstDate() {
        val timeline = timeline(event(EventType.Tower, 0, 2))
        assertEquals(LocalDate.of(2026, 12, 23), timeline.from)
        assertEquals(3.5f, timeline.nowPosition, .001f)
        val bar = timeline.lanes.single().single()
        assertEquals(3.5f, timeline.left(bar), .001f)
        assertEquals(5.5f, timeline.right(bar), .001f)
    }

    @Test
    fun barsLongerThanTheRangeAreClipped() {
        val timeline = timeline(event(EventType.Tower, -100, 100))
        val bar = timeline.lanes.single().single()
        assertEquals(0f, timeline.left(bar), 0f)
        assertEquals(Timeline.DAYS.toFloat(), timeline.right(bar), 0f)
    }

    @Test
    fun outOfRangeAndAlwaysOpenAreDropped() {
        val alwaysOpen = EventSchedule(1, "", EventType.Tower, now, LocalDateTime.of(2030, 1, 1, 0, 0))
        val timeline = timeline(
            alwaysOpen, event(EventType.Tower, -20, -10), event(EventType.Tower, 40, 50), campaign(31, 40, 50)
        )
        assertTrue(timeline.lanes.isEmpty())
        assertTrue(timeline.campaignLanes.isEmpty())
        assertTrue(timeline().lanes.isEmpty())
    }

    @Test
    fun eventsEndingTodayAreKept() {
        val endsAtFive = EventSchedule(1, "", EventType.Hatsune, now.minusDays(9), now.withHour(5))
        assertEquals(1, timeline(endsAtFive).lanes.size)
    }

    @Test
    fun overlappingBarsUseAnotherLane() {
        val a = event(EventType.Hatsune, -2, 3)
        val b = event(EventType.Seven, 1, 8)
        val c = event(EventType.Hatsune, 3, 9)
        val lanes = timeline(c, b, a).lanes
        assertEquals(listOf(listOf(a, c), listOf(b)), lanes.map { lane -> lane.map { it.schedules.single() } })
    }

    @Test
    fun shortBarsKeepTheTouchTarget() {
        val short = EventSchedule(1, "", EventType.Hatsune, now, now.plusHours(1))
        val next = EventSchedule(2, "", EventType.Hatsune, now.plusHours(2), now.plusDays(9))
        val timeline = timeline(short, next)
        assertEquals(2, timeline.lanes.size)
        val bar = timeline.lanes.first().single()
        assertEquals(48f, (timeline.right(bar) - timeline.left(bar)) * Timeline.DAY_WIDTH_DP, .01f)
    }

    @Test
    fun lanesAreOrderedByImportance() {
        val timeline = timeline(
            campaign(81), campaign(91), campaign(31), event(EventType.Abyss, 0, 5), event(EventType.Tower, 0, 5),
            event(EventType.ClanBattle, 0, 5), event(EventType.Seven, 0, 5), gacha(110029), gacha(30418)
        )
        assertEquals(
            listOf(
                ScheduleGroup.PickUp, ScheduleGroup.Gacha, ScheduleGroup.Event, ScheduleGroup.ClanBattle,
                ScheduleGroup.TowerTdf, ScheduleGroup.DomeAbyssSecret
            ), timeline.lanes.map { it.first().group }
        )
        assertEquals(
            listOf(ScheduleGroup.QuestDrop, ScheduleGroup.MasterCoin, ScheduleGroup.Others),
            timeline.campaignLanes.map { it.first().group }
        )
    }

    @Test
    fun partsOfOneEventAreShownOnce() {
        val part = event(EventType.Hatsune, 0, 5)
        assertEquals(1, timeline(part, event(EventType.Hatsune, 0, 5)).lanes.size)
        assertEquals(2, timeline(part, event(EventType.Hatsune, 0, 6)).lanes.size)
        assertEquals(2, timeline(gacha(30001), gacha(30002)).lanes.size)
    }

    @Test
    fun campaignsWithTheSamePeriodAreMerged() {
        val timeline = timeline(
            campaign(82), campaign(81), campaign(81, id = 2), campaign(83, end = 6), campaign(91), campaign(99999)
        )
        val others = timeline.campaignLanes.flatten().filter { it.group == ScheduleGroup.Others }
        assertEquals(2, others.size)
        // Keep only one of identical schedules
        assertEquals(listOf(0, 81, 82), others.first().schedules.map { (it as CampaignSchedule).campaignType.value })
        assertEquals(1, others.last().schedules.size)
        assertEquals(3, timeline.campaignLanes.flatten().size)
    }

    @Test
    fun pickUpIconsFollowTheFallbackOrder() {
        assertEquals(3, gacha(30001, listOf(100101, 100201, 100301), listOf(100401)).unitIconUrls.size)
        assertEquals(2, gacha(30001, lineup = listOf(100401, 100501)).unitIconUrls.size)
        assertEquals(1, gacha(30001).unitIconUrls.size)
        assertTrue(event(EventType.Tower, 0, 1).unitIconUrls.isEmpty())
    }

    @Test
    fun schedulesOpenTheirScreen() {
        fun target(type: EventType) = event(type, 0, 1).navTarget
        assertEquals(R.id.nav_secret_dungeon, target(EventType.SecretDungeon))
        assertEquals(R.id.nav_tdf, target(EventType.TDF))
        assertEquals(R.id.nav_dome, target(EventType.Dome))
        assertEquals(R.id.nav_abyss, target(EventType.Abyss))
        assertEquals(R.id.nav_hatsune_stage, target(EventType.Seven))
        assertEquals(R.id.nav_tower_area, target(EventType.Tower))
        assertEquals(R.id.nav_hatsune_stage, target(EventType.Hatsune))
        assertEquals(R.id.nav_gacha_list, gacha(110029).navTarget)
    }
}
