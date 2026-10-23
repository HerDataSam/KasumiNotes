package com.github.malitsplus.shizurunotes.data.action

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Property

class RevivalAction : ActionParameter() {
    override fun childInit() {
        actionValues.add(ActionValue(actionValue2, actionValue3, null))
    }

    override fun localizedDetail(level: Int, property: Property?): String {
        val targetClause = targetParameter.buildTargetClause()
        val valExpr = buildExpression(level, property)
        return I18N.getString(R.string.Revive_s1_with_d2_HP, targetClause, valExpr.toIntOrNull() ?: 0)
    }
}
