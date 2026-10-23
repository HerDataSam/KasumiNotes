package com.github.malitsplus.shizurunotes.data.action

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Property
import java.math.RoundingMode
import java.util.ArrayList

class HealDownAction : ActionParameter() {

    private var percentModifier: PercentModifier = PercentModifier.Number
    private var durationValues: MutableList<ActionValue> = ArrayList()

    override fun childInit() {
        percentModifier = PercentModifier.parse(actionValue1.value.toInt())
        actionValues.add(ActionValue(actionValue2, actionValue3, null))
        durationValues.add(ActionValue(actionValue4, actionValue5, null))
    }

    override fun localizedDetail(level: Int, property: Property?): String {
        val targetClause = targetParameter.buildTargetClause()
        val valExpr = buildExpression(level, property)
        val durationExpr = buildExpression(level, durationValues, RoundingMode.UNNECESSARY, property)

        return I18N.getString(
            R.string.s1_s2_s3_s4_s5_for_s6_sec_s7,
            I18N.getString(R.string.Reduce), targetClause, valExpr, percentModifier.description(), I18N.getString(R.string.HP_Recovery_Rate), durationExpr, ""
        )
    }
}
