package com.github.malitsplus.shizurunotes.data.action

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Property
import java.math.RoundingMode

class EnchantStrikeBackAction : BarrierAction() {

    override fun childInit() {
        barrierType = BarrierType.parse(actionDetail1)
        actionValues.add(ActionValue(actionValue1, actionValue2, null))
    }

    override fun localizedDetail(level: Int, property: Property?): String {
        val targetClause = targetParameter.buildTargetClause()

        return when (barrierType) {
            BarrierType.physicalGuard -> {
                val expr = buildExpression(level, actionValues, RoundingMode.CEILING, property, false, false, true, ClassModifier.Physical, false)
                I18N.getString(R.string.Cast_a_barrier_on_s1_to_strike_back_s2_damage_when_taking_physical_damage, targetClause, expr, actionValue3.valueString())
            }
            BarrierType.magicalGuard -> {
                val expr = buildExpression(level, actionValues, RoundingMode.CEILING, property, false, false, true, ClassModifier.Magical, false)
                I18N.getString(R.string.Cast_a_barrier_on_s1_to_strike_back_s2_damage_when_taking_magical_damage, targetClause, expr, actionValue3.valueString())
            }
            BarrierType.physicalDrain -> {
                val expr = buildExpression(level, actionValues, RoundingMode.CEILING, property, true, false, true, ClassModifier.Physical, false)
                I18N.getString(R.string.Cast_a_barrier_on_s1_to_strike_back_s2_damage_and_recover_the_same_HP_when_taking_physical_damage, targetClause, expr, actionValue3.valueString())
            }
            BarrierType.magicalDrain -> {
                val expr = buildExpression(level, actionValues, RoundingMode.CEILING, property, true, false, true, ClassModifier.Magical, false)
                I18N.getString(R.string.Cast_a_barrier_on_s1_to_strike_back_s2_damage_and_recover_the_same_HP_when_taking_magical_damage, targetClause, expr, actionValue3.valueString())
            }
            BarrierType.bothGuard -> {
                val expr = buildExpression(level, actionValues, RoundingMode.CEILING, property, false, false, true, ClassModifier.Unknown, false)
                I18N.getString(R.string.Cast_a_barrier_on_s1_to_strike_back_s2_damage_when_taking_damage, targetClause, expr, actionValue3.valueString())
            }
            BarrierType.bothDrain -> {
                val expr = buildExpression(level, actionValues, RoundingMode.CEILING, property, true, false, true, ClassModifier.Unknown, false)
                I18N.getString(R.string.Cast_a_barrier_on_s1_to_strike_back_s2_damage_and_recover_the_same_HP_when_taking_damage, targetClause, expr, actionValue3.valueString())
            }
            else -> super.localizedDetail(level, property)
        }
    }
}
