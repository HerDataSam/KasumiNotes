package com.github.malitsplus.shizurunotes

import com.github.malitsplus.shizurunotes.common.TextImage
import com.github.malitsplus.shizurunotes.data.EventType
import com.github.malitsplus.shizurunotes.data.HatsuneStage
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

    @Test
    fun missingImagesAreNotRequestedAgain() {
        TextImage.markMissing("kr/none.webp")
        assertEquals(listOf("jp/none.webp"), TextImage.withoutMissing(listOf("kr/none.webp", "jp/none.webp")))
    }
}
