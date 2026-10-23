package com.github.malitsplus.shizurunotes.data.action

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Property
import kotlin.math.max

enum class IfType(val value: Int) {
    unknown(-1),
    controllered(100),
    hastened(101),
    blind(200),
    convert(300),
    decoy(400),
    burn(500),
    curse(501),
    poison(502),
    venom(503),
    hex(504),
    curseOrHex(511),
    poisonOrVenom(512),
    Break(710),
    polymorph(1400),
    fear(1600),
    spy(1601),
    magicDefDecreased(1700);

    companion object {
        @JvmStatic
        fun parse(value: Int): IfType {
            return entries.find { it.value == value } ?: unknown
        }
    }

    fun description(): String {
        return when (this) {
            controllered -> I18N.getString(R.string.controlled)
            hastened -> I18N.getString(R.string.hastened)
            blind -> I18N.getString(R.string.blinded)
            convert -> I18N.getString(R.string.charmed_or_confused)
            decoy -> I18N.getString(R.string.decoying)
            burn -> I18N.getString(R.string.burned)
            curse -> I18N.getString(R.string.cursed)
            poison -> I18N.getString(R.string.poisoned)
            venom -> I18N.getString(R.string.venomed)
            poisonOrVenom -> I18N.getString(R.string.poisoned_or_venomed)
            Break -> I18N.getString(R.string.breaking)
            polymorph -> I18N.getString(R.string.polymorphed)
            hex -> I18N.getString(R.string.hexed)
            curseOrHex -> I18N.getString(R.string.cursed_or_hexed)
            fear -> I18N.getString(R.string.feared)
            spy -> I18N.getString(R.string.is_invisible)
            magicDefDecreased -> I18N.getString(R.string.magic_defence_decreased)
            else -> I18N.getString(R.string.Unknown)
        }
    }
}

class IfForChildrenAction : ActionParameter() {

    private var trueClause: String? = null
    private var falseClause: String? = null

    override fun childInit() {
        val status = getStatusDescription(actionDetail1)

        if (actionDetail2 != 0) {
            trueClause = if (status.isNotEmpty()) {
                I18N.getString(
                    R.string.use_d1_to_s2_if_s3,
                    actionDetail2 % 100, targetParameter.buildTargetClause(true), status
                )
            } else {
                when {
                    (actionDetail1 in 200..299) || (actionDetail1 in 600..699) || actionDetail1 == 710 -> {
                        val markId = if (actionDetail1 >= 600) actionDetail1 - 600 else actionDetail1 - 200
                        I18N.getString(R.string.use_d1_to_s2_in_state_of_ID_d3, actionDetail2 % 100, targetParameter.buildTargetClause(true), markId)
                    }
                    actionDetail1 == 700 -> I18N.getString(R.string.use_d1_to_s2_if_it_is_alone, actionDetail2 % 100, targetParameter.buildTargetClause(true))
                    actionDetail1 in 901..999 -> I18N.getString(R.string.use_d1_if_s2_HP_is_below_d3, actionDetail2 % 100, targetParameter.buildTargetClause(true), actionDetail1 - 900)
                    actionDetail1 == 1300 -> I18N.getString(R.string.use_d1_to_s2_if_target_is_not_magical_type, actionDetail2 % 100, targetParameter.buildTargetClause(true))
                    actionDetail1 == 1800 -> I18N.getString(R.string.Performs_d1_to_s2_if_it_is_a_multi_target_unit, actionDetail2 % 100, targetParameter.buildTargetClause())
                    actionDetail1 == 1900 -> I18N.getString(R.string.Performs_d1_on_s2_if_the_target_possesses_a_barrier, actionDetail2 % 100, targetParameter.buildTargetClause(true))
                    actionDetail1 in 2000..2999 || actionDetail1 in 6000..6999 -> {
                        val markId = if (actionDetail1 >= 6000) actionDetail1 - 6000 else actionDetail1 - 2000
                        val stacks = max(actionValue3.value.toInt(), 1)
                        if (stacks <= 1) {
                            I18N.getString(R.string.use_d1_to_s2_in_state_of_ID_d3, actionDetail2 % 100, targetParameter.buildTargetClause(true), markId)
                        } else {
                            I18N.getString(R.string.use_d1_if_s2_is_in_state_of_ID_d3_with_stacks_greater_than_or_equal_to_d4, actionDetail2 % 100, targetParameter.buildTargetClause(true), markId, stacks)
                        }
                    }
                    else -> null
                }
            }
        }

        if (actionDetail3 != 0) {
            falseClause = if (status.isNotEmpty()) {
                I18N.getString(
                    R.string.use_d1_to_s2_if_not_s3,
                    actionDetail3 % 100, targetParameter.buildTargetClause(true), status
                )
            } else {
                when {
                    (actionDetail1 in 200..299) || (actionDetail1 in 600..699) || actionDetail1 == 710 -> {
                        val markId = if (actionDetail1 >= 600) actionDetail1 - 600 else actionDetail1 - 200
                        I18N.getString(R.string.use_d1_to_s2_if_not_in_state_of_ID_d3, actionDetail3 % 100, targetParameter.buildTargetClause(true), markId)
                    }
                    actionDetail1 == 700 -> I18N.getString(R.string.use_d1_to_s2_if_it_is_not_alone, actionDetail3 % 100, targetParameter.buildTargetClause(true))
                    actionDetail1 in 901..999 -> I18N.getString(R.string.use_d1_if_s2_HP_is_not_below_d3, actionDetail3 % 100, targetParameter.buildTargetClause(true), actionDetail1 - 900)
                    actionDetail1 == 1300 -> I18N.getString(R.string.use_d1_to_s2_if_target_is_magical_type, actionDetail3 % 100, targetParameter.buildTargetClause(true))
                    actionDetail1 == 1800 -> I18N.getString(R.string.Performs_d1_to_s2_if_it_is_not_a_multi_target_unit, actionDetail3 % 100, targetParameter.buildTargetClause())
                    actionDetail1 == 1900 -> I18N.getString(R.string.Performs_d1_on_s2_if_the_target_does_not_possess_a_barrier, actionDetail3 % 100, targetParameter.buildTargetClause(true))
                    actionDetail1 in 2000..2999 || actionDetail1 in 6000..6999 -> {
                        val markId = if (actionDetail1 >= 6000) actionDetail1 - 6000 else actionDetail1 - 2000
                        val stacks = max(actionValue3.value.toInt(), 1)
                        if (stacks <= 1) {
                            I18N.getString(R.string.use_d1_to_s2_if_not_in_state_of_ID_d3, actionDetail3 % 100, targetParameter.buildTargetClause(true), markId)
                        } else {
                            I18N.getString(R.string.use_d1_if_s2_is_not_in_state_of_ID_d3_with_stacks_greater_than_or_equal_to_d4, actionDetail3 % 100, targetParameter.buildTargetClause(true), markId, stacks)
                        }
                    }
                    else -> null
                }
            }
        }
    }

    override fun localizedDetail(level: Int, property: Property?): String {
        if (actionDetail1 == 100 || actionDetail1 == 101 || actionDetail1 == 200 || actionDetail1 == 300 || actionDetail1 == 500 || actionDetail1 == 501
            || actionDetail1 == 502 || actionDetail1 == 503 || actionDetail1 == 504 || actionDetail1 == 511 || actionDetail1 == 512
            || (actionDetail1 in 200..299) || (actionDetail1 in 600..899) || (actionDetail1 in 901..999) || (actionDetail1 in 2000..2999)
            || actionDetail1 == 1300 || actionDetail1 == 1400 || actionDetail1 == 1600
            || actionDetail1 == 1800 || actionDetail1 == 1900 || (actionDetail1 in 6000..6999) || getStatusDescription(actionDetail1).isNotEmpty()
        ) {
            return when {
                trueClause != null && falseClause != null -> I18N.getString(R.string.Condition_s, "$trueClause $falseClause")
                trueClause != null -> I18N.getString(R.string.Condition_s, trueClause)
                falseClause != null -> I18N.getString(R.string.Condition_s, falseClause)
                else -> super.localizedDetail(level, property)
            }
        } else if (actionDetail1 in 0..99) {
            if (actionDetail2 != 0 && actionDetail3 != 0) {
                return I18N.getString(R.string.Random_event_d1_chance_use_d2_otherwise_d3, actionDetail1, actionDetail2 % 100, actionDetail3 % 100)
            } else if (actionDetail2 != 0) {
                return I18N.getString(R.string.Random_event_d1_chance_use_d2, actionDetail1, actionDetail2 % 100)
            } else if (actionDetail3 != 0) {
                return I18N.getString(R.string.Random_event_d1_chance_use_d2, 100 - actionDetail1, actionDetail3 % 100)
            }
        }
        return super.localizedDetail(level, property)
    }
}
