package com.github.malitsplus.shizurunotes.data.action

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Property
import java.math.RoundingMode
import java.util.ArrayList

class AttackFieldAction : ActionParameter() {

    private var damageClass: ClassModifier = ClassModifier.Unknown
    private var durationValues: MutableList<ActionValue> = ArrayList()

    override fun childInit() {
        damageClass = if (actionDetail1 % 2 == 0) ClassModifier.Magical else ClassModifier.Physical
        actionValues.add(ActionValue(actionValue1, actionValue2, null))
        durationValues.add(ActionValue(actionValue3, actionValue4, null))
    }

    override fun localizedDetail(level: Int, property: Property?): String {
        val ailment = if (damageClass == ClassModifier.Magical) I18N.getString(R.string.magical) else I18N.getString(R.string.physical)
        return if (targetParameter.targetType == TargetType.absolute) {
            I18N.getString(
                R.string.Summon_a_field_of_radius_d1_to_deal_s2_s3_damage_per_second_for_s4_sec_to_s5,
                actionValue7.value.toInt(),
                buildExpression(level, property),
                ailment,
                buildExpression(level, durationValues, RoundingMode.UNNECESSARY, property),
                targetParameter.buildTargetClause()
            )
        } else {
            I18N.getString(
                R.string.Summon_a_field_of_radius_d1_at_position_of_s2_to_deal_s3_s4_damage_per_second_for_s5_sec,
                actionValue7.value.toInt(),
                targetParameter.buildTargetClause(),
                buildExpression(level, property),
                ailment,
                buildExpression(level, durationValues, RoundingMode.UNNECESSARY, property)
            )
        }
    }
}
