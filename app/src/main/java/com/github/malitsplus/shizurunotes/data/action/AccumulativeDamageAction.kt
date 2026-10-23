package com.github.malitsplus.shizurunotes.data.action

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Property
import com.github.malitsplus.shizurunotes.utils.Utils

class AccumulativeDamageAction : ActionParameter() {
    override fun childInit() {
        actionValues.add(ActionValue(actionValue2, actionValue3, null))
    }

    override fun localizedDetail(level: Int, property: Property?): String {
        return I18N.getString(
            R.string.Add_additional_s1_damage_per_attack_with_max_s2_stacks_to_current_target,
            buildExpression(level, property),
            Utils.roundDouble(actionValue4.value)
        )
    }
}
