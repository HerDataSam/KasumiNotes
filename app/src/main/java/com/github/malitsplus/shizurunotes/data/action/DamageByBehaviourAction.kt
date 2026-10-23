package com.github.malitsplus.shizurunotes.data.action

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Ailment
import com.github.malitsplus.shizurunotes.data.Property
import java.math.RoundingMode

class DamageByBehaviourAction : ActionParameter() {

    private var ailment: Ailment? = null

    override fun childInit() {
        ailment = Ailment(rawActionType, actionDetail1)
        actionValues.add(ActionValue(actionValue1, actionValue2, null))
    }

    override fun localizedDetail(level: Int, property: Property?): String {
        val targetClause = targetParameter.buildTargetClause()
        val expr = buildExpression(level, property)
        val durationExpr = buildExpression(level, actionValues, RoundingMode.UNNECESSARY, property)

        return I18N.getString(
            R.string.s1_s2_and_deal_s3_damage_per_second_for_s4_sec,
            ailment?.description() ?: "", targetClause, expr, durationExpr
        )
    }
}
