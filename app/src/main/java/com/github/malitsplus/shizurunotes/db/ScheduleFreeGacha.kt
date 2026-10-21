package com.github.malitsplus.shizurunotes.db

class ScheduleFreeGacha(
    val id: Int,
    @Column("campaign_id") val campaignId: Int = 0,
    @Column("freegacha_1") val freeGacha1: Int = 0,
    @Column("freegacha_10") val freeGacha10: Int = 0,
    @Column("start_time") val startTime: String = "",
    @Column("end_time") val endTime: String = "",
    @Column("stock_10_flag") val stock10Flag: Int = 0,
    @Column("relation_id") val relationId: Int = 0,
    @Column("relation_count") val relationCount: Int = 0
)
