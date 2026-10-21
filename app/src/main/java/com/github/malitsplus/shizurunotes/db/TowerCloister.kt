package com.github.malitsplus.shizurunotes.db

class TowerCloister(
    @Column("tower_cloister_quest_id") val towerCloisterQuestId: Int,
    @Column("daily_limit") val dailyLimit: Int = 0,
    @Column("limit_time") val limitTime: Int = 0,
    @Column("recovery_hp_rate") val recoveryHpRate: Int = 0,
    @Column("recovery_tp_rate") val recoveryTpRate: Int = 0,
    @Column("start_tp_rate") val startTpRate: Int = 0,
    @Column("fix_reward_group_id") val fixRewardGroupId: Int = 0,
    @Column("drop_reward_group_id") val dropRewardGroupId: Int = 0,
    @Column("background_1") val background1: Int = 0,
    @Column("wave_group_id_1") val waveGroupId1: Int = 0,
    @Column("background_2") val background2: Int = 0,
    @Column("wave_group_id_2") val waveGroupId2: Int = 0,
    @Column("background_3") val background3: Int = 0,
    @Column("wave_group_id_3") val waveGroupId3: Int = 0,
    @Column("wave_bgm") val waveBgm: String = "",
    @Column("reward_image_1") val rewardImage1: Int = 0,
    @Column("reward_image_2") val rewardImage2: Int = 0,
    @Column("reward_image_3") val rewardImage3: Int = 0,
    @Column("reward_image_4") val rewardImage4: Int = 0,
    @Column("reward_image_5") val rewardImage5: Int = 0,
    val background: Int = 0,
    @Column("bg_position") val bgPosition: Int = 0,
) {
    val waveGroupId: List<Int>
        get() = listOf(waveGroupId1, waveGroupId2, waveGroupId3)
}
