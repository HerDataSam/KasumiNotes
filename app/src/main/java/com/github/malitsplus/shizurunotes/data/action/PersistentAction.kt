package com.github.malitsplus.shizurunotes.data.action

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Property
import com.github.malitsplus.shizurunotes.utils.Utils

class PersistentAction : ActionParameter() {
    override fun localizedDetail(level: Int, property: Property?): String {
        val targetClause = targetParameter.buildTargetClause()
        val duration = Utils.roundDouble(actionValue1.value)
        return I18N.getString(R.string.Grant_persistent_status_to_s1_for_s2_sec, targetClause, duration)
    }
}
