package com.github.malitsplus.shizurunotes.data.action

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Property

class EnchantLifeStealAction : ActionParameter() {
    override fun childInit() {
        actionValues.add(ActionValue(actionValue1, actionValue2, null))
    }

    override fun localizedDetail(level: Int, property: Property?): String {
        val targetClause = targetParameter.buildTargetClause()
        val valExpr = buildExpression(level, property)
        return I18N.getString(R.string.s1_s2_s3_s4_s5_for_s6_sec_s7, I18N.getString(R.string.Raise), targetClause, valExpr, "", I18N.getString(R.string.Life_Steal), "", "")
    }
}
