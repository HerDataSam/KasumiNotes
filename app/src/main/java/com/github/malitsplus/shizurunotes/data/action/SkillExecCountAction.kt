package com.github.malitsplus.shizurunotes.data.action

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Property

class SkillExecCountAction : ActionParameter() {
    override fun childInit() {
        actionValues.add(ActionValue(actionValue1, actionValue2, null))
    }

    override fun localizedDetail(level: Int, property: Property?): String {
        val limit = actionValue1.value.toInt()
        val limitStr = if (limit > 0) I18N.getString(R.string.max_s_times, limit) else ""
        return I18N.getString(R.string.Increase_skill_execution_count_by_1_s, limitStr)
    }
}
