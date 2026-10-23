package com.github.malitsplus.shizurunotes.data.action

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Property

class IgnoreDecoyAction : ActionParameter() {
    override fun localizedDetail(level: Int, property: Property?): String {
        return I18N.getString(R.string.Ignore_the_other_units_taunt_when_attacking_s, targetParameter.buildTargetClause())
    }
}
