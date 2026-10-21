package com.github.malitsplus.shizurunotes.data.action

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Property
import com.github.malitsplus.shizurunotes.utils.Utils

class BuffDotAction : ActionParameter() {
    override fun localizedDetail(level: Int, property: Property?): String {
        val targetClause = targetParameter.buildTargetClause()
        val percent = (actionValue1.value / 100).toInt()
        val duration = Utils.roundDouble(actionValue2.value)
        return I18N.getString(R.string.Enhance_DOT_damage_of_s1_by_s2_percent_for_s3_sec, targetClause, percent, duration)
    }
}
