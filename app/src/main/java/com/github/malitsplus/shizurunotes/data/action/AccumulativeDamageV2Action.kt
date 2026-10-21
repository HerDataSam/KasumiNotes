package com.github.malitsplus.shizurunotes.data.action

import com.github.malitsplus.shizurunotes.data.Property

class AccumulativeDamageV2Action : ActionParameter() {
    override fun childInit() {
        actionValues.add(ActionValue(actionValue2, actionValue3, null))
    }

    override fun localizedDetail(level: Int, property: Property?): String {
        return super.localizedDetail(level, property)
    }
}
