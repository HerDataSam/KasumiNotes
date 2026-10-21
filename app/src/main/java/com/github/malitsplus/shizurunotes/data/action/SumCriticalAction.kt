package com.github.malitsplus.shizurunotes.data.action

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Property

class SumCriticalAction : ActionParameter() {
    override fun localizedDetail(level: Int, property: Property?): String {
        val actionNum = actionDetail1 % 100
        return I18N.getString(R.string.Sum_critical_rate_for_action_d1, actionNum)
    }
}
