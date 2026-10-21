package com.github.malitsplus.shizurunotes.data.action

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Property
import com.github.malitsplus.shizurunotes.utils.Utils

class MagicChangeReduceDamageAction : ActionParameter() {
    override fun childInit() {
        actionValues.add(ActionValue(actionValue1, actionValue2, null))
    }

    override fun localizedDetail(level: Int, property: Property?): String {
        val targetClause = targetParameter.buildTargetClause()
        val valExpr = buildExpression(level, property)
        val duration = Utils.roundDouble(actionValue3.value)
        return I18N.getString(R.string.Grant_damage_reduction_s1_to_s2_for_s3_sec, valExpr, targetClause, duration)
    }
}
