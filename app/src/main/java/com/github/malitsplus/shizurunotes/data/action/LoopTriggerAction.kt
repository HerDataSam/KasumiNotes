package com.github.malitsplus.shizurunotes.data.action

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Property

class LoopTriggerAction : ActionParameter() {

    enum class TriggerType(val value: Int) {
        Unknown(0),
        Damage(1),
        Hp(2);

        companion object {
            @JvmStatic
            fun parse(value: Int): TriggerType {
                return entries.find { it.value == value } ?: Unknown
            }
        }
    }

    private var triggerType: TriggerType = TriggerType.Unknown

    override fun childInit() {
        triggerType = TriggerType.parse(actionDetail1)
        actionValues.add(ActionValue(actionValue1, actionValue2, null))
    }

    override fun localizedDetail(level: Int, property: Property?): String {
        val targetClause = targetParameter.buildTargetClause()

        return when (triggerType) {
            TriggerType.Damage -> I18N.getString(
                R.string.Trigger_action_d1_on_target_s2,
                actionDetail2 % 10, targetClause
            )
            else -> super.localizedDetail(level, property)
        }
    }
}
