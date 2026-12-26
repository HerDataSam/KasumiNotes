package com.github.malitsplus.shizurunotes

import com.github.malitsplus.shizurunotes.data.CampaignType
import com.github.malitsplus.shizurunotes.data.ScheduleGroup
import org.junit.Assert.assertEquals
import org.junit.Test

class ScheduleGroupTest {
    @Test
    fun campaignCategoriesMapToTheirGroup() {
        val expected = mapOf(
            75 to ScheduleGroup.Others,
            76 to ScheduleGroup.Others,
            331 to ScheduleGroup.QuestDrop,
            332 to ScheduleGroup.QuestDrop,
            341 to ScheduleGroup.Mana,
            342 to ScheduleGroup.Mana,
            541 to ScheduleGroup.Mana,
            621 to ScheduleGroup.QuestDrop,
            631 to ScheduleGroup.Mana,
            641 to ScheduleGroup.Others,
            651 to ScheduleGroup.MasterCoin,
            661 to ScheduleGroup.Others,
            662 to ScheduleGroup.Others,
            711 to ScheduleGroup.DomeAbyssSecret,
            712 to ScheduleGroup.DomeAbyssSecret,
            901 to ScheduleGroup.Others,
            1041 to ScheduleGroup.MasterCoin,
            1051 to ScheduleGroup.Others,
            31 to ScheduleGroup.QuestDrop,
            45 to ScheduleGroup.Mana,
            37 to ScheduleGroup.ShrineTemple,
            91 to ScheduleGroup.MasterCoin
        )
        expected.forEach { (category, group) ->
            assertEquals("value of $category", category, CampaignType.parse(category).value)
            assertEquals("group of $category", group, CampaignType.parse(category).group)
        }
    }

    @Test
    fun categoryValuesAreUnique() {
        val values = CampaignType.values().map { it.value }
        assertEquals(values.size, values.toSet().size)
    }

    @Test
    fun unknownCategoryFallsBackToOthers() {
        listOf(333, 611, 801, 1111, 99999, -1).forEach {
            assertEquals(CampaignType.none, CampaignType.parse(it))
            assertEquals(ScheduleGroup.Others, CampaignType.parse(it).group)
        }
    }
}
