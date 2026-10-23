package com.github.malitsplus.shizurunotes.data.action

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Property
import java.math.RoundingMode
import java.util.ArrayList

class ChangeSpeedOverwriteFieldAction : ActionParameter() {

    enum class SpeedType(val value: Int) {
        Unknown(0),
        Slow(1),
        Haste(2);

        companion object {
            @JvmStatic
            fun parse(value: Int): SpeedType {
                return entries.find { it.value == value } ?: Unknown
            }
        }
    }

    private var speedType: SpeedType = SpeedType.Unknown
    private var durationValues: MutableList<ActionValue> = ArrayList()

    override fun childInit() {
        speedType = SpeedType.parse(actionDetail1)
        actionValues.add(ActionValue(actionValue1, actionValue2, null))
        durationValues.add(ActionValue(actionValue3, actionValue4, null))
    }

    override fun localizedDetail(level: Int, property: Property?): String {
        val targetClause = targetParameter.buildTargetClause()
        val speedExpr = buildExpression(level, RoundingMode.UNNECESSARY, property)
        val durationExpr = buildExpression(level, durationValues, RoundingMode.UNNECESSARY, property)

        return when (speedType) {
            SpeedType.Slow -> I18N.getString(R.string.Reduce_s1_d2_attack_speed_for_s3_sec, targetClause, speedExpr.toIntOrNull() ?: 0, durationExpr)
            SpeedType.Haste -> I18N.getString(R.string.Raise_s1_d2_attack_speed_for_s3_sec, targetClause, speedExpr.toIntOrNull() ?: 0, durationExpr)
            else -> super.localizedDetail(level, property)
        }
    }
}
