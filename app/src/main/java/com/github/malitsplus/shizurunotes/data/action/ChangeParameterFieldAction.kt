package com.github.malitsplus.shizurunotes.data.action

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Property
import java.math.RoundingMode

class ChangeParameterFieldAction : AuraAction() {

    override fun childInit() {
        actionValues.add(ActionValue(actionValue1, actionValue2, null))
        durationValues.clear()
        durationValues.add(ActionValue(actionValue3, actionValue4, null))
        percentModifier = PercentModifier.parse(actionDetail2)
        auraActionType = AuraActionType.parse(actionDetail1)
        auraType = AuraType.parse(actionDetail1 % 1000 / 10)
    }

    override fun localizedDetail(level: Int, property: Property?): String {
        val targetClause = targetParameter.buildTargetClause()
        val expr = buildExpression(level, roundingMode, property)
        val durationExpr = buildExpression(level, durationValues, RoundingMode.UNNECESSARY, property)

        return if (targetParameter.targetType == TargetType.absolute) {
            I18N.getString(
                R.string.Summon_a_field_of_radius_d1_to_s2_s3_s4_s5_for_s6_sec,
                actionValue7.value.toInt(), auraActionType.description(), targetClause, expr, auraType.description(), durationExpr, percentModifier.description()
            )
        } else {
            I18N.getString(
                R.string.Summon_a_field_of_radius_d1_at_position_of_s2_to_s3_s4_s5_for_s6_sec,
                actionValue7.value.toInt(), targetClause, auraActionType.description(), expr, auraType.description(), durationExpr, percentModifier.description()
            )
        }
    }
}
