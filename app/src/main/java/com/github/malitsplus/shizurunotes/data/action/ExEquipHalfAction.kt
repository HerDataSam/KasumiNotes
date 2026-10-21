package com.github.malitsplus.shizurunotes.data.action

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Property
import com.github.malitsplus.shizurunotes.utils.Utils

class ExEquipHalfAction : ActionParameter() {
    override fun localizedDetail(level: Int, property: Property?): String {
        val duration = Utils.roundDouble(actionValue3.value)
        return I18N.getString(R.string.EX_equipment_passive_s1_sec, duration)
    }
}
