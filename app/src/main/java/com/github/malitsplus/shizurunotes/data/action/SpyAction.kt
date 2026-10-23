package com.github.malitsplus.shizurunotes.data.action

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Property

class SpyAction : ActionParameter() {

    override fun childInit() {
        actionValues.add(ActionValue(actionValue1, actionValue2, null))
    }

    override fun localizedDetail(level: Int, property: Property?): String {
        val targetClause = targetParameter.buildTargetClause()
        val durationExpr = buildExpression(level, property)

        return I18N.getString(
            R.string.Make_s1_invisible_for_s2_seconds,
            targetClause, durationExpr
        )
    }
}
