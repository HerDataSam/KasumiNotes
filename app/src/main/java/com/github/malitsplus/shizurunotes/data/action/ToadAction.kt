package com.github.malitsplus.shizurunotes.data.action

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Ailment
import com.github.malitsplus.shizurunotes.data.Property
import java.math.RoundingMode
import java.util.ArrayList

class ToadAction : ActionParameter() {

    private var durationValues: MutableList<ActionValue> = ArrayList()

    override fun childInit() {
        actionValues.add(ActionValue(actionValue1, actionValue2, null))
        durationValues.add(ActionValue(actionValue3, actionValue4, null))
    }

    override fun localizedDetail(level: Int, property: Property?): String {
        val targetClause = targetParameter.buildTargetClause()
        val durationExpr = buildExpression(level, durationValues, RoundingMode.UNNECESSARY, property)
        val ailment = Ailment(rawActionType, actionDetail1)

        return I18N.getString(R.string.s1_s2_for_s3_sec, ailment.description(), targetClause, durationExpr)
    }
}
