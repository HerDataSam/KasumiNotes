package com.github.malitsplus.shizurunotes.data.action

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Property
import com.github.malitsplus.shizurunotes.utils.Utils

class TransferDamageAction : ActionParameter() {
    override fun localizedDetail(level: Int, property: Property?): String {
        val targetClause = targetParameter.buildTargetClause()
        val duration = Utils.roundDouble(actionValue3.value)
        return I18N.getString(R.string.Transfer_damage_taken_by_s1_for_s2_sec, targetClause, duration)
    }
}
