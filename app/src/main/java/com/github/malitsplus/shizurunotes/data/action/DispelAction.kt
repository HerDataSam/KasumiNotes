package com.github.malitsplus.shizurunotes.data.action

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Property

class DispelAction : ActionParameter() {

    enum class DispelType(val value: Int) {
        Unknown(0),
        Buff(1),
        Debuff(2),
        StatusUp(3),
        Barrier(10);

        companion object {
            @JvmStatic
            fun parse(value: Int): DispelType {
                return entries.find { it.value == value } ?: Unknown
            }
        }
    }

    private var dispelType: DispelType = DispelType.Unknown

    override fun childInit() {
        dispelType = DispelType.parse(actionDetail1)
        actionValues.add(ActionValue(actionValue1, actionValue2, null))
    }

    private fun getDispelDescription(): String {
        return when (actionDetail1) {
            1 -> I18N.getString(R.string.buffs)
            2 -> I18N.getString(R.string.debuffs)
            3 -> I18N.getString(R.string.status_up_buffs)
            10 -> I18N.getString(R.string.barrier_action_description)
            11, 13, 17 -> I18N.getString(R.string.physical) + " " + I18N.getString(R.string.barrier_action_description)
            12, 14, 18 -> I18N.getString(R.string.magical) + " " + I18N.getString(R.string.barrier_action_description)
            else -> I18N.getString(R.string.buffs)
        }
    }

    override fun localizedDetail(level: Int, property: Property?): String {
        val targetClause = targetParameter.buildTargetClause()
        val valExpr = buildExpression(level, property)

        return I18N.getString(R.string.Clear_all_s1_on_s2_with_chance_s3, getDispelDescription(), targetClause, valExpr)
    }
}
