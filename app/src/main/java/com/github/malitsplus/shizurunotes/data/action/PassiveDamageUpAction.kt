package com.github.malitsplus.shizurunotes.data.action

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Property
import java.math.RoundingMode
import java.util.ArrayList

class PassiveDamageUpAction : ActionParameter() {

    private var durationValues: MutableList<ActionValue> = ArrayList()

    override fun childInit() {
        actionValues.add(ActionValue(actionValue1, actionValue2, null))
        durationValues.add(ActionValue(actionValue3, actionValue4, null))
    }

    override fun localizedDetail(level: Int, property: Property?): String {
        val targetClause = targetParameter.buildTargetClause()
        val valExpr = buildExpression(level, property)
        val durationExpr = buildExpression(level, durationValues, RoundingMode.UNNECESSARY, property)
        val limit = if (actionValue2.value > 0) I18N.getString(R.string.max_s_times, actionValue2.value.toInt()) else ""

        val countTypeStr = when (actionDetail1) {
            1 -> I18N.getString(R.string.count_of_debuffs_and_status_ailments)
            in 200..299 -> I18N.getString(R.string.stacks_of_mark_ID_d, actionDetail1 % 200)
            in 2000..2999 -> I18N.getString(R.string.stacks_of_mark_ID_d, actionDetail1 % 2000)
            else -> ""
        }

        return if (countTypeStr.isNotEmpty()) {
            I18N.getString(
                R.string.Increase_damage_taken_by_s1_by_s2_per_s3_for_s4_sec_s5,
                targetClause, actionValue1.valueString(), countTypeStr, durationExpr, limit
            )
        } else {
            I18N.getString(
                R.string.Make_s1_damage_changes_into_s234_times_caps_to_s5_times_dur_s6_sec,
                targetClause, valExpr, "", "", "", durationExpr
            )
        }
    }
}
