package com.github.malitsplus.shizurunotes.db

import com.github.malitsplus.shizurunotes.data.Chara
import com.github.malitsplus.shizurunotes.data.GeneralItem
import com.github.malitsplus.shizurunotes.data.ItemType
import com.github.malitsplus.shizurunotes.data.Rarity6Status

class MasterUnlockRarity6 {
    fun getCharaUnlockRarity6(chara: Chara): List<Rarity6Status> {
        val rarity6StatusList = mutableListOf<Rarity6Status>()
        var countItem = 0
        DBHelper.get().getUnlockRarity6(chara.unitId)?.forEach {
            if (it.unlockFlag == 1) { // unlocked
                DBHelper.get().getItemData(it.materialId)?.let { item ->
                    rarity6StatusList.add(
                        Rarity6Status(
                            GeneralItem(
                                item.itemId,
                                item.itemName,
                                ItemType.GENERAL_ITEM,
                                item.description,
                                item.itemId
                            ),
                            countItem + it.materialCount,
                            it.property
                        )
                    )
                }
                countItem = 0
            } else {
                countItem += it.materialCount
            }
        }
        return rarity6StatusList
    }
}
