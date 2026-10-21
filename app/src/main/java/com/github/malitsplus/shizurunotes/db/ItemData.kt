package com.github.malitsplus.shizurunotes.db

class ItemData(
    @Column("item_id") val itemId: Int,
    @Column("item_name") val itemName: String = "",
    val description: String = "",
    @Column("promotion_level") val promotionLevel: Int = 0,
    @Column("item_type") val itemType: Int = 0,
    val value: Int = 0,
    val price: Int = 0,
    @Column("limit_num") val limitNum: Int = 0,
    @Column("start_time") val startTime: Int = 0,
    @Column("end_time") val endTime: Int = 0
)
