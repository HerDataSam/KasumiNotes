package com.github.malitsplus.shizurunotes.data.action

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Property
import com.github.malitsplus.shizurunotes.utils.Utils

class DamageChangeAction : ActionParameter() {
    override fun childInit() {
        actionValues.add(ActionValue(actionValue1, actionValue2, null))
    }

    override fun localizedDetail(level: Int, property: Property?): String {
        val targetClause = targetParameter.buildTargetClause()
        val valExpr = buildExpression(level, property)
        val limitVal = Utils.roundDownDouble(actionValue3.value)
        val duration = Utils.roundDouble(actionValue4.value)
        return I18N.getString(R.string.Modify_damage_of_s1_by_s2_limit_s3_for_s4_sec, targetClause, valExpr, limitVal, duration)
    }
}
