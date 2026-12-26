package com.github.malitsplus.shizurunotes.ui.equipment

import androidx.annotation.StringRes
import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Chara
import com.github.malitsplus.shizurunotes.data.Equipment
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.github.malitsplus.shizurunotes.data.ExEquipment

/***
 * Sort order of the equipment screens, kept after the process was killed
 */
class EquipmentTabViewModel(state: SavedStateHandle) : ViewModel() {
    val uniqueOrder = state.getLiveData("uniqueOrder", UniqueOrder.DEFAULT)
    val exOrder = state.getLiveData("exOrder", ExOrder.CATEGORY)
    val exClanBattleOnly = state.getLiveData("exClanBattleOnly", false)
}

enum class UniqueOrder(@StringRes val label: Int) {
    DEFAULT(R.string.equipment_order_default),
    NAME(R.string.ui_chip_sort_name),
    POSITION(R.string.equipment_order_position);

    /***
     * @return header -> characters, "" = no header
     */
    fun sections(charas: List<Chara>): Map<String, List<Chara>> = when (this) {
        DEFAULT -> charas.sortedByDescending { it.unitId }.partition { it.uniqueEquipment2 != Equipment.getNull }.let { (two, one) ->
            mapOf(I18N.getString(R.string.unique_equipment_2) to two, I18N.getString(R.string.unique_equipment_1) to one).filterValues { it.isNotEmpty() }
        }
        NAME -> mapOf("" to charas.sortedBy { it.unitName })
        POSITION -> charas.sortedWith(compareBy<Chara> { it.searchAreaWidth }.thenByDescending { it.unitId }).groupBy { it.positionString }
    }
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
