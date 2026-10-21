package com.github.malitsplus.shizurunotes.data.action

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Property
import com.github.malitsplus.shizurunotes.utils.Utils
import kotlin.math.abs

class SealV2Action : ActionParameter() {
    override fun localizedDetail(level: Int, property: Property?): String {
        val count = abs(actionDetail2)
        val limit = Utils.roundDownDouble(actionValue1.value)
        val duration = Utils.roundDouble(actionValue3.value)
        val targetClause = targetParameter.buildTargetClause()

        return if (actionDetail2 >= 0) {
            I18N.getString(
                R.string.Add_s1_mark_stacks_max_s2_ID_s3_on_s4_for_s5_sec,
                count.toString(), limit, actionDetail1.toString(), targetClause, duration
            )
        } else {
            I18N.getString(
                R.string.Remove_s1_mark_stacks_ID_s2_on_s3,
                count.toString(), actionDetail1.toString(), targetClause
            )
        }
    }
}
