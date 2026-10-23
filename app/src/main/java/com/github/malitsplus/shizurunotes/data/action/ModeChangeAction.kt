package com.github.malitsplus.shizurunotes.data.action

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Property

class ModeChangeAction : ActionParameter() {

    enum class ModeChangeType(val value: Int) {
        Unknown(0),
        Time(1),
        Energy(2),
        Release(3);

        companion object {
            @JvmStatic
            fun parse(value: Int): ModeChangeType {
                return entries.find { it.value == value } ?: Unknown
            }
        }
    }

    private var modeChangeType: ModeChangeType = ModeChangeType.Unknown

    override fun childInit() {
        modeChangeType = ModeChangeType.parse(actionDetail1)
    }

    override fun localizedDetail(level: Int, property: Property?): String {
        return when (modeChangeType) {
            ModeChangeType.Time -> I18N.getString(R.string.Change_attack_pattern_to_d1_for_s2_sec, actionDetail2, actionValue1.valueString())
            ModeChangeType.Energy -> I18N.getString(R.string.Cost_s1_TP_sec_change_attack_pattern_to_d2_until_TP_is_zero, actionValue1.valueString(), actionDetail2)
            ModeChangeType.Release -> I18N.getString(R.string.Change_attack_pattern_back_to_d_after_effect_over, actionDetail2)
            else -> super.localizedDetail(level, property)
        }
    }
}
