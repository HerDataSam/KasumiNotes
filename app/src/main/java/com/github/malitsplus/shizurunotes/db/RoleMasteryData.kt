package com.github.malitsplus.shizurunotes.db

class RoleMasteryData(
    @Column("unit_role_id") val unitRoleId: Int,
    @Column("mastery_id") val masteryId: Int,
    @Column("slot_level") val slotLevel: Int,
    @Column("enhance_level") val enhanceLevel: Int,
    @Column("role_param_type_1") val roleParamType1: Int,
    @Column("enhance_value_1") val enhanceValue1: Int,
    @Column("role_param_type_2") val roleParamType2: Int = 0,
    @Column("enhance_value_2") val enhanceValue2: Int = 0
)
