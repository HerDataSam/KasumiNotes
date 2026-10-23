package com.github.malitsplus.shizurunotes.data.action

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Property

class ChangePatternAction : ActionParameter() {
    override fun localizedDetail(level: Int, property: Property?): String {
        return when (actionDetail1) {
            1 -> I18N.getString(R.string.Change_attack_pattern_to_d1_for_s2_sec, actionDetail2, actionValue1.valueString())
            else -> super.localizedDetail(level, property)
        }
    }
}
