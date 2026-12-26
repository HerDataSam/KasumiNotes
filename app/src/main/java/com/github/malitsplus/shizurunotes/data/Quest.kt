package com.github.malitsplus.shizurunotes.data

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.db.Column
import com.github.malitsplus.shizurunotes.db.DBHelper

class Quest(
    @Column("quest_id") val questId: Int,
    @Column("area_id") val areaId: Int,
    @Column("quest_name") val questName: String,
    @Column("wave_group_id_1") val waveGroupId1: Int = 0,
    @Column("wave_group_id_2") val waveGroupId2: Int = 0,
    @Column("wave_group_id_3") val waveGroupId3: Int = 0,
    @Column("reward_image_1") val rewardImage1: Int = 0,
    @Column("reward_image_2") val rewardImage2: Int = 0,
    @Column("reward_image_3") val rewardImage3: Int = 0,
    @Column("reward_image_4") val rewardImage4: Int = 0,
    @Column("reward_image_5") val rewardImage5: Int = 0
) {
    val isExploration: Boolean
        get() = areaId >= EXPLORATION_AREA_ID

    val waveGroupList: List<WaveGroup> by lazy {
        val list = mutableListOf<WaveGroup>()
        val waveGroupIds = listOf(waveGroupId1, waveGroupId2, waveGroupId3).filter { it != 0 }
        DBHelper.get().getWaveGroupData(waveGroupIds)?.forEach {
            list.add(it.getWaveGroup(false))
        }
        list
    }

    val rewardImages: List<Int> by lazy {
        val list = mutableListOf<Int>()
        listOf(rewardImage1, rewardImage2, rewardImage3, rewardImage4, rewardImage5).forEach { img ->
            if (img > 100000 || (img in 30000..39999) || (isExploration && img != 0)) {
                list.add(img)
            }
        }
        list
    }

    fun contains(itemId: Int): Boolean {
        dropList.forEach {
            if (isSameDrop(it.rewardId, itemId)) {
                return true
            }
        }
        return false
    }

    fun calcPoints(itemList: List<Item>?): Double {
        var point = 0.0
        itemList?.forEach { item ->
            dropList.forEach {
                if (isSameDrop(it.rewardId, item.itemId)) {
                    point += it.odds
                }
            }
        }
        return point
    }

    fun getOdds(itemList: List<Item>): Int {
        var odds: Int = 0
        itemList.forEach { item ->
            dropList.forEach {
                if (isSameDrop(it.rewardId, item.itemId)) {
                    odds += it.odds
                }
            }
        }
        return odds
    }

    val dropList: MutableList<RewardData> by lazy {
        mutableListOf<RewardData>().apply {
            rewardImages.forEach { rewardImage ->
                waveGroupList.forEach { wave ->
                    wave.dropRewardList?.forEach { drop ->
                        drop.rewardList.forEach { reward ->
                            if (reward.rewardId == rewardImage) {
                                this.add(reward)
                            }
                        }
                    }
                }
            }
            waveGroupList.forEach { wave ->
                wave.dropRewardList?.forEach { drop ->
                    drop.rewardList.forEach { reward ->
                        if ((reward.rewardType == 4 || isExploration) && !rewardImages.contains(reward.rewardId))
                            this.add(reward)
                    }
                }
            }
        }
    }

    val dropGold: Int by lazy {
        var gold = 0
        waveGroupList.forEach { wave ->
            wave.dropGoldList?.forEach {
                gold += it
            }
        }
        gold
    }

    val questType: QuestType by lazy {
        when (areaId) {
            in 11000..11999 -> QuestType.Normal
            in 12000..12999 -> QuestType.Hard
            in 13000..13999 -> QuestType.VeryHard
            else -> QuestType.Others
        }
    }

    companion object {
        /** Shrine 18001, temple 19001, exploration 21001 and 21002 */
        const val EXPLORATION_AREA_ID = 18000
    }

    enum class QuestType {
        Normal,
        Hard,
        VeryHard,
        Others;

        fun description(): String {
            return when (this) {
                Normal -> I18N.getStringWithSpace(R.string.text_quest_normal)
                Hard -> I18N.getStringWithSpace(R.string.text_quest_hard)
                VeryHard -> I18N.getStringWithSpace(R.string.text_quest_very_hard)
                Others -> I18N.getStringWithSpace(R.string.title_exploration)
            }
        }

        fun backgroundColor(): Int {
            return when (this) {
                Normal -> R.drawable.shape_text_tag_background
                Hard -> R.drawable.shape_text_tag_background_variant
                VeryHard -> R.drawable.shape_text_tag_background_yellow
                else -> R.drawable.shape_text_tag_background
            }
        }
    }
}

/** An equipment and its pieces differ only in the leading digits: 6-digit ids share the last 4, 8-digit ids the last 6 */
fun isSameDrop(rewardId: Int, itemId: Int): Boolean =
    if (rewardId >= 10000000 || itemId >= 10000000) {
        rewardId >= 10000000 && itemId >= 10000000 && rewardId % 1000000 == itemId % 1000000
    } else {
        rewardId % 10000 == itemId % 10000
    }
