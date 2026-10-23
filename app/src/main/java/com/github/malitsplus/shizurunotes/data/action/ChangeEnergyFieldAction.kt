package com.github.malitsplus.shizurunotes.data.action

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Property
import java.math.RoundingMode
import java.util.ArrayList

class ChangeEnergyFieldAction : ActionParameter() {

    private var durationValues: MutableList<ActionValue> = ArrayList()

    override fun childInit() {
        actionValues.add(ActionValue(actionValue1, actionValue2, null))
        durationValues.add(ActionValue(actionValue3, actionValue4, null))
    }

    override fun localizedDetail(level: Int, property: Property?): String {
        val targetClause = targetParameter.buildTargetClause()
        val expr = buildExpression(level, property)
        val durationExpr = buildExpression(level, durationValues, RoundingMode.UNNECESSARY, property)

        return if (actionDetail1 % 2 == 1) {
            I18N.getString(
                R.string.Summon_a_field_of_radius_d1_at_position_of_s2_to_restore_s3_TP_per_second_for_s4_seconds,
                actionValue7.value.toInt(), targetClause, expr, durationExpr
            )
        } else {
            I18N.getString(
                R.string.Summon_a_field_of_radius_d1_at_position_of_s2_to_lose_s3_TP_per_second_for_s4_seconds,
                actionValue7.value.toInt(), targetClause, expr, durationExpr
            )
        }
    }
}
