package com.github.malitsplus.shizurunotes.data.action

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Property

class KnockAction : ActionParameter() {

    enum class KnockType(val value: Int) {
        Unknown(0),
        Upwards(1),
        Backwards(2),
        DragForward(3),
        PullForward(4),
        KnockBack(5);

        companion object {
            @JvmStatic
            fun parse(value: Int): KnockType {
                return entries.find { it.value == value } ?: Unknown
            }
        }
    }

    private var knockType: KnockType = KnockType.Unknown

    override fun childInit() {
        knockType = KnockType.parse(actionDetail1)
        actionValues.add(ActionValue(actionValue1, actionValue2, null))
    }

    override fun localizedDetail(level: Int, property: Property?): String {
        val targetClause = targetParameter.buildTargetClause()
        val valExpr = buildExpression(level, property)

        return when (knockType) {
            KnockType.Upwards -> I18N.getString(R.string.Knock_s1_up_d2, targetClause, valExpr.toIntOrNull() ?: 0)
            KnockType.Backwards, KnockType.KnockBack -> I18N.getString(R.string.Knock_s1_away_s2, targetClause, valExpr)
            KnockType.DragForward -> I18N.getString(R.string.Knock_s1_away_s2, targetClause, valExpr)
            KnockType.PullForward -> I18N.getString(R.string.Knock_s1_away_s2, targetClause, valExpr)
            else -> super.localizedDetail(level, property)
        }
    }
}
