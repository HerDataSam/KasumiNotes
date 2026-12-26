package com.github.malitsplus.shizurunotes.db

import com.github.malitsplus.shizurunotes.data.ExEquipment

class MasterExEquipment {
    fun getAll(): List<ExEquipment> {
        val maxLevels = DBHelper.get().getExEquipmentMaxLevels().associate { it.rarity to it.maxLevel }
        val subStatuses = DBHelper.get().getExEquipmentSubStatuses().groupBy({ it.exEquipmentId }, { it.subStatus })
        return DBHelper.get().getExEquipmentAll().map {
            it.getExEquipment(maxLevels[it.rarity] ?: 0, subStatuses[it.exEquipmentId].orEmpty())
        }
    }

    fun getByCategory(category: Int, clanBattle: Boolean): List<ExEquipment> {
        return getAll().filter { it.category == category && it.isClanBattle == clanBattle }
    }

    /***
     * unitId -> categories of the 3 slots
     */
    fun getSlotCategories(): Map<Int, List<Int>> {
        return DBHelper.get().getUnitExEquipmentSlots().associate {
            it.unitId to listOf(it.slotCategory1, it.slotCategory2, it.slotCategory3)
        }
    }
}
