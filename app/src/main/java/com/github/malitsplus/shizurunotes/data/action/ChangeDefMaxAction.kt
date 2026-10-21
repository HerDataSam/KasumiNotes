package com.github.malitsplus.shizurunotes.data.action

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Property

class ChangeDefMaxAction : ActionParameter() {
    override fun localizedDetail(level: Int, property: Property?): String {
        val targetClause = targetParameter.buildTargetClause()
        return I18N.getString(R.string.Harmonize_defense_cap_for_s1, targetClause)
    }
}
