package com.github.malitsplus.shizurunotes

import com.github.malitsplus.shizurunotes.common.TextImage
import com.github.malitsplus.shizurunotes.data.EventType
import com.github.malitsplus.shizurunotes.data.HatsuneStage
import com.github.malitsplus.shizurunotes.data.ScheduleState
import com.github.malitsplus.shizurunotes.db.HatsuneSchedule
import com.github.malitsplus.shizurunotes.db.MasterHatsune
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime

class HatsuneStageTest {
    private val time = LocalDateTime.of(2026, 12, 26, 12, 0)

    private fun stage(id: Int, type: EventType, original: Int) =
        HatsuneStage(id, time, time, time, "", type, 131701, original)

    @Test
    fun badgeMarksReruns() {
        assertEquals(0, stage(10152, EventType.Hatsune, 0).badge)
        assertEquals(R.string.event_badge_rerun, stage(10171, EventType.Hatsune, 10150).badge)
        assertEquals(0, stage(10210, EventType.Seven, 0).badge)
        assertEquals(0, stage(20070, EventType.Shiori, 10128).badge)
    }

    private fun paths(stage: HatsuneStage, server: String) =
        stage.imageUrls(server).map { it.substringAfter("/pcrn/") }

    @Test
    fun rerunsAndSideStoriesUseTheImageOfTheOriginalEvent() {
        assertEquals(listOf("jp/event/10128.webp"), paths(stage(20070, EventType.Shiori, 10128), "jp"))
        assertEquals(listOf("jp/event/10150.webp"), paths(stage(10171, EventType.Hatsune, 10150), "jp"))
        assertEquals(listOf("jp/event/10152.webp"), paths(stage(10152, EventType.Hatsune, 0), "jp"))
    }

    @Test
    fun koreanImageComesFirstExceptOnTheJapaneseServer() {
        val stage = stage(10152, EventType.Hatsune, 0)
        for (server in listOf("kr", "custom"))
            assertEquals(listOf("kr/event/10152.webp", "jp/event/10152.webp"), paths(stage, server))
        assertEquals(listOf("jp/event/10152.webp"), paths(stage, "jp"))
    }

    @Test
    fun sevenEventsEndWithTheCharacterIcon() {
        val seven = stage(10201, EventType.Seven, 0)
        assertEquals(
            listOf("kr/event/10201.webp", "jp/event/10201.webp", "jp/icon/unit/131731.webp"), paths(seven, "custom")
        )
        assertEquals(listOf("jp/event/10201.webp", "jp/icon/unit/131731.webp"), paths(seven, "jp"))
    }

    @Test
    fun pastRunsTakeTheTitleOfTheSameEvent() {
        fun schedule(id: Int, title: String, original: Int) = HatsuneSchedule(id, title, "", "", "", 0, original)
        val titles = MasterHatsune.titlesByRoot(
            listOf(
                schedule(10001, "", 0), schedule(20001, "side story", 10001),
                schedule(10150, "", 0), schedule(10171, "rerun", 10150)
            )
        )
        assertEquals(mapOf(10001 to "side story", 10150 to "rerun"), titles)
    }

    @Test
    fun searchFindsTitleAndCharacterIgnoringSpacesAndCase() {
        val stage = HatsuneStage(
            10035, time, time, time, "스타라이트 프린세스\\nRe:M@STER!", EventType.Hatsune, 0, 0, listOf("우즈키(데레마스)")
        )
        for (query in listOf("", "라이트프린", "세스 re:m", "우즈키")) assertTrue(query, stage.matches(query))
        assertFalse(stage.matches("유이"))
    }

    private fun run(id: Int, start: LocalDateTime, end: LocalDateTime) = HatsuneStage(id, start, start, end, "")

    @Test
    fun listStartsAtTheOngoingOrTheNextEvent() {
        val ended = run(1, time.minusDays(20), time.minusDays(10))
        val ongoing = run(2, time.minusDays(1), time.plusDays(5))
        val next = run(3, time.plusDays(10), time.plusDays(20))
        val later = run(4, time.plusDays(30), time.plusDays(40))
        val open = LocalDateTime.of(2030, 12, 30, 14, 59)
        val alwaysOpen = run(5, open, open)
        val all = listOf(alwaysOpen, ended, later, ongoing, next)
        assertEquals(listOf(4, 3, 2, 1, 5), HatsuneStage.sort(all).map { it.eventId })
        assertEquals(ongoing, HatsuneStage.current(all, time))
        assertEquals(next, HatsuneStage.current(all - ongoing, time))
        assertEquals(null, HatsuneStage.current(listOf(ended, alwaysOpen), time))
    }

    @Test
    fun scheduleStates() {
        val states = listOf(time.minusDays(1) to time, time.plusDays(1) to time.plusDays(2), time.minusDays(2) to time.minusDays(1))
            .map { (start, end) -> ScheduleState.of(start, end, time) }
        assertEquals(listOf(ScheduleState.ONGOING, ScheduleState.UPCOMING, ScheduleState.ENDED), states)
        assertEquals(ScheduleState.ALWAYS_OPEN, ScheduleState.of(time.minusYears(1), time.withYear(2030), time))
    }

    @Test
    fun missingImagesAreNotRequestedAgain() {
        TextImage.markMissing("kr/none.webp")
        assertEquals(listOf("jp/none.webp"), TextImage.withoutMissing(listOf("kr/none.webp", "jp/none.webp")))
    }
}
