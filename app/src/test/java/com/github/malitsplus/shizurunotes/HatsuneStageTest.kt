package com.github.malitsplus.shizurunotes

import com.github.malitsplus.shizurunotes.common.TextImage
import com.github.malitsplus.shizurunotes.data.EventType
import com.github.malitsplus.shizurunotes.data.HatsuneStage
import org.junit.Assert.assertEquals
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
    fun missingImagesAreNotRequestedAgain() {
        TextImage.markMissing("kr/none.webp")
        assertEquals(listOf("jp/none.webp"), TextImage.withoutMissing(listOf("kr/none.webp", "jp/none.webp")))
    }
}
