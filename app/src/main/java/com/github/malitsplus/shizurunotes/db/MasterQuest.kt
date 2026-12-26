package com.github.malitsplus.shizurunotes.db

import com.github.malitsplus.shizurunotes.data.Format
import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Item
import com.github.malitsplus.shizurunotes.data.Picture
import com.github.malitsplus.shizurunotes.data.PictureGrid
import com.github.malitsplus.shizurunotes.data.Quest
import com.github.malitsplus.shizurunotes.data.QuestArea
import com.github.malitsplus.shizurunotes.data.isSameDrop
import com.github.malitsplus.shizurunotes.ui.base.PictureGridVT

class MasterQuest {
    private val reward = MasterReward()
    private val itemNames = mutableMapOf<Pair<Int, Int>, String>()

    val quest: List<Quest> get() = DBHelper.get().getQuests().orEmpty()

    val questArea: List<QuestArea> get() = DBHelper.get().getQuestAreas().orEmpty()

    /** Newest area first */
    fun areas(isExploration: Boolean): List<QuestArea> {
        val areas = questArea.filter { it.isExploration == isExploration }
        return if (isExploration) areas.sortedByDescending { it.areaId }
        else areas.sortedWith(compareBy({ it.startTime }, { it.areaNum })).asReversed()
    }

    /***
     * Drops of a quest with their chance
     * @param searched marked in the list. The difficulty is only shown for a search, an area has one difficulty
     */
    fun drops(quest: Quest, searched: List<Item> = emptyList()) = PictureGridVT(PictureGrid(
        quest.questName,
        quest.dropList.map { drop ->
            Picture(
                drop.rewardIcon, itemNames.getOrPut(drop.rewardType to drop.rewardId) { reward.itemName(drop.rewardType, drop.rewardId) },
                drop.oddsString, isMarked = searched.any { isSameDrop(drop.rewardId, it.itemId) }
            )
        },
        note = listOfNotNull(
            quest.questType.description().trim().takeIf { searched.isNotEmpty() },
            I18N.getString(R.string.text_drop_mana_s, Format.number(quest.dropGold)).takeIf { quest.dropGold > 0 }
        ).joinToString(" · ")
    ))
}
