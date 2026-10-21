package com.github.malitsplus.shizurunotes.db

class LegionEffectUnit(
    @Column("legion_boss_id") val legionBossId: Int,
    @Column("unit_id") val unitId: Int,
    @Column("effect_id") val effectId: Int = 0,
    @Column("support_effect_id") val supportEffectId: Int = 0
)
