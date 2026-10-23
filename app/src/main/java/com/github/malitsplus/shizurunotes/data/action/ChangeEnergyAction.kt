package com.github.malitsplus.shizurunotes.data.action

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Property
import java.math.RoundingMode

class ChangeEnergyAction : ActionParameter() {
    override fun childInit() {
        actionValues.add(ActionValue(actionValue1, actionValue2, null))
    }

    override fun localizedDetail(level: Int, property: Property?): String {
        val targetClause = targetParameter.buildTargetClause()
        val expr = buildExpression(level, null, RoundingMode.CEILING, property, false, true, false, ClassModifier.Unknown, false)

        return if (actionValue1.value >= 0) {
            I18N.getString(R.string.Restore_s1_s2_TP, targetClause, expr)
        } else {
            I18N.getString(R.string.Make_s1_lose_s2_TP, targetClause, expr)
        }
    }
}
