package com.github.malitsplus.shizurunotes.db

import com.github.malitsplus.shizurunotes.data.Chara
import com.github.malitsplus.shizurunotes.data.CharaEquipmentLink
import com.github.malitsplus.shizurunotes.data.Equipment
import com.github.malitsplus.shizurunotes.data.EquipmentPiece
import com.github.malitsplus.shizurunotes.data.GeneralItem
import com.github.malitsplus.shizurunotes.data.Item
import com.github.malitsplus.shizurunotes.data.ItemType
import com.github.malitsplus.shizurunotes.data.LevelCosts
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
     * @return highest enhance level of each rank to the materials of the next rank
     */
    fun getRankUps(equipmentId: Int): List<Pair<Int, Map<Item, Int>>> {
        return DBHelper.get().getUniqueEquipmentRankUp(equipmentId).map { it.unitLevel to getMaterials(listOf(it)) }
    }

    /***
     * Total enhance points, also for normal equipment
     */
    fun getEnhancePoints(equipment: Equipment, minLevel: Int): LevelCosts {
        val id = equipment.equipmentId
        val rows = DBHelper.get().getContentRecords(
            if (id in Equipment.uniqueEquipmentIdRange)
                "SELECT enhance_level 'level', total_point FROM unique_equipment_enhance_data WHERE equip_slot = ${id % 10}"
            else
                "SELECT equipment_enhance_level 'level', total_point FROM equipment_enhance_data WHERE promotion_level = ${equipment.promotionLevel}"
        )
        if (rows.isEmpty()) return LevelCosts(emptyMap())
        // The lowest level has no row, except unique equipment 2 where it is the cost of crafting
        return LevelCosts(mapOf(minLevel to 0L) + rows.associate { it.int("level") to it.long("total_point") })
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

    companion object {
        /*** Materials to enhance from one level to another. Rank up is needed to go beyond the highest level of a rank */
        fun remainingRankUps(rankUps: List<Pair<Int, Map<Item, Int>>>, from: Int, to: Int): Map<Item, Int> {
            val total = linkedMapOf<Int, Pair<Item, Int>>()
            rankUps.filter { (rankMax) -> rankMax in from until to }.flatMap { it.second.entries }.forEach { (item, count) ->
                total[item.itemId] = item to (total[item.itemId]?.second ?: 0) + count
            }
            return total.values.toMap()
        }
    }
}
