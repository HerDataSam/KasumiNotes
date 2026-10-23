package com.github.malitsplus.shizurunotes.data.action

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Ailment
import com.github.malitsplus.shizurunotes.data.Property
import java.math.RoundingMode
import java.util.ArrayList

class AbnormalStateFieldAction : ActionParameter() {
    private var durationValues: MutableList<ActionValue> = ArrayList()

    override fun childInit() {
        actionValues.add(ActionValue(actionValue1, actionValue2, null))
        durationValues.add(ActionValue(actionValue3, actionValue4, null))
    }

    override fun localizedDetail(level: Int, property: Property?): String {
        val ailment = Ailment(rawActionType, actionDetail1)
        return if (targetParameter.targetType == TargetType.absolute) {
            I18N.getString(
                R.string.Summon_a_field_of_radius_d1_to_deal_s2_s3_damage_per_second_for_s4_sec_to_s5,
                actionValue7.value.toInt(),
                buildExpression(level, property),
                ailment.description(),
                buildExpression(level, durationValues, RoundingMode.UNNECESSARY, property),
                targetParameter.buildTargetClause()
            )
        } else {
            I18N.getString(
                R.string.Summon_a_field_of_radius_d1_at_position_of_s2_to_deal_s3_s4_damage_per_second_for_s5_sec,
                actionValue7.value.toInt(),
                targetParameter.buildTargetClause(),
                buildExpression(level, property),
                ailment.description(),
                buildExpression(level, durationValues, RoundingMode.UNNECESSARY, property)
            )
        }
    }
}
