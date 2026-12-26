package com.github.malitsplus.shizurunotes.ui.equipment

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.github.malitsplus.shizurunotes.data.ExEquipment

/***
 * Sort order of the equipment screens, kept after the process was killed
 */
class EquipmentTabViewModel(state: SavedStateHandle) : ViewModel() {
    val uniqueByName = state.getLiveData("uniqueByName", false)
    val exOrder = state.getLiveData("exOrder", ExOrder.CATEGORY)
    val exClanBattleOnly = state.getLiveData("exClanBattleOnly", false)
}

enum class ExOrder {
    CATEGORY,
    RARITY,
    TALENT;

    /***
     * @return category, rarity or talent (0 = no talent) -> EX equipment
     */
    fun sections(items: List<ExEquipment>, clanBattleOnly: Boolean): Map<Int, List<ExEquipment>> {
        val byRarity = compareByDescending<ExEquipment> { it.rarity }.thenBy { it.category }.thenBy { it.exEquipmentId }
        val list = items.filter { it.isClanBattle || !clanBattleOnly }
        return when (this) {
            CATEGORY -> list.sortedWith(compareBy<ExEquipment> { it.category }.then(byRarity)).groupBy { it.category }
            RARITY -> list.sortedWith(byRarity).groupBy { it.rarity }
            TALENT -> list.sortedWith(compareBy<ExEquipment> { it.talentId == 0 }.thenBy { it.talentId }.then(byRarity)).groupBy { it.talentId }
        }
    }
}
