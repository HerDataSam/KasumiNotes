package com.github.malitsplus.shizurunotes.db

import com.github.malitsplus.shizurunotes.data.ExEquipment

class MasterExEquipment {
    fun getAll(): List<ExEquipment> {
        return DBHelper.get().getExEquipmentAll().map { it.exEquipment }
    }

    fun getByCategory(category: Int, clanBattle: Boolean): List<ExEquipment> {
        return getAll().filter { it.category == category && it.isClanBattle == clanBattle }
    }

    fun getSlotCategories(unitId: Int): List<Int> {
        return DBHelper.get().getUnitExEquipmentSlot(unitId)?.let { slot ->
            listOf(slot.slotCategory1, slot.slotCategory2, slot.slotCategory3).filter { it != 0 }
        } ?: emptyList()
    }
}
