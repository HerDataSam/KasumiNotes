package com.github.malitsplus.shizurunotes.data.action

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Property
import com.github.malitsplus.shizurunotes.data.PropertyKey
import java.math.RoundingMode

class DamageAction : ActionParameter() {

    private var damageClass: ClassModifier = ClassModifier.Unknown
    private var criticalModifier: CriticalModifier = CriticalModifier.Normal

    override fun childInit() {
        damageClass = ClassModifier.parse(actionDetail1)
        criticalModifier = CriticalModifier.parse(actionValue5.value.toInt())
        when (damageClass) {
            ClassModifier.Physical, ClassModifier.InevitablePhysical -> {
                actionValues.add(ActionValue(actionValue2, actionValue3, PropertyKey.atk))
            }
            ClassModifier.Magical -> {
                actionValues.add(ActionValue(actionValue2, actionValue3, PropertyKey.magicStr))
            }
            else -> {}
        }
    }

    override fun localizedDetail(level: Int, property: Property?): String {
        val targetClause = targetParameter.buildTargetClause()
        val expr = buildExpression(level, null, RoundingMode.FLOOR, property, false, false, true, damageClass, false)

        return when (criticalModifier) {
            CriticalModifier.Normal -> I18N.getString(R.string.Deal_s1_s2_damage_to_s3, expr, damageClass.description(), targetClause)
            CriticalModifier.Critical -> I18N.getString(R.string.Deal_s1_s2_damage_to_s3_and_this_attack_is_ensured_critical, expr, damageClass.description(), targetClause) +
                    if (actionValue6.value > 0) I18N.getString(R.string.Critical_damage_is_s_times_as_normal_damage, actionValue6.valueString()) else ""
        }
    }
}
