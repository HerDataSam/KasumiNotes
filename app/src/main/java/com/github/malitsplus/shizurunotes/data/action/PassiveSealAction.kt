package com.github.malitsplus.shizurunotes.data.action

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Property
import java.math.RoundingMode
import java.util.ArrayList

class PassiveSealAction : ActionParameter() {

    protected enum class EPassiveTiming(val value: Int) {
        Unknown(-1),
        Buff(1),
        Damage(2);

        companion object {
            @JvmStatic
            fun parse(value: Int): EPassiveTiming {
                return entries.find { it.value == value } ?: Unknown
            }
        }

        fun description(): String {
            return when (this) {
                Buff -> I18N.getString(R.string.buffs)
                Damage -> I18N.getString(R.string.damage)
                else -> I18N.getString(R.string.Unknown)
            }
        }
    }

    protected enum class ESealTarget(val value: Int) {
        Unknown(-1),
        Self(0);

        companion object {
            @JvmStatic
            fun parse(value: Int): ESealTarget {
                return entries.find { it.value == value } ?: Unknown
            }
        }

        fun description(): String {
            return when (this) {
                Self -> I18N.getString(R.string.self)
                else -> I18N.getString(R.string.Unknown)
            }
        }
    }

    protected var sealNumLimit: Int = 0
    protected var sealDuration: MutableList<ActionValue> = ArrayList()
    protected var lifeTime: MutableList<ActionValue> = ArrayList()
    protected var passiveTiming: EPassiveTiming = EPassiveTiming.Unknown
    protected var sealTarget: ESealTarget = ESealTarget.Unknown

    override fun childInit() {
        sealNumLimit = actionValue1.value.toInt()
        sealDuration.add(ActionValue(actionValue3, actionValue4, null))
        lifeTime.add(ActionValue(actionValue5, actionValue6, null))
        passiveTiming = EPassiveTiming.parse(actionDetail1)
        sealTarget = ESealTarget.parse(actionDetail3)
    }

    override fun localizedDetail(level: Int, property: Property?): String {
        return I18N.getString(
            R.string.Passive_Whenever_s1_get_s2_seals_s3_with_d4_marks_id_d5_for_s6_sec_caps_at_d7_This_passive_skill_will_listen_for_s8_sec,
            targetParameter.buildTargetClause(),
            passiveTiming.description(),
            sealTarget.description(),
            actionDetail2,
            actionValue2.value.toInt(),
            buildExpression(level, sealDuration, RoundingMode.UNNECESSARY, property),
            actionValue1.value.toInt(),
            buildExpression(level, lifeTime, RoundingMode.UNNECESSARY, property)
        )
    }
}
