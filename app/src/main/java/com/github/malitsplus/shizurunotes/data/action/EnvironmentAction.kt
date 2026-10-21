package com.github.malitsplus.shizurunotes.data.action

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Property
import com.github.malitsplus.shizurunotes.utils.Utils

class EnvironmentAction : ActionParameter() {
    override fun localizedDetail(level: Int, property: Property?): String {
        val duration = Utils.roundDouble(actionValue1.value)
        return I18N.getString(R.string.Field_environment_effect_d1_for_s2_sec, actionDetail2, duration)
    }
}
