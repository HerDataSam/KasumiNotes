package com.github.malitsplus.shizurunotes.data.action

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Property
import com.github.malitsplus.shizurunotes.data.PropertyKey
import java.math.RoundingMode
import java.util.ArrayList

class RegenerationAction : ActionParameter() {

    private var healClass: ClassModifier = ClassModifier.Unknown
    private var durationValues: MutableList<ActionValue> = ArrayList()

    override fun childInit() {
        healClass = ClassModifier.parse(actionDetail1)
        when (healClass) {
            ClassModifier.Magical -> actionValues.add(ActionValue(actionValue1, actionValue2, PropertyKey.magicStr))
            ClassModifier.Physical -> actionValues.add(ActionValue(actionValue1, actionValue2, PropertyKey.atk))
            else -> {}
        }
        durationValues.add(ActionValue(actionValue3, actionValue4, null))
    }

    override fun localizedDetail(level: Int, property: Property?): String {
        val targetClause = targetParameter.buildTargetClause()
        val expr = buildExpression(level, null, null, property, true, false, false, ClassModifier.Unknown, false)
        val durationExpr = buildExpression(level, durationValues, RoundingMode.UNNECESSARY, property)

        return I18N.getString(
            R.string.Summon_a_healing_field_of_radius_d1_to_heal_s2_s3_s4_HP_per_second_for_5s_sec,
            actionValue7.value.toInt(), targetClause, expr, "", durationExpr
        )
    }
}
