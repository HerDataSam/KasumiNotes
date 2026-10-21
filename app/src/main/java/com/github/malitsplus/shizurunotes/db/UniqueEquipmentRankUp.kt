package com.github.malitsplus.shizurunotes.db

class UniqueEquipmentRankUp(
    @Column("equip_id") val equipId: Int,
    @Column("unique_equip_rank") val uniqueEquipRank: Int = 0,
    @Column("unit_level") val unitLevel: Int = 0,
    @Column("crafted_cost") val craftedCost: Int = 0,
    @Column("item_id_1") val itemId1: Int = 0,
    @Column("consume_num_1") val consumeNum1: Int = 0,
    @Column("item_id_2") val itemId2: Int = 0,
    @Column("consume_num_2") val consumeNum2: Int = 0,
    @Column("item_id_3") val itemId3: Int = 0,
    @Column("consume_num_3") val consumeNum3: Int = 0,
    @Column("item_id_4") val itemId4: Int = 0,
    @Column("consume_num_4") val consumeNum4: Int = 0,
    @Column("item_id_5") val itemId5: Int = 0,
    @Column("consume_num_5") val consumeNum5: Int = 0,
    @Column("item_id_6") val itemId6: Int = 0,
    @Column("consume_num_6") val consumeNum6: Int = 0,
    @Column("item_id_7") val itemId7: Int = 0,
    @Column("consume_num_7") val consumeNum7: Int = 0,
    @Column("item_id_8") val itemId8: Int = 0,
    @Column("consume_num_8") val consumeNum8: Int = 0,
    @Column("item_id_9") val itemId9: Int = 0,
    @Column("consume_num_9") val consumeNum9: Int = 0,
    @Column("item_id_10") val itemId10: Int = 0,
    @Column("consume_num_10") val consumeNum10: Int = 0
)
