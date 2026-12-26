package com.github.malitsplus.shizurunotes.data.action

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Property
import com.github.malitsplus.shizurunotes.data.PropertyKey
import java.math.RoundingMode
import java.util.ArrayList

open class AuraAction : ActionParameter() {

    enum class AuraType(val value: Int) {
        none(-1),
        maxHP(0),
        atk(1),
        def(2),
        magicStr(3),
        magicDef(4),
        dodge(5),
        physicalCritical(6),
        magicalCritical(7),
        energyRecoverRate(8),
        lifeSteal(9),
        moveSpeed(10),
        physicalCriticalDamage(11),
        magicalCriticalDamage(12),
        accuracy(13),
        receivedCriticalDamage(14),
        receivedDamage(15),
        receivedPhysicalDamage(16),
        receivedMagicalDamage(17),
        physicalDamage(18),
        magicDamage(19),
        buffEffect(20);

        companion object {
            @JvmStatic
            fun parse(value: Int): AuraType {
                return entries.find { it.value == value } ?: none
            }
        }

        fun description(): String {
            return when (this) {
                atk -> PropertyKey.atk.description()
                def -> PropertyKey.def.description()
                magicStr -> PropertyKey.magicStr.description()
                magicDef -> PropertyKey.magicDef.description()
                dodge -> PropertyKey.dodge.description()
                physicalCritical -> PropertyKey.physicalCritical.description()
                magicalCritical -> PropertyKey.magicCritical.description()
                energyRecoverRate -> PropertyKey.energyRecoveryRate.description()
                lifeSteal -> PropertyKey.lifeSteal.description()
                moveSpeed -> I18N.getString(R.string.Move_Speed)
                physicalCriticalDamage -> I18N.getString(R.string.Physical_Critical_Damage)
                magicalCriticalDamage -> I18N.getString(R.string.Magical_Critical_Damage)
                accuracy -> PropertyKey.accuracy.description()
                receivedCriticalDamage -> I18N.getString(R.string.Received_Critical_Damage)
                receivedDamage -> I18N.getString(R.string.received_damage)
                receivedPhysicalDamage -> I18N.getString(R.string.received_physical_damage)
                receivedMagicalDamage -> I18N.getString(R.string.received_magical_damage)
                maxHP -> I18N.getString(R.string.max_HP)
                physicalDamage -> I18N.getString(R.string.physical_damage)
                magicDamage -> I18N.getString(R.string.magic_damage)
                buffEffect -> I18N.getString(R.string.buff_effect)
                else -> ""
            }
        }
    }

    enum class AuraActionType {
        raise,
        reduce;

        companion object {
            @JvmStatic
            fun parse(value: Int): AuraActionType {
                return if (value % 10 == 1) reduce else raise
            }
        }

        fun description(): String {
            return when (this) {
                raise -> I18N.getString(R.string.Raise)
                reduce -> I18N.getString(R.string.Reduce)
            }
        }

        fun toggle(): AuraActionType {
            return when (this) {
                raise -> reduce
                reduce -> raise
            }
        }
    }

    enum class BreakType(val value: Int) {
        Unknown(-1),
        Normal(1),
        Break(2);

        companion object {
            @JvmStatic
            fun parse(value: Int): BreakType {
                return entries.find { it.value == value } ?: Unknown
            }
        }
    }

    @JvmField protected var percentModifier: PercentModifier = PercentModifier.Number
    @JvmField protected var roundingMode: RoundingMode = RoundingMode.UP
    @JvmField protected var durationValues: MutableList<ActionValue> = ArrayList()
    @JvmField protected var auraActionType: AuraActionType = AuraActionType.raise
    @JvmField protected var auraType: AuraType = AuraType.none
    @JvmField protected var breakType: BreakType = BreakType.Unknown
    @JvmField protected var isConstant: Boolean = false

    override fun childInit() {
        // Only buffs have a percentage of the current value
        percentModifier = if (actionValue1.value.toInt() == 3) PercentModifier.CurrentPercent
        else PercentModifier.parse(actionValue1.value.toInt())
        actionValues.add(ActionValue(actionValue2, actionValue3, null))
        durationValues.add(ActionValue(actionValue4, actionValue5, null))
        auraActionType = AuraActionType.parse(actionDetail1)
        auraType = AuraType.parse(actionDetail1 % 1000 / 10)
        if (actionDetail1 / 1000 == 1) {
            isConstant = true
        }
        breakType = BreakType.parse(actionDetail2)
        if (auraType == AuraType.receivedCriticalDamage ||
            auraType == AuraType.receivedMagicalDamage ||
            auraType == AuraType.receivedPhysicalDamage ||
            auraType == AuraType.receivedDamage
        ) {
            auraActionType = auraActionType.toggle()
            percentModifier = PercentModifier.Percent
        }
    }

    override fun localizedDetail(level: Int, property: Property?): String {
        var extraDesc = ""
        if (isConstant) {
            extraDesc += I18N.getString(R.string.this_buff_is_constant)
        }
        if (actionValue7.value.toInt() == 2) {
            extraDesc += I18N.getString(R.string.this_buff_cannot_be_dispelled)
        }

        return when (breakType) {
            BreakType.Break -> I18N.getString(
                R.string.s1_s2_s3_s4_s5_during_break,
                auraActionType.description(),
                targetParameter.buildTargetClause(),
                buildExpression(level, roundingMode, property),
                percentModifier.description(),
                auraType.description()
            )
            else -> I18N.getString(
                R.string.s1_s2_s3_s4_s5_for_s6_sec_s7,
                auraActionType.description(),
                targetParameter.buildTargetClause(),
                buildExpression(level, roundingMode, property),
                percentModifier.description(),
                auraType.description(),
                buildExpression(level, durationValues, RoundingMode.UNNECESSARY, property),
                extraDesc
            )
        }
    }
}
