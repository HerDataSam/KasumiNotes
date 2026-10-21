package com.github.malitsplus.shizurunotes.data.action

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Property

class CopyAtkAction : ActionParameter() {
    override fun localizedDetail(level: Int, property: Property?): String {
        val actionNum = actionDetail2 % 100
        val targetClause = targetParameter.buildTargetClause()
        return I18N.getString(R.string.Copy_ATK_of_s1_for_action_d2, targetClause, actionNum)
    }
}
