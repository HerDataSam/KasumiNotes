package com.github.malitsplus.shizurunotes.db

import com.github.malitsplus.shizurunotes.data.Chara
import com.github.malitsplus.shizurunotes.data.CharaStoryStatus
import com.github.malitsplus.shizurunotes.data.OneStoryStatus

class CharaStoryStatusData(
    @Column("story_id") val storyId: Int,
    @Column("unlock_story_name") val unlockStoryName: String = "",
    @Column("status_type_1") val statusType1: Int = 0,
    @Column("status_rate_1") val statusRate1: Int = 0,
    @Column("status_type_2") val statusType2: Int = 0,
    @Column("status_rate_2") val statusRate2: Int = 0,
    @Column("status_type_3") val statusType3: Int = 0,
    @Column("status_rate_3") val statusRate3: Int = 0,
    @Column("status_type_4") val statusType4: Int = 0,
    @Column("status_rate_4") val statusRate4: Int = 0,
    @Column("status_type_5") val statusType5: Int = 0,
    @Column("status_rate_5") val statusRate5: Int = 0,
    @Column("love_level") val loveLevel: Int = 0,
    @Column("chara_id_1") val charaId1: Int = 0
) {
    fun getCharaStoryStatus(chara: Chara): OneStoryStatus {
        val list = mutableListOf<CharaStoryStatus>()
        val types = listOf(statusType1, statusType2, statusType3, statusType4, statusType5)
        val rates = listOf(statusRate1, statusRate2, statusRate3, statusRate4, statusRate5)

        for (i in types.indices) {
            if (types[i] != 0) {
                list.add(CharaStoryStatus(chara.charaId, types[i], rates[i].toDouble()))
            }
        }
        return OneStoryStatus(storyId, unlockStoryName, charaId1, loveLevel, list)
    }
}
