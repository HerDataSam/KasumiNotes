package com.github.malitsplus.shizurunotes.data.action

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Property

class ChangeEnergyByDamageAction : ActionParameter() {

    override fun childInit() {
        super.childInit()
        actionValues.add(ActionValue(actionValue1.value, actionValue2.value, EActionValue.Value1, EActionValue.Value2, null))
    }

    override fun localizedDetail(level: Int, property: Property?): String {
        return when (actionDetail1) {
            1 -> I18N.getString(
                R.string.Adds_s1_marks_to_s5_max_s2_id_d3_lasts_for_s4_sec_removes_1_mark_while_taking_dmg_and_restores_s6_tp,
                actionValue3.valueString(),
                actionValue4.valueString(),
                actionDetail2,
                actionValue5.valueString(),
                targetParameter.buildTargetClause(),
                buildExpression(level, actionValues, null, property)
            )
            else -> super.localizedDetail(level, property)
        }
    }
}
