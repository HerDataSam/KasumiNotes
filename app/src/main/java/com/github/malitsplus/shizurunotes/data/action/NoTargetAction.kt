package com.github.malitsplus.shizurunotes.data.action

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Property

class NoTargetAction : ActionParameter() {
    override fun localizedDetail(level: Int, property: Property?): String {
        return I18N.getString(R.string.no_target)
    }
}
