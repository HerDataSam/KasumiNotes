package com.github.malitsplus.shizurunotes.data.action

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Property

class RatioDamageAction : ActionParameter() {

    enum class RatioType(val value: Int) {
        Unknown(0),
        MaxHP(1),
        CurrentHP(2);

        companion object {
            @JvmStatic
            fun parse(value: Int): RatioType {
                return entries.find { it.value == value } ?: Unknown
            }
        }
    }

    private var ratioType: RatioType = RatioType.Unknown

    override fun childInit() {
        ratioType = RatioType.parse(actionDetail1)
        actionValues.add(ActionValue(actionValue1, actionValue2, null))
    }

    override fun localizedDetail(level: Int, property: Property?): String {
        val targetClause = targetParameter.buildTargetClause()
        val valExpr = buildExpression(level, property)

        return when (ratioType) {
            RatioType.MaxHP -> I18N.getString(R.string.Deal_damage_equal_to_s1_of_target_max_HP_to_s2, valExpr, targetClause)
            RatioType.CurrentHP -> I18N.getString(R.string.Deal_damage_equal_to_s1_of_target_current_HP_to_s2, valExpr, targetClause)
            else -> super.localizedDetail(level, property)
        }
    }
}
