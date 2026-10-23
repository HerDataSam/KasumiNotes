package com.github.malitsplus.shizurunotes.data.action

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Property

class IFExistsFieldForAllAction : ActionParameter() {
    override fun localizedDetail(level: Int, property: Property?): String {
        return I18N.getString(
            R.string.Condition_if_the_specific_field_exists_then_use_d,
            actionDetail1 % 10
        )
    }
}
