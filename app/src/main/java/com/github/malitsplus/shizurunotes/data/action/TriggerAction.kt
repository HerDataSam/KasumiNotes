package com.github.malitsplus.shizurunotes.data.action

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Property
import kotlin.math.roundToInt

class TriggerAction : ActionParameter() {

    enum class TriggerType(val value: Int) {
        unknown(0),
        dodge(1),
        damage(2),
        hp(3),
        dead(4),
        critical(5),
        criticalWithSummon(6),
        limitTime(7),
        stealthFree(8),
        Break(9),
        dot(10),
        allBreak(11),
        hpReduce(13),
        onHit(14);

        companion object {
            @JvmStatic
            fun parse(value: Int): TriggerType {
                return entries.find { it.value == value } ?: unknown
            }
        }
    }

    private var triggerType: TriggerType = TriggerType.unknown

    override fun childInit() {
        triggerType = TriggerType.parse(actionDetail1)
    }

    override fun localizedDetail(level: Int, property: Property?): String {
        return when (triggerType) {
            TriggerType.hp -> I18N.getString(R.string.Trigger_HP_is_below_d, actionValue3.value.roundToInt())
            TriggerType.limitTime -> I18N.getString(R.string.Trigger_Left_time_is_below_s_sec, actionValue3.value.roundToInt())
            TriggerType.damage -> I18N.getString(R.string.Trigger_d_on_damaged, actionValue1.value.roundToInt())
            TriggerType.dead -> I18N.getString(R.string.Trigger_d_on_dead, actionValue1.value.roundToInt())
            TriggerType.critical -> I18N.getString(R.string.Trigger_d_on_critical_damaged, actionValue1.value.roundToInt())
            TriggerType.stealthFree -> I18N.getString(R.string.Trigger_d_on_stealth, actionValue1.value.roundToInt())
            TriggerType.Break -> I18N.getString(R.string.Trigger_d1_on_break_and_last_for_s2_sec, actionValue1.value.roundToInt(), actionValue3.valueString())
            TriggerType.dot -> I18N.getString(R.string.Trigger_d_on_dot_damaged, actionValue1.value.roundToInt())
            TriggerType.allBreak -> I18N.getString(R.string.Trigger_d_on_all_targets_break, actionValue1.value.roundToInt())
            TriggerType.hpReduce -> I18N.getString(R.string.Trigger_HP_decreased_by_d, actionValue3.value.roundToInt())
            TriggerType.onHit -> I18N.getString(R.string.Trigger_d_on_damaged_probability, actionValue1.value.roundToInt())
            else -> super.localizedDetail(level, property)
        }
    }
}
