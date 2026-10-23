package com.github.malitsplus.shizurunotes.data.action

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Property
import java.math.RoundingMode
import java.util.ArrayList

class CountBlindAction : ActionParameter() {

    enum class CountType(val value: Int) {
        Unknown(0),
        Time(1),
        Count(2);

        companion object {
            @JvmStatic
            fun parse(value: Int): CountType {
                return entries.find { it.value == value } ?: Unknown
            }
        }
    }

    private var countType: CountType = CountType.Unknown
    private var durationValues: MutableList<ActionValue> = ArrayList()

    override fun childInit() {
        countType = CountType.parse(actionDetail1)
        actionValues.add(ActionValue(actionValue1, actionValue2, null))
        durationValues.add(ActionValue(actionValue3, actionValue4, null))
    }

    override fun localizedDetail(level: Int, property: Property?): String {
        val targetClause = targetParameter.buildTargetClause()
        val percentExpr = buildExpression(level, property)
        val durationExpr = buildExpression(level, durationValues, RoundingMode.UNNECESSARY, property)

        return I18N.getString(
            R.string.Blind_s1_with_s2_chance_for_s3_sec_physical_attack_has_d4_chance_to_miss,
            targetClause, percentExpr, durationExpr, 100 - actionDetail2
        )
    }
}
