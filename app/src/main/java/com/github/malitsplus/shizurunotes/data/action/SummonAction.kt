package com.github.malitsplus.shizurunotes.data.action

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Property
import kotlin.math.abs

class SummonAction : ActionParameter() {

    override fun childInit() {
        actionValues.add(ActionValue(actionValue1, actionValue2, null))
    }

    override fun localizedDetail(level: Int, property: Property?): String {
        val minionId = actionDetail2
        val targetClause = targetParameter.buildTargetClause()
        val distValue = if (actionValue7.value != 0.0) actionValue7.value.toInt() else actionValue3.value.toInt()

        return when {
            distValue > 0 -> I18N.getString(R.string.At_d1_in_front_of_s2_summon_a_minion_id_d3, distValue, targetClause, minionId)
            distValue < 0 -> I18N.getString(R.string.At_d1_behind_of_s2_summon_a_minion_id_d3, abs(distValue), targetClause, minionId)
            else -> I18N.getString(R.string.At_the_position_of_s1_summon_a_minion_id_d2, targetClause, minionId)
        }
    }
}
