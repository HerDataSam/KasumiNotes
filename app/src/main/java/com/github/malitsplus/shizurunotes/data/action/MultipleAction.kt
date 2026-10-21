package com.github.malitsplus.shizurunotes.data.action

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Property
import java.math.RoundingMode

class MultipleAction : ActionParameter() {

    override fun childInit() {
        actionValues.add(ActionValue(actionValue2, actionValue3, null))
    }

    override fun localizedDetail(level: Int, property: Property?): String {
        val expressionString = buildExpression(level, null, RoundingMode.UNNECESSARY, property, false, false, false, ClassModifier.unknown, true)
        return when (actionValue1.value.toInt()) {
            0 -> I18N.getString(
                R.string.Modifier_multiple_s1_HP_max_HP_to_value_d2_of_effect_d3,
                expressionString, actionDetail2, actionDetail1 % 10
            )
            1 -> I18N.getString(
                R.string.Modifier_multiple_s1_lost_HP_max_HP_to_value_d2_of_effect_d3,
                expressionString, actionDetail2, actionDetail1 % 10
            )
            2 -> I18N.getString(
                R.string.Modifier_multiple_s1_count_of_defeated_enemies_to_value_d2_of_effect_d3,
                expressionString, actionDetail2, actionDetail1 % 10
            )
            4 -> I18N.getString(
                R.string.Multiplies_parameter_d2_of_action_d3_by_s1_x_Number_of_allies,
                buildExpression(level, null, RoundingMode.UNNECESSARY, property, false, false, true, ClassModifier.unknown, true),
                actionDetail2, actionDetail1 % 10
            )
            15 -> I18N.getString(
                R.string.Modifier_add_s1_target_hp_to_value_d2_of_effect_d3,
                expressionString, actionDetail2, actionDetail1 % 10, targetParameter.buildTargetClause()
            )
            16 -> I18N.getString(
                R.string.Modifier_add_s1_consumed_tp_to_value_d2_of_effect_d3,
                expressionString, actionDetail2, actionDetail1 % 10, targetParameter.buildTargetClause()
            )
            in 200..299 -> I18N.getString(
                R.string.Modifier_multiple_s1_stacks_of_mark_ID_d2_to_value_d3_of_effect_d4,
                expressionString, actionValue1.value.toInt() % 200, actionDetail2, actionDetail1 % 10
            )
            else -> super.localizedDetail(level, property)
        }
    }
}
