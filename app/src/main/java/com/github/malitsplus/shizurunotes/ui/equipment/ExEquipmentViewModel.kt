package com.github.malitsplus.shizurunotes.ui.equipment

import com.github.malitsplus.shizurunotes.data.Format
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Chara
import com.github.malitsplus.shizurunotes.data.ExEquipment
import com.github.malitsplus.shizurunotes.data.ExEnhanceCosts
import com.github.malitsplus.shizurunotes.data.ExSubStatus
import com.github.malitsplus.shizurunotes.data.LevelCosts
import com.github.malitsplus.shizurunotes.data.Stepper
import com.github.malitsplus.shizurunotes.db.DBHelper
import com.github.malitsplus.shizurunotes.ui.base.CharaIconVT
import com.github.malitsplus.shizurunotes.ui.base.DescriptionVT
import com.github.malitsplus.shizurunotes.ui.base.ExEquipmentVT
import com.github.malitsplus.shizurunotes.ui.base.StepperVT
import com.github.malitsplus.shizurunotes.ui.base.TextTagExtVT
import com.github.malitsplus.shizurunotes.ui.base.TextTagVT
import com.github.malitsplus.shizurunotes.ui.base.ViewType
import kotlin.concurrent.thread

class ExEquipmentViewModel : ViewModel() {
    val viewList = MutableLiveData<List<ViewType<*>>>()

    val steps: IntArray
        get() = viewList.value.orEmpty().filterIsInstance<StepperVT>().map { it.data.selected }.toIntArray()

    /** @param steps saved steps */
    fun load(item: ExEquipment, charas: List<Chara>, steps: IntArray?) {
        if (viewList.value != null) return
        // Passive skills and enhance costs read the database
        thread {
            val list = getViewList(item, charas)
            list.filterIsInstance<StepperVT>().forEachIndexed { index, stepper ->
                steps?.getOrNull(index)?.takeIf { it in stepper.data.labels.indices }?.let { stepper.data.selected = it }
            }
            viewList.postValue(list)
        }
    }

    private fun getViewList(item: ExEquipment, charas: List<Chara>): List<ViewType<*>> {
        val list = mutableListOf<ViewType<*>>(ExEquipmentVT(item), DescriptionVT(item.description))
        fun section(title: Int, lines: List<String>) {
            if (lines.isEmpty()) return
            list.add(TextTagVT(I18N.getString(title)))
            lines.forEach { list.add(DescriptionVT(it)) }
        }
        if (item.rarity < 5 && item.maxLevel > 0) {
            list.add(StepperVT(getEnhanceStepper(item)))
        } else {
            section(R.string.ex_equipment_default_stat, listOf(item.defaultStatText))
        }
        if (item.subStatuses.isNotEmpty()) {
            list.add(StepperVT(Stepper(I18N.getString(R.string.ex_equipment_sub_status), ExSubStatus.GRADES, { index ->
                item.subStatuses.joinToString("\n") { it.getText(index + 1) }
            })))
        }
        section(R.string.ex_equipment_passive_skill, item.passiveSkills.map { "${it.skillName}\n${it.description}" })

        val owners = charas.filter { chara -> chara.exCandidates.any { item in it } }
        list.add(TextTagExtVT(Pair(I18N.getString(R.string.text_equipment_chara_equipment_link), I18N.getString(R.string.d_chara, owners.size))))
        owners.forEach { list.add(CharaIconVT(it)) }
        return list
    }

    private fun getEnhanceStepper(item: ExEquipment): Stepper {
        val costs = ExEnhanceCosts(
            DBHelper.get().getExEquipmentEnhances(item.rarity), DBHelper.get().getExEquipmentRankUps(item.rarity)
        )
        return Stepper(
            I18N.getString(R.string.ex_equipment_level),
            (0..item.maxLevel).map { it.toString() },
            { level -> item.getStatText(listOf(level)) },
            { level ->
                val max = item.maxLevel
                val enhanceMana = costs.enhanceMana.remaining(level, max)
                val rankUpMana = costs.rankUpMana.remaining(level, max)
                listOfNotNull(
                    I18N.getString(R.string.level_cost_point, LevelCosts.start(level, 0, max), max, format(costs.points.remaining(level, max))),
                    costs.rankUps.remaining(level, max).takeIf { it > 0 }?.let { I18N.getString(R.string.level_cost_rank_up_d, it) },
                    I18N.getString(R.string.level_cost_mana, format(enhanceMana + rankUpMana)),
                    if (rankUpMana > 0) I18N.getString(R.string.level_cost_mana_split, format(enhanceMana), format(rankUpMana)) else null
                ).joinToString("\n")
            }
        )
    }

    private fun format(value: Long) = Format.number(value)
}
