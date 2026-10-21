package com.github.malitsplus.shizurunotes.data.action

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Property
import com.github.malitsplus.shizurunotes.utils.Utils

class DotUpAction : ActionParameter() {
    override fun childInit() {
        actionValues.add(ActionValue(actionValue1, actionValue2, null))
    }

    override fun localizedDetail(level: Int, property: Property?): String {
        val targetClause = targetParameter.buildTargetClause()
        val valExpr = buildExpression(level, property)
        val limitVal = Utils.roundDownDouble(actionValue7.value)
        return I18N.getString(R.string.Increase_DOT_damage_taken_by_s1_value_s2_max_s3, targetClause, valExpr, limitVal)
    }
}
