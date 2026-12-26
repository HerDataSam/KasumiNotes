package com.github.malitsplus.shizurunotes.db

import com.github.malitsplus.shizurunotes.data.Chara
import com.github.malitsplus.shizurunotes.data.CharaEquipmentLink
import com.github.malitsplus.shizurunotes.data.Equipment
import com.github.malitsplus.shizurunotes.data.EquipmentPiece
import com.github.malitsplus.shizurunotes.data.GeneralItem
import com.github.malitsplus.shizurunotes.data.Item
import com.github.malitsplus.shizurunotes.data.ItemType
import com.github.malitsplus.shizurunotes.utils.Utils

class MasterUniqueEquipment {
    fun getCharaUniqueEquipment(chara: Chara): List<Equipment> {
        return DBHelper.get().getUniqueEquipment(chara.unitId)?.map {
            it.getCharaUniqueEquipment(chara).apply {
                craftMap = getMaterials(listOf(it))
                charaEquipmentLink.add(CharaEquipmentLink(chara.unitId, chara.prefabId, chara.searchAreaWidth, 0))
            }
        } ?: listOf(Equipment.getNull)
    }

    /***
     * All materials needed from rank 1 to the highest rank
     */
    fun getRankUpMaterials(equipmentId: Int): Map<Item, Int> {
        return getMaterials(DBHelper.get().getUniqueEquipmentRankUp(equipmentId))
    }

    private fun getMaterials(rows: List<Any>): Map<Item, Int> {
        val numbers = mutableMapOf<Int, Int>()
        rows.forEach { row ->
            for (i in 1..10) {
                val itemId = Utils.getValueFromObject(row, "itemId$i") as Int
                numbers[itemId] = (numbers[itemId] ?: 0) + Utils.getValueFromObject(row, "consumeNum$i") as Int
            }
        }
        return numbers.mapNotNull { (itemId, number) -> getItem(itemId)?.let { it to number } }.toMap()
    }

    private fun getItem(itemId: Int): Item? {
        return when (itemId) {
            in 140000..140001 -> DBHelper.get().getEquipmentPiece(itemId)?.let { piece ->
                EquipmentPiece(piece.id, piece.name, piece.description, piece.id / 10 * 10)
            }

            in 25000..39999 -> DBHelper.get().getItemData(itemId)?.let { item ->
                GeneralItem(item.itemId, item.itemName, ItemType.GENERAL_ITEM, item.description, item.itemId)
            }

            else -> null
        }
    }
}
