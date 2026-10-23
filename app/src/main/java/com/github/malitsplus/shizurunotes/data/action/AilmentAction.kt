package com.github.malitsplus.shizurunotes.data.action

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Ailment
import com.github.malitsplus.shizurunotes.data.Property
import java.math.RoundingMode
import java.util.ArrayList

class AilmentAction : ActionParameter() {

    private val chanceValues: MutableList<ActionValue> = ArrayList()
    private var ailment: Ailment? = null
    private var durationValues: MutableList<ActionValue>? = null

    override fun childInit() {
        ailment = Ailment(rawActionType, actionDetail1)
        actionValues.add(ActionValue(actionValue1, actionValue2, null))
        chanceValues.add(ActionValue(actionValue3, actionValue4, null))
        durationValues = chanceValues
    }

    override fun localizedDetail(level: Int, property: Property?): String {
        val ailment = this.ailment ?: return super.localizedDetail(level, property)
        var str = ""
        when (ailment.ailmentType) {
            Ailment.AilmentType.action -> {
                when (ailment.ailmentDetail.detail) {
                    Ailment.ActionDetail.haste, Ailment.ActionDetail.slow -> {
                        str = I18N.getString(
                            R.string.Multiple_attack_speed_of_s1_with_s2_for_s3_sec,
                            targetParameter.buildTargetClause(),
                            buildExpression(level, actionValues, RoundingMode.UNNECESSARY, property),
                            buildExpression(level, durationValues, RoundingMode.UNNECESSARY, property)
                        )
                    }
                    Ailment.ActionDetail.sleep -> {
                        str = I18N.getString(
                            R.string.Make_s1_fall_asleep_for_s2_sec,
                            targetParameter.buildTargetClause(),
                            buildExpression(level, durationValues, RoundingMode.UNNECESSARY, property)
                        )
                    }
                    Ailment.ActionDetail.faint -> {
                        str = I18N.getString(
                            R.string.Make_s1_fall_into_faint_for_s2_sec,
                            targetParameter.buildTargetClause(),
                            buildExpression(level, durationValues, RoundingMode.UNNECESSARY, property)
                        )
                    }
                    Ailment.ActionDetail.timeStop -> {
                        str = I18N.getString(
                            R.string.Stop_s1_for_s2_sec,
                            targetParameter.buildTargetClause(),
                            buildExpression(level, durationValues, RoundingMode.UNNECESSARY, property)
                        )
                    }
                    else -> {
                        str = I18N.getString(
                            R.string.s1_s2_for_s3_sec,
                            ailment.description(),
                            targetParameter.buildTargetClause(),
                            buildExpression(level, durationValues, RoundingMode.UNNECESSARY, property)
                        )
                    }
                }
                if (actionDetail2 == 1) {
                    str += I18N.getString(R.string.This_effect_will_be_released_when_taking_damaged)
                } else if (actionDetail2 == 2) {
                    str += I18N.getString(R.string.This_effect_will_be_released_when_HP_is_full)
                }
                return str
            }
            Ailment.AilmentType.dot -> {
                when (ailment.ailmentDetail.detail) {
                    Ailment.DotDetail.poison -> {
                        str = I18N.getString(
                            R.string.Poison_s1_and_deal_s2_damage_per_second_for_s3_sec,
                            targetParameter.buildTargetClause(),
                            buildExpression(level, property),
                            buildExpression(level, durationValues, RoundingMode.HALF_UP, property)
                        )
                    }
                    Ailment.DotDetail.violentPoison -> {
                        str = I18N.getString(
                            R.string.Poison_s1_violently_and_deal_s2_damage_per_second_for_s3_sec,
                            targetParameter.buildTargetClause(),
                            buildExpression(level, property),
                            buildExpression(level, durationValues, RoundingMode.HALF_UP, property)
                        )
                    }
                    else -> {
                        str = I18N.getString(
                            R.string.s1_s2_and_deal_s3_damage_per_second_for_s4_sec,
                            ailment.description(),
                            targetParameter.buildTargetClause(),
                            buildExpression(level, property),
                            buildExpression(level, durationValues, RoundingMode.HALF_UP, property)
                        )
                    }
                }
                if (actionDetail2 == 2) {
                    str += I18N.getString(R.string.This_effect_will_be_released_when_HP_is_full)
                }
                if (actionValue5.value > 0) {
                    str += I18N.getString(R.string.DMG_shall_be_increased_by_s_percents_of_base_DMG_through_each_tick, actionValue5.valueString())
                }
                return str
            }
            Ailment.AilmentType.silence -> return I18N.getString(
                R.string.Silence_s1_with_s2_chance_for_s3_sec,
                targetParameter.buildTargetClause(),
                buildExpression(level, chanceValues, RoundingMode.UNNECESSARY, property),
                buildExpression(level, property)
            )
            Ailment.AilmentType.darken -> return I18N.getString(
                R.string.Blind_s1_with_s2_chance_for_s3_sec_physical_attack_has_d4_chance_to_miss,
                targetParameter.buildTargetClause(),
                buildExpression(level, chanceValues, RoundingMode.UNNECESSARY, property),
                buildExpression(level, RoundingMode.UNNECESSARY, property),
                100 - actionDetail1
            )
            else -> return super.localizedDetail(level, property)
        }
    }
}
