package com.github.malitsplus.shizurunotes.data.action

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Property

class SealConsumeAction : ActionParameter() {
    override fun localizedDetail(level: Int, property: Property?): String {
        val count = actionValue2.value.toInt()
        val actionNum = actionDetail1 % 100
        val targetClause = targetParameter.buildTargetClause()
        return I18N.getString(R.string.Consume_d1_mark_stacks_for_action_d2_on_s3, count, actionNum, targetClause)
    }
}
