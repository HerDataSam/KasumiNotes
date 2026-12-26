package com.github.malitsplus.shizurunotes

import com.github.malitsplus.shizurunotes.common.Statics
import com.github.malitsplus.shizurunotes.data.ExEnhanceCosts
import com.github.malitsplus.shizurunotes.data.LevelCosts
import com.github.malitsplus.shizurunotes.data.MasterySlot
import com.github.malitsplus.shizurunotes.data.MasteryStep
import com.github.malitsplus.shizurunotes.data.PrincessKnight
import com.github.malitsplus.shizurunotes.data.SkillEffect
import com.github.malitsplus.shizurunotes.db.ExEquipmentEnhanceData
import com.github.malitsplus.shizurunotes.db.ExEquipmentRankUpData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LevelCostsTest {

    @Test
    fun remainingTalentPoints() {
        // Totals of the database, the differences are the costs shown in the game
        val costs = LevelCosts(
            mapOf(1 to 0L, 944 to 2208560L, 945 to 2213249L, 950 to 2236769L, 951 to 2241488L, 952 to 2246212L)
        )
        assertEquals(4724, costs.remaining(951))
        assertEquals(4689, costs.remaining(944, 945))
        assertEquals(4719, costs.remaining(950, 951))
        assertEquals("the total at the highest level", 2246212, costs.remaining(952))
        assertEquals(0, LevelCosts(emptyMap()).remaining(5))
    }

    @Test
    fun exEquipmentOfThreeStars() {
        val costs = ExEnhanceCosts(
            listOf(0 to 800, 0 to 1000, 0 to 1200, 1 to 1400, 2 to 1600).mapIndexed { index, (rank, point) ->
                ExEquipmentEnhanceData(rank, index + 1, point, 30)
            },
            listOf(ExEquipmentRankUpData(1, 100000), ExEquipmentRankUpData(2, 200000))
        )
        assertEquals(6000, costs.points.remaining(0))
        assertEquals(1600, costs.points.remaining(4))
        assertEquals(180000, costs.enhanceMana.remaining(0))
        assertEquals(2, costs.rankUps.remaining(0))
        assertEquals(300000, costs.rankUpMana.remaining(0))
        assertEquals(200000, costs.rankUpMana.remaining(4))
    }

    @Test
    fun roleMasteryItems() {
        val slot = MasterySlot(1, "", listOf(20, 40, 50, 60, 70, 90).mapIndexed { star, count ->
            MasteryStep(5, star, "", "", 7, count)
        })
        assertEquals("the next step from 2 stars is 60", mapOf(7 to 60 + 70 + 90), slot.remainingItems(2))
        assertEquals("everything at the highest step", mapOf(7 to 330), slot.remainingItems(5))
    }

    @Test
    fun totalEffectsOfTheSameKindAreAdded() {
        val all = listOf(1, 2, 3, 4, 5)
        val total = PrincessKnight.total(
            listOf(SkillEffect(listOf(1), 1, 100), SkillEffect(all, 1, 50), SkillEffect(listOf(1), 1, 200))
        )
        assertEquals(listOf(SkillEffect(all, 1, 50), SkillEffect(listOf(1), 1, 300)), total)
    }

    @Test
    fun sharedItemIcons() {
        assertTrue(Statics.itemIconUrl(91002).endsWith("/91001.webp"))
        assertTrue(Statics.itemIconUrl(96011).endsWith("/96001.webp"))
        assertTrue(Statics.itemIconUrl(96012).endsWith("/96001.webp"))
        assertTrue(Statics.itemIconUrl(25101).endsWith("/25101.webp"))
    }
}
