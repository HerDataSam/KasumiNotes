package com.github.malitsplus.shizurunotes.data.action

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Property
import java.math.RoundingMode

class NoDamageAction : ActionParameter() {

    enum class NoDamageType(val value: Int) {
        Unknown(0),
        NoDamage(1),
        Dodge(2),
        Physical(3),
        All(4),
        Break(5),
        Magical(6),
        Untargetable(8);

        companion object {
            @JvmStatic
            fun parse(value: Int): NoDamageType {
                return entries.find { it.value == value } ?: Unknown
            }
        }
    }

    private var noDamageType: NoDamageType = NoDamageType.Unknown

    override fun childInit() {
        noDamageType = NoDamageType.parse(actionDetail1)
        actionValues.add(ActionValue(actionValue1, actionValue2, null))
    }

    override fun localizedDetail(level: Int, property: Property?): String {
        val targetClause = targetParameter.buildTargetClause()
        val durationExpr = buildExpression(level, RoundingMode.UNNECESSARY, property)

        return when (noDamageType) {
            NoDamageType.NoDamage, NoDamageType.All, NoDamageType.Untargetable -> I18N.getString(R.string.Make_s1_to_be_invulnerable_for_s2_sec, targetClause, durationExpr)
            NoDamageType.Dodge -> I18N.getString(R.string.Make_s1_to_be_invulnerable_for_s2_sec, targetClause, durationExpr)
            NoDamageType.Physical -> I18N.getString(R.string.Make_s1_to_be_invulnerable_to_physical_damage_for_s2_sec, targetClause, durationExpr)
            NoDamageType.Magical -> I18N.getString(R.string.Make_s1_to_be_invulnerable_to_physical_damage_for_s2_sec, targetClause, durationExpr)
            NoDamageType.Break -> I18N.getString(R.string.Make_s1_to_be_invulnerable_to_break_for_s2_sec, targetClause, durationExpr)
            else -> super.localizedDetail(level, property)
        }
    }
}
