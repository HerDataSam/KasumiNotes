package com.github.malitsplus.shizurunotes

import com.github.malitsplus.shizurunotes.data.AlphaEnhance
import com.github.malitsplus.shizurunotes.data.LabyrinthQuest
import com.github.malitsplus.shizurunotes.data.Picture
import com.github.malitsplus.shizurunotes.data.PointReward
import com.github.malitsplus.shizurunotes.data.Relic
import com.github.malitsplus.shizurunotes.data.nextReward
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LabyrinthTest {
    /** Ids, rewards and levels from the database */
    private val quests = listOf(
        LabyrinthQuest(770110101, 1, 111, 360), LabyrinthQuest(770410101, 1, 241, 390), LabyrinthQuest(770421301, 2, 342, 590),
        LabyrinthQuest(770330101, 3, 133, 350), LabyrinthQuest(770330102, 3, 233, 350), LabyrinthQuest(770330601, 3, 333, 365),
        LabyrinthQuest(770331101, 3, 333, 380), LabyrinthQuest(770331601, 3, 333, 400),
        LabyrinthQuest(770530101, 3, 253, 500), LabyrinthQuest(770530601, 3, 353, 515), LabyrinthQuest(770531101, 3, 353, 530), LabyrinthQuest(770531601, 3, 553, 550)
    )

    @Test
    fun questsOfDifficulty() {
        fun ids(difficulty: Int) = LabyrinthQuest.ofDifficulty(quests, difficulty).map { it.id }
        assertEquals("ends after area 3", listOf(770110101, 770330101), ids(1))
        assertEquals(listOf(770110101, 770410101, 770330102, 770530101), ids(2))
        assertEquals(listOf(770110101, 770410101, 770421301, 770330601, 770530601), ids(3))
        assertEquals(listOf(770110101, 770410101, 770421301, 770331601, 770531601), ids(5))
    }

    @Test
    fun enhanceValues() {
        assertEquals("25%", AlphaEnhance.format(1, 2500))
        assertEquals("20%", AlphaEnhance.format(100, 20))
        assertEquals("20", AlphaEnhance.format(107, 2000))
        assertEquals("30%", AlphaEnhance.format(AlphaEnhance.TALENT_BONUS, 3000))
        assertEquals("1,000", AlphaEnhance.format(AlphaEnhance.START_RUPEES, 1000))
        assertEquals("25%", AlphaEnhance.format(AlphaEnhance.OTHER + 5, 25))
    }

    @Test
    fun highestRelicOfASeriesHasFourStars() {
        fun relic(markCount: Int) = Relic(31006, "풍신의 호풍 은총", 3, 1, "가속", markCount, 9999, 10, "", "", "", "")
        assertEquals(listOf(4, 3, 3), listOf(5, 3, 1).map { relic(it).rarity })
        assertEquals("★★★★", relic(5).stars)
        assertTrue(relic(5).matches("", 0, 4))
        assertFalse(relic(5).matches("", 0, 3))
    }

    @Test
    fun searchesRelics() {
        val relic = Relic(11002, "수련 방패", 1, 1, "가속", 1, 1800, 10, "데미지를 입을 때마다 TP 100 회복(최대 1회)", "", "", "")
        assertTrue(relic.matches("", 0, 0))
        assertTrue(relic.matches("tp 회복", 1, 1))
        assertTrue(relic.matches("가속", 0, 0))
        assertFalse(relic.matches("방패", 2, 0))
        assertFalse(relic.matches("방패 검", 0, 0))
        assertEquals("가속+1", relic.badge)
    }

    @Test
    fun findsNextReward() {
        val rewards = listOf(1000L, 2000L, 3000L).map { PointReward(it, Picture(null, "", "")) }
        assertEquals(listOf(0, 1, 2, 2), listOf(0L, 1000L, 2500L, 9999L).map { nextReward(rewards, it) })
    }
}
