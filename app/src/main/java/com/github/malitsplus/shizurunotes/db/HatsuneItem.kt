package com.github.malitsplus.shizurunotes.db

import com.github.malitsplus.shizurunotes.data.GeneralItem
import com.github.malitsplus.shizurunotes.data.Item
import com.github.malitsplus.shizurunotes.data.ItemType

class HatsuneItem(
    @Column("event_id") val eventId: Int,
    @Column("boss_ticket_id") val bossTicketId: Int = 0,
    @Column("gacha_ticket_id") val gachaTicketId: Int = 0,
    @Column("unit_material_id_1") val unitMaterialId1: Int = 0,
    @Column("unit_material_id_2") val unitMaterialId2: Int = 0,
    @Column("unit_material_id_3") val unitMaterialId3: Int = 0,
    @Column("unit_material_id_4") val unitMaterialId4: Int = 0,
    @Column("unit_material_id_5") val unitMaterialId5: Int = 0,
    @Column("unit_material_id_6") val unitMaterialId6: Int = 0,
    @Column("unit_material_id_7") val unitMaterialId7: Int = 0,
    @Column("unit_material_id_8") val unitMaterialId8: Int = 0,
    @Column("unit_material_id_9") val unitMaterialId9: Int = 0,
    @Column("unit_material_id_10") val unitMaterialId10: Int = 0,
) {
    fun unitMaterials(): List<Item> {
        val materials = mutableListOf<Item>()
        val ids = listOf(
            unitMaterialId1, unitMaterialId2, unitMaterialId3, unitMaterialId4, unitMaterialId5,
            unitMaterialId6, unitMaterialId7, unitMaterialId8, unitMaterialId9, unitMaterialId10
        )
        for (itemId in ids) {
            if (itemId != 0) {
                DBHelper.get().getItemData(itemId)?.let { rawItem ->
                    materials.add(
                        GeneralItem(
                            rawItem.itemId,
                            rawItem.itemName,
                            ItemType.GENERAL_ITEM,
                            rawItem.description,
                            rawItem.itemId,
                            99
                        )
                    )
                }
            }
        }
        return materials
    }
}
