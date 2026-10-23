package com.github.malitsplus.shizurunotes.data.action

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Property
import com.github.malitsplus.shizurunotes.data.PropertyKey

class HealAction : ActionParameter() {

    private var healClass: ClassModifier = ClassModifier.Unknown
    private var percentModifier: PercentModifier = PercentModifier.Number

    override fun childInit() {
        healClass = ClassModifier.parse(actionDetail1)
        percentModifier = PercentModifier.parse(actionValue1.value.toInt())

        when (healClass) {
            ClassModifier.Magical -> actionValues.add(ActionValue(actionValue2, actionValue3, PropertyKey.magicStr))
            ClassModifier.Physical -> actionValues.add(ActionValue(actionValue2, actionValue3, PropertyKey.atk))
            else -> {}
        }
    }

    override fun localizedDetail(level: Int, property: Property?): String {
        val targetClause = targetParameter.buildTargetClause()
        val expr = buildExpression(level, null, null, property, true, false, false, ClassModifier.Unknown, false)

        return I18N.getString(
            R.string.Restore_s1_s2_s3_HP,
            targetClause, expr, percentModifier.description()
        )
    }
}
