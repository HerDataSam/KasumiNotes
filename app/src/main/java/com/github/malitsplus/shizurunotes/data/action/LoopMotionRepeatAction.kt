package com.github.malitsplus.shizurunotes.data.action

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Property

class LoopMotionRepeatAction : ActionParameter() {
    override fun localizedDetail(level: Int, property: Property?): String {
        return I18N.getString(
            R.string.Trigger_action_d1_on_target_s2,
            actionDetail1 % 10,
            targetParameter.buildTargetClause()
        )
    }
}
