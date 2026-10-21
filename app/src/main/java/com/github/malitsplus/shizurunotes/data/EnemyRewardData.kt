package com.github.malitsplus.shizurunotes.data

import com.github.malitsplus.shizurunotes.db.Column

class EnemyRewardData(
    @Column("drop_reward_id") val dropRewardId: Int = 0,
    @Column("drop_count") val dropCount: Int = 0,
    @Column("reward_type_1") val rewardType1: Int = 0,
    @Column("reward_id_1") val rewardId1: Int = 0,
    @Column("reward_num_1") val rewardNum1: Int = 0,
    @Column("odds_1") val odds1: Int = 0,
    @Column("reward_type_2") val rewardType2: Int = 0,
    @Column("reward_id_2") val rewardId2: Int = 0,
    @Column("reward_num_2") val rewardNum2: Int = 0,
    @Column("odds_2") val odds2: Int = 0,
    @Column("reward_type_3") val rewardType3: Int = 0,
    @Column("reward_id_3") val rewardId3: Int = 0,
    @Column("reward_num_3") val rewardNum3: Int = 0,
    @Column("odds_3") val odds3: Int = 0,
    @Column("reward_type_4") val rewardType4: Int = 0,
    @Column("reward_id_4") val rewardId4: Int = 0,
    @Column("reward_num_4") val rewardNum4: Int = 0,
    @Column("odds_4") val odds4: Int = 0,
    @Column("reward_type_5") val rewardType5: Int = 0,
    @Column("reward_id_5") val rewardId5: Int = 0,
    @Column("reward_num_5") val rewardNum5: Int = 0,
    @Column("odds_5") val odds5: Int = 0,
    val rewardDataList: List<RewardData> = emptyList()
) {
    val enemyRewardData: EnemyRewardData get() = this

    val rewardList: List<RewardData> by lazy {
        if (rewardDataList.isNotEmpty()) {
            rewardDataList
        } else {
            val list = mutableListOf<RewardData>()
            val types = listOf(rewardType1, rewardType2, rewardType3, rewardType4, rewardType5)
            val ids = listOf(rewardId1, rewardId2, rewardId3, rewardId4, rewardId5)
            val nums = listOf(rewardNum1, rewardNum2, rewardNum3, rewardNum4, rewardNum5)
            val oddsList = listOf(odds1, odds2, odds3, odds4, odds5)

            for (i in ids.indices) {
                if (ids[i] != 0) {
                    list.add(RewardData(types[i], ids[i], nums[i], oddsList[i]))
                }
            }
            list
        }
    }
}
