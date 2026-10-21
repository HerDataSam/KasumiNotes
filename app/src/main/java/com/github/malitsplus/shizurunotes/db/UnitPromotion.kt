package com.github.malitsplus.shizurunotes.db

class UnitPromotion(
    @Column("unit_id") val unitId: Int,
    @Column("promotion_level") val promotionLevel: Int = 0,
    @Column("equip_slot_1") val equipSlot1: Int = 0,
    @Column("equip_slot_2") val equipSlot2: Int = 0,
    @Column("equip_slot_3") val equipSlot3: Int = 0,
    @Column("equip_slot_4") val equipSlot4: Int = 0,
    @Column("equip_slot_5") val equipSlot5: Int = 0,
    @Column("equip_slot_6") val equipSlot6: Int = 0
) {
    val charaSlots: List<Int>
        get() = listOf(equipSlot1, equipSlot2, equipSlot3, equipSlot4, equipSlot5, equipSlot6)
}
