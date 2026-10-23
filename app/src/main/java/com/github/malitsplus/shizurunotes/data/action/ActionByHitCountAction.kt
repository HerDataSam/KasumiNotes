package com.github.malitsplus.shizurunotes.data.action

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Property
import java.math.RoundingMode
import java.util.ArrayList

class ActionByHitCountAction : ActionParameter() {

    enum class ConditionType(val value: Int) {
        Unknown(0),
        Damage(1),
        Target(2);

        companion object {
            @JvmStatic
            fun parse(value: Int): ConditionType {
                return entries.find { it.value == value } ?: Unknown
            }
        }
    }

    private var conditionType: ConditionType = ConditionType.Unknown
    private var durationValues: MutableList<ActionValue> = ArrayList()

    override fun childInit() {
        conditionType = ConditionType.parse(actionDetail1)
        durationValues.add(ActionValue(actionValue3, actionValue4, null))
    }

    override fun localizedDetail(level: Int, property: Property?): String {
        val durationExpr = buildExpression(level, durationValues, RoundingMode.UNNECESSARY, property)
        val hitCount = actionValue1.value.toInt()
        val action1 = actionDetail2 % 10
        val action2 = actionDetail3 % 10

        val s2 = if (action2 != 0) " (else $action2)" else ""
        return I18N.getString(
            R.string.Use_d1_s2_every_s3_hits_in_next_s4_sec,
            action1, s2, hitCount, durationExpr
        )
    }
}
