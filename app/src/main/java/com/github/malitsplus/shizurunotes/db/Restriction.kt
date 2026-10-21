package com.github.malitsplus.shizurunotes.db

class Restriction(
    @Column("restriction_group_id") val restrictionGroupId: Int,
    @Column("unit_id") val unitId: Int
)
