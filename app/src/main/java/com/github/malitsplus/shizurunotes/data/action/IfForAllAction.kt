package com.github.malitsplus.shizurunotes.data.action

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Property
import kotlin.math.max

fun getStatusDescription(value: Int): String {
    return when (value) {
        100 -> I18N.getString(R.string.controlled)
        101 -> I18N.getString(R.string.hastened)
        200 -> I18N.getString(R.string.blinded)
        300 -> I18N.getString(R.string.charmed_or_confused)
        400 -> I18N.getString(R.string.decoying)
        500 -> I18N.getString(R.string.burned)
        501 -> I18N.getString(R.string.cursed)
        502 -> I18N.getString(R.string.poisoned)
        503 -> I18N.getString(R.string.venomed)
        504 -> I18N.getString(R.string.hexed)
        511 -> I18N.getString(R.string.cursed_or_hexed)
        512 -> I18N.getString(R.string.poisoned_or_venomed)
        710 -> I18N.getString(R.string.breaking)
        900 -> I18N.getString(R.string.full_hp_status)
        1400 -> I18N.getString(R.string.polymorphed)
        1513 -> I18N.getString(R.string.silenced)
        1600 -> I18N.getString(R.string.feared)
        1601 -> I18N.getString(R.string.is_invisible)
        1700 -> I18N.getString(R.string.magic_defence_decreased)
        1800 -> I18N.getString(R.string.multi_target_status)
        1900 -> I18N.getString(R.string.possesses_a_barrier)
        3137 -> I18N.getString(R.string.status_3137)
        3162 -> I18N.getString(R.string.status_3162)
        3175 -> I18N.getString(R.string.status_3175)
        3207 -> I18N.getString(R.string.status_3207)
        6107 -> I18N.getString(R.string.status_6107)
        6160 -> I18N.getString(R.string.status_6160)
        4001 -> I18N.getString(R.string.fire_element)
        4002 -> I18N.getString(R.string.water_element)
        4003 -> I18N.getString(R.string.wind_element)
        4004 -> I18N.getString(R.string.light_element)
        4005 -> I18N.getString(R.string.dark_element)
        else -> ""
    }
}

class IfForAllAction : ActionParameter() {

    private var trueClause: String? = null
    private var falseClause: String? = null

    override fun childInit() {
        val status = getStatusDescription(actionDetail1)

        if (actionDetail2 != 0 || actionDetail3 == 0) {
            trueClause = if (status.isNotEmpty()) {
                I18N.getString(
                    R.string.use_d1_to_s2_if_s3,
                    actionDetail2 % 100, targetParameter.buildTargetClause(true), status
                )
            } else {
                when (actionDetail1) {
                    in 0..99 -> I18N.getString(R.string.d1_chance_use_d2, actionDetail1, actionDetail2 % 100)
                    599 -> I18N.getString(R.string.use_d1_if_s2_has_any_dot_debuff, actionDetail2 % 100, targetParameter.buildTargetClause())
                    in 200..299, in 600..699, in 2000..2999, in 6000..6999 -> {
                        val markId = if (actionDetail1 >= 6000) {
                            actionDetail1 - 6000
                        } else if (actionDetail1 >= 2000) {
                            actionDetail1 - 2000
                        } else if (actionDetail1 >= 600) {
                            actionDetail1 - 600
                        } else {
                            actionDetail1 - 200
                        }
                        val stacks = max(actionValue3.value.toInt(), 1)
                        if (stacks <= 1) {
                            I18N.getString(R.string.use_d1_to_s2_in_state_of_ID_d3, actionDetail2 % 100, targetParameter.buildTargetClause(true), markId)
                        } else {
                            I18N.getString(R.string.use_d1_if_s2_is_in_state_of_ID_d3_with_stacks_greater_than_or_equal_to_d4, actionDetail2 % 100, targetParameter.buildTargetClause(true), markId, stacks)
                        }
                    }
                    700 -> I18N.getString(R.string.use_d1_if_s2_is_alone, actionDetail2 % 100, targetParameter.buildTargetClause(true))
                    in 701..709 -> I18N.getString(R.string.use_d1_if_the_count_of_s2_except_stealth_units_is_d3, actionDetail2 % 100, targetParameter.buildTargetClause(), actionDetail1 - 700)
                    720 -> I18N.getString(R.string.use_d1_if_among_s2_exists_unit_ID_d3, actionDetail2 % 100, targetParameter.buildTargetClause(), actionValue3.value.toInt())
                    721 -> I18N.getString(R.string.use_d1_to_s2_in_state_of_ID_d3, actionDetail2 % 100, targetParameter.buildTargetClause(true), actionValue3.value.toInt())
                    in 901..999 -> I18N.getString(R.string.use_d1_if_s2_HP_is_below_d3, actionDetail2 % 100, targetParameter.buildTargetClause(true), actionDetail1 - 900)
                    1000 -> I18N.getString(R.string.if_target_is_defeated_by_the_last_effect_then_use_d, actionDetail2 % 100)
                    1001 -> I18N.getString(R.string.Use_s_if_this_skill_get_critical, actionDetail2 % 100)
                    in 1200..1299 -> I18N.getString(R.string.counter_d3_is_greater_than_or_equal_to_d1_then_use_d2, actionDetail1 % 10, actionDetail2 % 100, actionDetail1 % 100 / 10)
                    1800 -> I18N.getString(R.string.Performs_d1_if_s2_is_a_multi_target_unit, actionDetail2 % 100, targetParameter.buildTargetClause())
                    2000, 1300 -> I18N.getString(R.string.use_d1_to_s2_if_target_is_not_magical_type, actionDetail2 % 100, targetParameter.buildTargetClause(true))
                    2001 -> I18N.getString(R.string.use_d1_to_s2_if_target_is_magical_type, actionDetail2 % 100, targetParameter.buildTargetClause(true))
                    else -> null
                }
            }
        } else if (actionDetail3 == 0) {
            trueClause = I18N.getString(R.string.no_effect)
        }

        if (actionDetail3 != 0) {
            falseClause = if (status.isNotEmpty()) {
                I18N.getString(
                    R.string.use_d1_to_s2_if_not_s3,
                    actionDetail3 % 100, targetParameter.buildTargetClause(true), status
                )
            } else {
                when (actionDetail1) {
                    in 0..99 -> I18N.getString(R.string.d1_chance_use_d2, 100 - actionDetail1, actionDetail3 % 100)
                    599 -> I18N.getString(R.string.use_d1_if_s2_has_no_dot_debuff, actionDetail3 % 100, targetParameter.buildTargetClause())
                    in 200..299, in 600..699, in 2000..2999, in 6000..6999 -> {
                        val markId = if (actionDetail1 >= 6000) {
                            actionDetail1 - 6000
                        } else if (actionDetail1 >= 2000) {
                            actionDetail1 - 2000
                        } else if (actionDetail1 >= 600) {
                            actionDetail1 - 600
                        } else {
                            actionDetail1 - 200
                        }
                        val stacks = max(actionValue3.value.toInt(), 1)
                        if (stacks <= 1) {
                            I18N.getString(R.string.use_d1_to_s2_if_not_in_state_of_ID_d3, actionDetail3 % 100, targetParameter.buildTargetClause(true), markId)
                        } else {
                            I18N.getString(R.string.use_d1_if_s2_is_not_in_state_of_ID_d3_with_stacks_greater_than_or_equal_to_d4, actionDetail3 % 100, targetParameter.buildTargetClause(true), markId, stacks)
                        }
                    }
                    700 -> I18N.getString(R.string.use_d1_if_s2_is_not_alone, actionDetail3 % 100, targetParameter.buildTargetClause(true))
                    in 701..709 -> I18N.getString(R.string.use_d1_if_the_count_of_s2_except_stealth_units_is_not_d3, actionDetail3 % 100, targetParameter.buildTargetClause(), actionDetail1 - 700)
                    720 -> I18N.getString(R.string.use_d1_if_among_s2_does_not_exists_unit_ID_d3, actionDetail3 % 100, targetParameter.buildTargetClause(), actionValue3.value.toInt())
                    721 -> I18N.getString(R.string.use_d1_to_s2_if_not_in_state_of_ID_d3, actionDetail3 % 100, targetParameter.buildTargetClause(true), actionValue3.value.toInt())
                    in 901..999 -> I18N.getString(R.string.use_d1_if_s2_HP_is_not_below_d3, actionDetail3 % 100, targetParameter.buildTargetClause(true), actionDetail1 - 900)
                    1000 -> I18N.getString(R.string.if_target_is_not_defeated_by_the_last_effect_then_use_d, actionDetail3 % 100)
                    1001 -> I18N.getString(R.string.Use_s_if_this_skill_not_get_critical, actionDetail3 % 100)
                    in 1200..1299 -> I18N.getString(R.string.counter_d3_is_less_than_d1_then_use_d2, actionDetail1 % 10, actionDetail3 % 100, actionDetail1 % 100 / 10)
                    1800 -> I18N.getString(R.string.Performs_d1_if_s2_is_not_a_multi_target_unit, actionDetail3 % 100, targetParameter.buildTargetClause())
                    2000, 1300 -> I18N.getString(R.string.use_d1_to_s2_if_target_is_magical_type, actionDetail3 % 100, targetParameter.buildTargetClause(true))
                    2001 -> I18N.getString(R.string.use_d1_to_s2_if_target_is_not_magical_type, actionDetail3 % 100, targetParameter.buildTargetClause(true))
                    else -> null
                }
            }
        } else if (actionDetail2 == 0) {
            falseClause = I18N.getString(R.string.no_effect)
        }
    }

    override fun localizedDetail(level: Int, property: Property?): String {
        return when {
            trueClause != null && falseClause != null -> I18N.getString(R.string.Exclusive_condition_s, "$trueClause $falseClause")
            trueClause != null -> I18N.getString(R.string.Exclusive_condition_s, trueClause)
            falseClause != null -> I18N.getString(R.string.Exclusive_condition_s, falseClause)
            else -> super.localizedDetail(level, property)
        }
    }
}
