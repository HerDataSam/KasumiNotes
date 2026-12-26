package com.github.malitsplus.shizurunotes.db

class SevenBoss(
    @Column("quest_id") val questId: Int,
    @Column("quest_name") val questName: String,
    val mode: Int,
    @Column("wave_group_id") val waveGroupId: Int
)
