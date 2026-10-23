package com.github.malitsplus.shizurunotes.data.action

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Property
import java.math.RoundingMode
import java.util.ArrayList

class CharmAction : ActionParameter() {

    enum class CharmType(val value: Int) {
        Unknown(-1),
        Charm(0),
        Confusion(1);

        companion object {
            @JvmStatic
            fun parse(value: Int): CharmType {
                return entries.find { it.value == value } ?: Unknown
            }
        }
    }

    private var charmType: CharmType = CharmType.Unknown
    private var chanceValues: MutableList<ActionValue> = ArrayList()
    private var durationValues: MutableList<ActionValue> = ArrayList()

    override fun childInit() {
        charmType = CharmType.parse(actionDetail1)
        durationValues.add(ActionValue(actionValue1, actionValue2, null))

        if (actionDetail2 == 1) {
            chanceValues.add(ActionValue(actionValue3.value, actionValue4.value * 100, EActionValue.Value3, EActionValue.Value4, null))
        } else if (actionDetail2 == 2) {
            chanceValues.add(ActionValue(actionValue3.value * 100, actionValue4.value * 100, EActionValue.Value3, EActionValue.Value4, null))
        }
    }

    override fun localizedDetail(level: Int, property: Property?): String {
        val targetClause = targetParameter.buildTargetClause()
        val durationExpr = buildExpression(level, durationValues, RoundingMode.UNNECESSARY, property)

        return when (charmType) {
            CharmType.Charm -> if (actionDetail2 == 0) {
                I18N.getString(R.string.s1_s2_for_s3_sec, I18N.getString(R.string.Charm), targetClause, durationExpr)
            } else {
                val chanceExpr = buildExpression(level, chanceValues, RoundingMode.UNNECESSARY, property)
                I18N.getString(R.string.Charm_s1_with_s2_chance_for_s3_sec, targetClause, chanceExpr, durationExpr)
            }
            CharmType.Confusion -> if (actionDetail2 == 0) {
                I18N.getString(R.string.s1_s2_for_s3_sec, I18N.getString(R.string.Confuse), targetClause, durationExpr)
            } else {
                val chanceExpr = buildExpression(level, chanceValues, RoundingMode.UNNECESSARY, property)
                I18N.getString(R.string.Confuse_s1_with_s2_chance_for_s3_sec, targetClause, chanceExpr, durationExpr)
            }
            else -> super.localizedDetail(level, property)
        }
    }
}
