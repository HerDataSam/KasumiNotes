package com.github.malitsplus.shizurunotes.data.action

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Property
import com.github.malitsplus.shizurunotes.utils.Utils
import java.math.RoundingMode

open class BarrierAction : ActionParameter() {

    enum class BarrierType(val value: Int) {
        unknown(0),
        physicalGuard(1),
        magicalGuard(2),
        physicalDrain(3),
        magicalDrain(4),
        bothGuard(5),
        bothDrain(6),
        physicalGuardAndDrain(7),
        magicalGuardAndDrain(8),
        bothGuardAndDrain(9);

        companion object {
            @JvmStatic
            fun parse(value: Int): BarrierType {
                return entries.find { it.value == value } ?: unknown
            }
        }
    }

    @JvmField protected var barrierType: BarrierType = BarrierType.unknown

    override fun childInit() {
        barrierType = BarrierType.parse(actionDetail1)
        actionValues.add(ActionValue(actionValue1, actionValue2, null))
    }

    override fun localizedDetail(level: Int, property: Property?): String {
        val expressionString = buildExpression(level, RoundingMode.CEILING, property)
        val durationString = Utils.roundDouble(actionValue3.value)

        return when (barrierType) {
            BarrierType.physicalGuard -> I18N.getString(
                R.string.Cast_a_barrier_on_s1_to_nullify_s2_physical_damage_for_s3_sec,
                targetParameter.buildTargetClause(), expressionString, durationString
            )
            BarrierType.magicalGuard -> I18N.getString(
                R.string.Cast_a_barrier_on_s1_to_nullify_s2_magical_damage_for_s3_sec,
                targetParameter.buildTargetClause(), expressionString, durationString
            )
            BarrierType.physicalDrain -> I18N.getString(
                R.string.Cast_a_barrier_on_s1_to_absorb_s2_physical_damage_for_s3_sec,
                targetParameter.buildTargetClause(), expressionString, durationString
            )
            BarrierType.magicalDrain -> I18N.getString(
                R.string.Cast_a_barrier_on_s1_to_absorb_s2_magical_damage_for_s3_sec,
                targetParameter.buildTargetClause(), expressionString, durationString
            )
            BarrierType.bothGuard -> I18N.getString(
                R.string.Cast_a_barrier_on_s1_to_nullify_s2_physical_and_magical_damage_for_s3_sec,
                targetParameter.buildTargetClause(), expressionString, durationString
            )
            BarrierType.bothDrain -> I18N.getString(
                R.string.Cast_a_barrier_on_s1_to_absorb_s2_physical_and_magical_damage_for_s3_sec,
                targetParameter.buildTargetClause(), expressionString, durationString
            )
            BarrierType.physicalGuardAndDrain -> I18N.getString(
                R.string.Cast_a_barrier_on_s1_to_nullify_and_absorb_s2_physical_damage_for_s3_sec,
                targetParameter.buildTargetClause(), expressionString, durationString
            )
            BarrierType.magicalGuardAndDrain -> I18N.getString(
                R.string.Cast_a_barrier_on_s1_to_nullify_and_absorb_s2_magical_damage_for_s3_sec,
                targetParameter.buildTargetClause(), expressionString, durationString
            )
            BarrierType.bothGuardAndDrain -> I18N.getString(
                R.string.Cast_a_barrier_on_s1_to_nullify_and_absorb_s2_physical_and_magical_damage_for_s3_sec,
                targetParameter.buildTargetClause(), expressionString, durationString
            )
            else -> super.localizedDetail(level, property)
        }
    }
}
