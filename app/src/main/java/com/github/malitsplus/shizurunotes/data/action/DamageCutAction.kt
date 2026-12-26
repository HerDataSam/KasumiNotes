package com.github.malitsplus.shizurunotes.data.action

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Property
import java.math.RoundingMode
import java.util.ArrayList

class DamageCutAction : ActionParameter() {

    private var durationValues: MutableList<ActionValue> = ArrayList()

    override fun childInit() {
        actionValues.add(ActionValue(actionValue1, actionValue2, null))
        durationValues.add(ActionValue(actionValue3, actionValue4, null))
    }

    override fun localizedDetail(level: Int, property: Property?): String {
        val targetClause = targetParameter.buildTargetClause()
        val expr = buildExpression(level, RoundingMode.UNNECESSARY, property)
        val durationExpr = buildExpression(level, durationValues, RoundingMode.UNNECESSARY, property)

        return I18N.getString(
            when (actionDetail1) {
                1 -> R.string.Reduce_s1_physical_damage_taken_by_s2_for_s3
                2 -> R.string.Reduce_s1_magical_damage_taken_by_s2_for_s3
                else -> R.string.Reduce_s1_all_damage_taken_by_s2_for_s3
            },
            expr, targetClause, durationExpr
        )
    }
}
