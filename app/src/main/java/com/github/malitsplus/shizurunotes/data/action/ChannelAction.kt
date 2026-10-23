package com.github.malitsplus.shizurunotes.data.action

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Property
import java.math.RoundingMode

class ChannelAction : AuraAction() {

    override fun childInit() {
        actionValues.add(ActionValue(actionValue1, actionValue2, null))
        durationValues.add(ActionValue(actionValue3, actionValue4, null))
        auraActionType = AuraActionType.parse(actionDetail1)
        auraType = AuraType.parse(actionDetail1 % 1000 / 10)
    }

    override fun localizedDetail(level: Int, property: Property?): String {
        val durationExpr = buildExpression(level, durationValues, RoundingMode.UNNECESSARY, property)
        val targetClause = targetParameter.buildTargetClause()
        val valExpr = buildExpression(level, roundingMode, property)

        return I18N.getString(
            R.string.Channeling_for_s1_sec_disrupted_by_taking_damage_d2_times_s3_s4_s5_s6_s7,
            durationExpr, actionDetail2, auraActionType.description(), targetClause, valExpr, percentModifier.description(), auraType.description()
        )
    }
}
