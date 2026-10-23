package com.github.malitsplus.shizurunotes.data.action

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Property
import java.math.RoundingMode
import java.util.ArrayList

class KnightGuardAction : ActionParameter() {

    enum class GuardType(val value: Int) {
        Unknown(0),
        Physical(1),
        Magical(2);

        companion object {
            @JvmStatic
            fun parse(value: Int): GuardType {
                return entries.find { it.value == value } ?: Unknown
            }
        }
    }

    private var guardType: GuardType = GuardType.Unknown
    private var durationValues: MutableList<ActionValue> = ArrayList()

    override fun childInit() {
        guardType = GuardType.parse(actionDetail1)
        actionValues.add(ActionValue(actionValue1, actionValue2, null))
        durationValues.add(ActionValue(actionValue3, actionValue4, null))
    }

    override fun localizedDetail(level: Int, property: Property?): String {
        val targetClause = targetParameter.buildTargetClause()
        val valExpr = buildExpression(level, property)
        val durationExpr = buildExpression(level, durationValues, RoundingMode.UNNECESSARY, property)

        return when (guardType) {
            GuardType.Physical -> I18N.getString(
                R.string.Cast_a_barrier_on_s1_to_nullify_s2_physical_damage_for_s3_sec,
                targetClause, valExpr, durationExpr
            )
            GuardType.Magical -> I18N.getString(
                R.string.Cast_a_barrier_on_s1_to_nullify_s2_magical_damage_for_s3_sec,
                targetClause, valExpr, durationExpr
            )
            else -> super.localizedDetail(level, property)
        }
    }
}
