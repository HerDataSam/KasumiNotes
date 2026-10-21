package com.github.malitsplus.shizurunotes.db

class HatsuneBoss(
    @Column("event_id") val eventId: Int,
    @Column("boss_id") val bossId: Int,
    @Column("area_id") val areaId: Int,
    val difficulty: Int,
    @Column("quest_name") val questName: String,
    @Column("wave_group_id_1") val waveGroupId1: Int
)
