package com.github.malitsplus.shizurunotes.data.action

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Property
import java.math.RoundingMode
import java.util.ArrayList

class AweAction : ActionParameter() {

    enum class AweType(val value: Int) {
        Unknown(-1),
        UBAndAtk(1),
        UBOnly(2);

        companion object {
            @JvmStatic
            fun parse(value: Int): AweType {
                return entries.find { it.value == value } ?: Unknown
            }
        }
    }

    private var aweType: AweType = AweType.Unknown
    private var durationValues: MutableList<ActionValue> = ArrayList()

    override fun childInit() {
        aweType = AweType.parse(actionDetail1)
        actionValues.add(ActionValue(actionValue1, actionValue2, null))
        durationValues.add(ActionValue(actionValue3, actionValue4, null))
    }

    override fun localizedDetail(level: Int, property: Property?): String {
        val targetClause = targetParameter.buildTargetClause()
        val percentExpr = buildExpression(level, property)
        val durationExpr = buildExpression(level, durationValues, RoundingMode.UNNECESSARY, property)

        return I18N.getString(
            R.string.s1_s2_s3_s4_s5_for_s6_sec_s7,
            I18N.getString(R.string.Reduce),
            targetClause,
            percentExpr,
            "%",
            I18N.getString(R.string.Energy_Recovery_Rate),
            durationExpr,
            ""
        )
    }
}
