package com.github.malitsplus.shizurunotes.data.action

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Property
import com.github.malitsplus.shizurunotes.utils.Utils

class CountDownAction : ActionParameter() {
    override fun localizedDetail(level: Int, property: Property?): String {
        return I18N.getString(
            R.string.Set_a_countdown_timer_on_s1_trigger_effect_d2_after_s3_sec,
            targetParameter.buildTargetClause(),
            actionDetail2 % 10,
            Utils.roundDouble(actionValue1.value)
        )
    }
}
