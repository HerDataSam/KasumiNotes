package com.github.malitsplus.shizurunotes.db

class TalentData(
    @Column("talent_id") val talentId: Int,
    @Column("talent_name") val talentName: String = ""
)
