package com.github.malitsplus.shizurunotes.data.action

import com.github.malitsplus.shizurunotes.data.Property

class DamageChargeAction : ActionParameter() {
    override fun childInit() {
        actionValues.add(ActionValue(actionValue1, actionValue2, null))
    }

    override fun localizedDetail(level: Int, property: Property?): String {
        return super.localizedDetail(level, property)
    }
}
