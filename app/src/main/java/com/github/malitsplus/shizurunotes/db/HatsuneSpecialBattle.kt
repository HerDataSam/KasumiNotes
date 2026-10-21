package com.github.malitsplus.shizurunotes.db

class HatsuneSpecialBattle(
    @Column("event_id") val eventId: Int,
    val mode: Int,
    @Column("recommended_level") val recommendedLevel: Int,
    @Column("wave_group_id") val waveGroupId: Int
)
