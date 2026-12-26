package com.github.malitsplus.shizurunotes.db

import com.github.malitsplus.shizurunotes.data.EnhanceRate
import com.github.malitsplus.shizurunotes.data.Equipment
import com.github.malitsplus.shizurunotes.data.EquipmentPiece
import com.github.malitsplus.shizurunotes.data.Item
import com.github.malitsplus.shizurunotes.data.Property
import com.github.malitsplus.shizurunotes.utils.Utils

class MasterEquipment {
    fun getEquipmentMap(): MutableMap<Int, Equipment> {
        val equipmentMap = mutableMapOf<Int, Equipment>()
        val rawEquipmentList = DBHelper.get().getEquipmentAll()
        val rawEquipmentEnhanceList = DBHelper.get().getEquipmentEnhance()

        val equipmentPieceMap = mutableMapOf<Int, EquipmentPiece>()
        val equipmentPieceList = DBHelper.get().getEquipmentPiece()

        equipmentPieceList?.forEach {
            equipmentPieceMap[it.id] = it
        }

        rawEquipmentList?.forEach {
            var enhanceProperty: Property = Property()
            if (rawEquipmentEnhanceList != null) {
                for (enhance in rawEquipmentEnhanceList) {
                    if (it.equipmentId == enhance.equipmentId) {
                        enhanceProperty = enhance.property
                        break
                    }
                }
            }

            equipmentMap[it.equipmentId] = Equipment(
                it.equipmentId,
                it.equipmentName,
                it.description.replace("\\n", " "),
                it.promotionLevel,
                it.craftFlg,
                it.equipmentEnhancePoint,
                it.salePrice,
                it.requireLevel,
                it.maxEquipmentEnhanceLevel,
                it.property,
                listOf(EnhanceRate(enhanceProperty)),
                it.catalog,
                it.rarity
            )
        }

        //填充装备构造树
        rawEquipmentList?.forEach { raw ->
            if (raw.craftFlg == 1) {
                val craftMap = mutableMapOf<Item, Int>()
                equipmentMap[raw.equipmentId]?.let { equipment ->
                    for (i in 1..10) {
                        val itemId = Utils.getValueFromObject(raw, "conditionEquipmentId$i") as Int
                        if (itemId != 0) {
                            when (itemId) {
                                in 101000..112999, in 10001000..10999999 -> {
                                    equipmentMap[itemId]?.let {
                                        it.upperEquipmentList.add(equipment)
                                        it.upperEquipmentList.addAll(equipment.upperEquipmentList)
                                        craftMap[it] = Utils.getValueFromObject(raw, "consumeNum$i") as Int
                                    }
                                }

                                in 113000..139999, in 11000000..12999999 -> {
                                    equipmentPieceMap[itemId]?.let { piece ->
                                        craftMap[piece] = Utils.getValueFromObject(raw, "consumeNum$i") as Int
                                    }
                                }
                            }
                        }
                    }
                    equipment.craftMap = craftMap
                }
            }
        }
        //增加一个通用的未实装装备
        equipmentMap[999999] = Equipment.getNull
        return equipmentMap
    }
}
