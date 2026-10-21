package com.github.malitsplus.shizurunotes.data.action

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Property
import com.github.malitsplus.shizurunotes.utils.Utils

class SealCountAction : ActionParameter() {
    override fun localizedDetail(level: Int, property: Property?): String {
        val targetClause = targetParameter.buildTargetClause()
        val count = actionValue2.value.toInt()
        val action1 = actionDetail1 % 100
        val action2 = actionDetail2 % 100
        val duration = Utils.roundDouble(actionValue4.value)
        return I18N.getString(R.string.When_mark_count_is_d1_trigger_action_d2_else_d3_for_s4_sec, targetClause, count, action1, action2, duration)
    }
}
