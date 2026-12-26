package com.github.malitsplus.shizurunotes.ui.equipment

import androidx.lifecycle.ViewModel
import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Equipment
import com.github.malitsplus.shizurunotes.data.Item
import com.github.malitsplus.shizurunotes.data.LevelCosts
import com.github.malitsplus.shizurunotes.db.MasterUniqueEquipment
import com.github.malitsplus.shizurunotes.ui.base.CharaIconUrlVT
import com.github.malitsplus.shizurunotes.ui.base.DescriptionVT
import com.github.malitsplus.shizurunotes.ui.base.EquipmentBasicVT
import com.github.malitsplus.shizurunotes.ui.base.EquipmentCharaLinkVT
import com.github.malitsplus.shizurunotes.ui.base.EquipmentCraftVT
import com.github.malitsplus.shizurunotes.ui.base.EquipmentLevelVT
import com.github.malitsplus.shizurunotes.ui.base.EquipmentVT
import com.github.malitsplus.shizurunotes.ui.base.OnItemActionListener
import com.github.malitsplus.shizurunotes.ui.base.PropertyVT
import com.github.malitsplus.shizurunotes.ui.base.TextTagExtVT
import com.github.malitsplus.shizurunotes.ui.base.TextTagVT
import com.github.malitsplus.shizurunotes.ui.base.ViewType
import com.github.malitsplus.shizurunotes.ui.shared.SharedViewModelEquipment
import java.util.Locale

class EquipmentViewModel(
    val sharedEquipment: SharedViewModelEquipment
) : ViewModel() {
    val equipment = sharedEquipment.selectedEquipment ?: Equipment.getNull
    var level = equipment.maxEnhanceLevel

    private val isUnique = equipment.equipmentId in Equipment.uniqueEquipmentIdRange
    private val isUnique1 = isUnique && equipment.equipmentId % 10 == 1
    private val minLevel = if (isUnique1) 1 else 0
    private val points by lazy { MasterUniqueEquipment().getEnhancePoints(equipment, minLevel) }
    private val rankUps by lazy { if (isUnique1) MasterUniqueEquipment().getRankUps(equipment.equipmentId) else emptyList() }

    /** Everything on screen for the selected level */
    fun getViewList(): List<ViewType<*>> {
        val list = mutableListOf<ViewType<*>>(EquipmentBasicVT(equipment))
        equipment.getEnhancedProperty(level).nonZeroPropertiesMap.forEach { list.add(PropertyVT(it)) }
        if (equipment.maxEnhanceLevel > minLevel) {
            list.add(EquipmentLevelVT(Triple(minLevel, equipment.maxEnhanceLevel, level)))
            val start = LevelCosts.start(level, minLevel, equipment.maxEnhanceLevel)
            val point = points.remaining(level, equipment.maxEnhanceLevel)
            if (point > 0) {
                list.add(DescriptionVT(I18N.getString(R.string.level_cost_point, start, equipment.maxEnhanceLevel, "%,d".format(Locale.US, point))))
            }
            val materials = MasterUniqueEquipment.remainingRankUps(rankUps, start, equipment.maxEnhanceLevel)
            if (materials.isNotEmpty()) list.add(TextTagVT(I18N.getString(R.string.text_unique_equipment_rank_up)))
            materials.forEach { list.add(EquipmentCraftVT(it)) }
        }
        val craftMaterials = equipment.getLeafCraftMap()
        if (craftMaterials.isNotEmpty()) list.add(TextTagVT(I18N.getString(R.string.text_equipment_craft_requirement)))
        craftMaterials.forEach { list.add(EquipmentCraftVT(it)) }
        if (isUnique) {
            list.add(TextTagVT(I18N.getString(R.string.text_equipment_chara_equipment_link)))
            equipment.charaEquipmentLink.forEach { list.add(CharaIconUrlVT(it.iconUrl)) }
            return list
        }
        if (equipment.upperEquipmentList.isNotEmpty()) {
            list.add(TextTagVT(I18N.getString(R.string.text_equipment_craft_upper)))
            equipment.upperEquipmentList.forEach { list.add(EquipmentVT(it)) }
        }
        list.add(
            TextTagExtVT(
                Pair(
                    I18N.getString(R.string.text_equipment_chara_equipment_link),
                    I18N.getString(R.string.d_chara, equipment.charaEquipmentLink.size)
                )
            )
        )
        equipment.sortCharaEquipmentLink()
        equipment.charaEquipmentLink.forEach { list.add(EquipmentCharaLinkVT(it)) }
        return list
    }
}

interface OnEquipmentActionListener<T> : OnItemActionListener {
    fun onItemClickedListener(item: Item)
    fun onEquipmentClickedListener(equipment: Equipment)
    fun onLevelChanged(level: Int)
}
