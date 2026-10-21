package com.github.malitsplus.shizurunotes.data.action

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Property
import com.github.malitsplus.shizurunotes.utils.Utils
import java.math.RoundingMode
import java.util.ArrayList

class AttackSealAction : ActionParameter() {

    enum class Condition(val value: Int) {
        unknown(-1),
        damage(1),
        target(2),
        hit(3),
        criticalHit(4),
        miss(5);

        companion object {
            @JvmStatic
            fun parse(value: Int): Condition {
                return entries.find { it.value == value } ?: unknown
            }
        }
    }

    enum class Target(val value: Int) {
        unknown(-1),
        target(0),
        owner(1);

        companion object {
            @JvmStatic
            fun parse(value: Int): Target {
                return entries.find { it.value == value } ?: unknown
            }
        }
    }

    protected var condition: Condition = Condition.unknown
    protected var target: Target = Target.unknown
    protected var durationValues: MutableList<ActionValue> = ArrayList()

    override fun childInit() {
        super.childInit()
        condition = Condition.parse(actionDetail1)
        target = Target.parse(actionDetail3)
        durationValues.add(ActionValue(actionValue3, actionValue4, null))
    }

    override fun localizedDetail(level: Int, property: Property?): String {
        val durationExpr = buildExpression(level, durationValues, RoundingMode.UNNECESSARY, property)
        val targetClause = targetParameter.buildTargetClause()
        val limitVal = Utils.roundDownDouble(actionValue1.value)
        val markIdVal = Utils.roundDownDouble(actionValue2.value)

        return when {
            condition == Condition.hit -> I18N.getString(
                R.string.Make_s1_when_get_one_hit_by_the_caster_gain_one_mark_stack_max_s2_ID_s3_for_s4_sec,
                targetClause, limitVal, markIdVal, durationExpr
            )
            condition == Condition.damage && target == Target.owner -> I18N.getString(
                R.string.Make_s1_when_deal_damage_gain_one_mark_stack_max_s2_ID_s3_for_s4_sec,
                targetClause, limitVal, markIdVal, durationExpr
            )
            condition == Condition.criticalHit && target == Target.owner -> I18N.getString(
                R.string.Make_s1_when_deal_critical_damage_gain_one_mark_stack_max_s2_ID_s3_for_s4_sec,
                targetClause, limitVal, markIdVal, durationExpr
            )
            else -> super.localizedDetail(level, property)
        }
    }
}
