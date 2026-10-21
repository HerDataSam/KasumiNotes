package com.github.malitsplus.shizurunotes.data.action

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Property

class TriggerV2Action : ActionParameter() {
    override fun localizedDetail(level: Int, property: Property?): String {
        val targetClause = targetParameter.buildTargetClause()
        val actionNum = actionDetail2 % 100
        return I18N.getString(R.string.Trigger_action_d1_on_target_s2, actionNum, targetClause)
    }
}
