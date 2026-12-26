package com.github.malitsplus.shizurunotes.ui.equipment

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Chara
import com.github.malitsplus.shizurunotes.data.ExEquipment
import com.github.malitsplus.shizurunotes.data.ExLoadout
import com.github.malitsplus.shizurunotes.db.DBHelper
import com.github.malitsplus.shizurunotes.ui.base.CharaIconVT
import com.github.malitsplus.shizurunotes.ui.base.DescriptionVT
import com.github.malitsplus.shizurunotes.ui.base.ExEquipmentVT
import com.github.malitsplus.shizurunotes.ui.base.TextTagExtVT
import com.github.malitsplus.shizurunotes.ui.base.TextTagVT
import com.github.malitsplus.shizurunotes.ui.base.ViewType
import kotlin.concurrent.thread

class ExEquipmentViewModel : ViewModel() {
    val viewList = MutableLiveData<List<ViewType<*>>>()

    fun load(item: ExEquipment, charas: List<Chara>) {
        if (viewList.value != null) return
        // Passive skills and enhance costs read the database
        thread { viewList.postValue(getViewList(item, charas)) }
    }

    private fun getViewList(item: ExEquipment, charas: List<Chara>): List<ViewType<*>> {
        val list = mutableListOf<ViewType<*>>(ExEquipmentVT(item), DescriptionVT(item.description))
        fun section(title: Int, lines: List<String>) {
            if (lines.isEmpty()) return
            list.add(TextTagVT(I18N.getString(title)))
            lines.forEach { list.add(DescriptionVT(it)) }
        }
        section(R.string.ex_equipment_default_stat, listOf(item.defaultStatText))
        section(R.string.ex_equipment_max_stat, listOf(item.statText))
        section(R.string.ex_equipment_sub_status, item.subStatuses.map { sub ->
            "${sub.key.description()} ${sub.values.joinToString(" / ") { ExLoadout.valueText(sub.key, it).removePrefix(sub.key.description()).trim() }}"
        })
        section(R.string.ex_equipment_passive_skill, item.passiveSkills.map { "${it.skillName}\n${it.description}" })
        section(R.string.ex_equipment_enhance_cost, getCosts(item.rarity))

        val owners = charas.filter { chara -> chara.exCandidates.any { item in it } }
        list.add(TextTagExtVT(Pair(I18N.getString(R.string.text_equipment_chara_equipment_link), I18N.getString(R.string.d_chara, owners.size))))
        owners.forEach { list.add(CharaIconVT(it)) }
        return list
    }

    // ponytail: the unit of needed_mana isn't confirmed yet, not shown
    private fun getCosts(rarity: Int): List<String> {
        if (rarity >= 5) return emptyList()
        val rankUps = DBHelper.get().getExEquipmentRankUps(rarity).associateBy { it.rankUpLevel }
        return DBHelper.get().getExEquipmentEnhances(rarity).groupBy { it.rankUpLevel }.flatMap { (rankUp, levels) ->
            listOfNotNull(rankUps[rankUp]?.let { I18N.getString(R.string.ex_equipment_rank_up_cost, rankUp, it.consumeGold) }) +
                    levels.map { I18N.getString(R.string.ex_equipment_level_cost, it.enhanceLevel, it.neededPoint) }
        }
    }
}
