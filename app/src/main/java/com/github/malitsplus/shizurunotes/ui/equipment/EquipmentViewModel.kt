package com.github.malitsplus.shizurunotes.ui.equipment

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Equipment
import com.github.malitsplus.shizurunotes.data.Item
import com.github.malitsplus.shizurunotes.db.MasterUniqueEquipment
import com.github.malitsplus.shizurunotes.ui.base.CharaIconUrlVT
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
import com.google.android.material.slider.Slider

class EquipmentViewModel(
    val sharedEquipment: SharedViewModelEquipment
) : ViewModel() {
    val equipment = sharedEquipment.selectedEquipment ?: Equipment.getNull

    val viewList = mutableListOf<ViewType<*>>()
        get() {
            field.clear()
            field.add(EquipmentBasicVT(equipment))
            field.addAll(getPropertyViewType(equipment.maxEnhanceLevel))
            field.add(EquipmentLevelVT(equipment))
            field.add(TextTagVT(I18N.getString(R.string.text_equipment_craft_requirement)))
            equipment.getLeafCraftMap().forEach {
                field.add(EquipmentCraftVT(it))
            }
            if (equipment.equipmentId in Equipment.uniqueEquipmentIdRange) {
                val materials = MasterUniqueEquipment().getRankUpMaterials(equipment.equipmentId)
                if (materials.isNotEmpty())
                    field.add(TextTagVT(I18N.getString(R.string.text_unique_equipment_rank_up)))
                materials.forEach { field.add(EquipmentCraftVT(it)) }
                field.add(TextTagVT(I18N.getString(R.string.text_equipment_chara_equipment_link)))
                equipment.charaEquipmentLink.forEach { field.add(CharaIconUrlVT(it.iconUrl)) }
                return field
            }
            if (equipment.upperEquipmentList.size > 0) {
                field.add(TextTagVT(I18N.getString(R.string.text_equipment_craft_upper)))
                equipment.upperEquipmentList.forEach {
                    field.add(EquipmentVT(it))
                }
            }
            field.add(
                TextTagExtVT(
                    Pair(
                        I18N.getString(R.string.text_equipment_chara_equipment_link),
                        I18N.getString(R.string.d_chara, equipment.charaEquipmentLink.size)
                    )
                )
            )
            equipment.sortCharaEquipmentLink()
            equipment.charaEquipmentLink.forEach {
                field.add(EquipmentCharaLinkVT(it))
            }
            return field
        }

    val selectedLevel = MutableLiveData(equipment.maxEnhanceLevel)

    val onSliderChangeListener = Slider.OnChangeListener { _, value, _ ->
        selectedLevel.value = value.toInt()
    }

    fun getPropertyViewType(level: Int = 0): List<ViewType<*>> {
        val list = mutableListOf<ViewType<*>>()
        equipment.getEnhancedProperty(level).nonZeroPropertiesMap.forEach {
            list.add(PropertyVT(it))
        }
        return list
    }
}

interface OnEquipmentActionListener<T> : OnItemActionListener {
    fun onItemClickedListener(item: Item)
    fun onEquipmentClickedListener(equipment: Equipment)
    val onSliderActionListener: Slider.OnChangeListener
}