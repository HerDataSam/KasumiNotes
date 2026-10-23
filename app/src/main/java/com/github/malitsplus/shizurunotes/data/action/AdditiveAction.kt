package com.github.malitsplus.shizurunotes.data.action

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Property
import com.github.malitsplus.shizurunotes.data.PropertyKey
import com.github.malitsplus.shizurunotes.utils.Utils
import java.math.RoundingMode
import java.util.ArrayList

class AdditiveAction : ActionParameter() {

    protected var keyType: PropertyKey = PropertyKey.unknown
    protected var limitValues: MutableList<ActionValue> = ArrayList()

    override fun childInit() {
        actionValues.add(ActionValue(actionValue2, actionValue3, null))
        limitValues.add(ActionValue(actionValue4, actionValue5, null))
        keyType = when (actionValue1.value.toInt()) {
            7 -> PropertyKey.atk
            8 -> PropertyKey.magicStr
            9 -> PropertyKey.def
            10 -> PropertyKey.magicDef
            else -> PropertyKey.unknown
        }
    }

    override fun localizedDetail(level: Int, property: Property?): String {
        var result = super.localizedDetail(level, property)
        val value1Int = actionValue1.value.toInt()
        val expressionString = buildExpression(level, null, RoundingMode.UNNECESSARY, property, false, false, false, ClassModifier.Unknown, true)

        when (value1Int) {
            0 -> result = I18N.getString(
                R.string.Modifier_add_s1_HP_to_value_d2_of_effect_d3,
                expressionString,
                actionDetail2, actionDetail1 % 10
            )
            1 -> result = I18N.getString(
                R.string.Modifier_add_s1_lost_HP_to_value_d2_of_effect_d3,
                expressionString,
                actionDetail2, actionDetail1 % 10
            )
            2 -> {
                var s1 = expressionString
                try {
                    s1 = Utils.roundIfNeed(2.0 * s1.toDouble())
                } catch (e: Exception) {
                    s1 = "2 * $s1"
                }
                result = I18N.getString(
                    R.string.Modifier_add_s1_count_of_defeated_enemies_to_value_d2_of_effect_d3,
                    s1, actionDetail2, actionDetail1 % 10
                )
            }
            4 -> result = I18N.getString(
                R.string.Modifier_add_s1_count_of_s2_to_value_d3_of_effect_d4,
                expressionString,
                targetParameter.buildTargetClause(), actionDetail2, actionDetail1 % 10
            )
            5 -> result = I18N.getString(
                R.string.Modifier_add_s1_count_of_damaged_to_value_d2_of_effect_d3,
                expressionString,
                actionDetail2, actionDetail1 % 10
            )
            6 -> result = I18N.getString(
                R.string.Modifier_add_s1_total_damage_to_value_d2_of_effect_d3,
                expressionString,
                actionDetail2, actionDetail1 % 10
            )
            12 -> result = I18N.getString(
                R.string.Modifier_add_s1_count_of_s2_behind_self_to_value_d3_of_effect_d4,
                expressionString,
                targetParameter.buildTargetClause(), actionDetail2, actionDetail1 % 10
            )
            13 -> result = I18N.getString(
                R.string.Modifier_add_s1_lost_hp_total_hp_of_s2_behind_self_to_value_d3_of_effect_d4,
                expressionString,
                targetParameter.buildTargetClause(), actionDetail2, actionDetail1 % 10
            )
            15 -> result = I18N.getString(
                R.string.Modifier_add_s1_target_hp_to_value_d2_of_effect_d3,
                expressionString,
                actionDetail2, actionDetail1 % 10, targetParameter.buildTargetClause()
            )
            16 -> result = I18N.getString(
                R.string.Modifier_add_s1_consumed_tp_to_value_d2_of_effect_d3,
                expressionString,
                actionDetail2, actionDetail1 % 10, targetParameter.buildTargetClause()
            )
            102 -> result = I18N.getString(
                R.string.Modifier_add_s1_count_of_omemes_value_d2_of_effect_d3,
                expressionString,
                actionDetail2, actionDetail1 % 10
            )
            else -> {
                if (actionValue1.value >= 200 && actionValue1.value < 300) {
                    result = I18N.getString(
                        R.string.Modifier_add_s1_stacks_of_mark_ID_d2_to_value_d3_of_effect_d4,
                        expressionString,
                        actionValue1.value.toInt() % 2000, actionDetail2, actionDetail1 % 10
                    )
                } else if (actionValue1.value >= 2000 && actionValue1.value < 3000) {
                    result = I18N.getString(
                        R.string.Modifier_add_s1_stacks_of_mark_ID_d2_to_value_d3_of_effect_d4,
                        expressionString,
                        actionValue1.value.toInt() % 200, actionDetail2, actionDetail1 % 10
                    )
                } else if (actionValue1.value >= 7 && actionValue1.value <= 10) {
                    result = I18N.getString(
                        R.string.Modifier_add_s1_s2_of_s3_to_value_d4_of_effect_d5,
                        expressionString,
                        keyType.description(), targetParameter.buildTargetClause(), actionDetail2, actionDetail1 % 10
                    )
                } else if (actionValue1.value >= 20 && actionValue1.value < 30) {
                    result = I18N.getString(
                        R.string.Modifier_add_s1_number_on_counter_d2_to_value_d3_of_effect_d4,
                        expressionString,
                        actionValue1.value.toInt() % 10, actionDetail2, actionDetail1 % 10
                    )
                }
            }
        }

        if (actionValue4.value != 0.0 && actionValue5.value != 0.0) {
            result += I18N.getString(
                R.string.The_upper_limit_of_this_effect_is_s,
                buildExpression(level, limitValues, null, property)
            )
        }
        return result
    }
}
