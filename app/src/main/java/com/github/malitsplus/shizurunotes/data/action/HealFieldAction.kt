package com.github.malitsplus.shizurunotes.data.action

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Property
import com.github.malitsplus.shizurunotes.data.PropertyKey
import java.math.RoundingMode
import java.util.ArrayList

class HealFieldAction : ActionParameter() {

    private var healClass: ClassModifier = ClassModifier.Unknown
    private var percentModifier: PercentModifier = PercentModifier.Percent
    private var durationValues: MutableList<ActionValue> = ArrayList()

    override fun childInit() {
        healClass = if (actionDetail1 % 2 == 0) ClassModifier.Magical else ClassModifier.Physical
        percentModifier = PercentModifier.parse(actionDetail2)

        when (healClass) {
            ClassModifier.Magical -> actionValues.add(ActionValue(actionValue1, actionValue2, PropertyKey.magicStr))
            ClassModifier.Physical -> actionValues.add(ActionValue(actionValue1, actionValue2, PropertyKey.atk))
            else -> {}
        }
        durationValues.add(ActionValue(actionValue3, actionValue4, null))
    }

    override fun localizedDetail(level: Int, property: Property?): String {
        val targetClause = targetParameter.buildTargetClause()
        val expr = buildExpression(level, null, null, property, true, false, false, ClassModifier.Unknown, false)
        val durationExpr = buildExpression(level, durationValues, RoundingMode.UNNECESSARY, property)

        return if (targetParameter.targetType == TargetType.absolute) {
            I18N.getString(
                R.string.Summon_a_healing_field_of_radius_d1_to_heal_s2_s3_s4_HP_per_second_for_5s_sec,
                actionValue7.value.toInt(), targetClause, expr, percentModifier.description(), durationExpr
            )
        } else {
            I18N.getString(
                R.string.Summon_a_healing_field_of_radius_d1_at_position_of_s2_to_heal_s3_s4_HP_per_second_for_s5_sec,
                actionValue7.value.toInt(), targetClause, expr, percentModifier.description(), durationExpr
            )
        }
    }
}
