package com.github.malitsplus.shizurunotes.data.action

import com.github.malitsplus.shizurunotes.utils.withoutNoise
import android.annotation.SuppressLint
import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Property
import com.github.malitsplus.shizurunotes.data.PropertyKey
import com.github.malitsplus.shizurunotes.data.Skill
import com.github.malitsplus.shizurunotes.user.UserSettings
import java.math.BigDecimal
import java.math.RoundingMode
import java.util.ArrayList

enum class PercentModifier {
    Percent,
    CurrentPercent,
    Number;

    fun description(): String {
        return when (this) {
            Percent -> "%"
            CurrentPercent -> I18N.getString(R.string.percent_of_current_value)
            else -> ""
        }
    }

    companion object {
        @JvmStatic
        fun parse(value: Int): PercentModifier {
            return when (value) {
                2 -> Percent
                else -> Number
            }
        }
    }
}

enum class ClassModifier(val value: Int) {
    Unknown(0),
    Physical(1),
    Magical(2),
    InevitablePhysical(3);

    fun description(): String {
        return when (this) {
            Magical -> I18N.getString(R.string.magical)
            Physical -> I18N.getString(R.string.physical)
            InevitablePhysical -> I18N.getString(R.string.inevitable_physical)
            else -> I18N.getString(R.string.unknown)
        }
    }

    companion object {
        @JvmStatic
        fun parse(value: Int): ClassModifier {
            return entries.find { it.value == value } ?: Unknown
        }
    }
}

enum class CriticalModifier(val value: Int) {
    Normal(0),
    Critical(1);

    companion object {
        @JvmStatic
        fun parse(value: Int): CriticalModifier {
            return when (value) {
                1 -> Critical
                else -> Normal
            }
        }
    }
}

enum class EActionValue {
    Value1,
    Value2,
    Value3,
    Value4,
    Value5,
    Value6,
    Value7,
    ValueNull;

    fun description(): String {
        return when (this) {
            Value1 -> I18N.getString(R.string.value1)
            Value2 -> I18N.getString(R.string.value2)
            Value3 -> I18N.getString(R.string.value3)
            Value4 -> I18N.getString(R.string.value4)
            Value5 -> I18N.getString(R.string.value5)
            Value6 -> I18N.getString(R.string.value6)
            Value7 -> I18N.getString(R.string.value7)
            else -> "NULL"
        }
    }
}

typealias eActionValue = EActionValue

class DoubleValue(
    @JvmField var value: Double,
    @JvmField var index: EActionValue
) {
    @JvmField var description: String = index.description()

    fun valueString(): String {
        return value.withoutNoise().toString()
    }

    fun multiply(m: Double): DoubleValue {
        value *= m
        return this
    }
}

/***
 * Value of an action at a skill level. Boss damage is above the range of Int
 * @param stat stat that the value is multiplied with, null = none
 */
internal fun skillValue(initial: String, perLevel: String, level: Int, stat: Double?): BigDecimal {
    val value = BigDecimal(initial).add(BigDecimal(perLevel).multiply(BigDecimal(level)))
    return if (stat == null) value else value.multiply(BigDecimal.valueOf(stat))
}

internal fun BigDecimal.wholeText(roundingMode: RoundingMode): String = setScale(0, roundingMode).toPlainString()

open class ActionValue {
    @JvmField var initial: String? = null
    @JvmField var perLevel: String? = null
    @JvmField var key: PropertyKey? = null
    @JvmField var initialValue: DoubleValue? = null
    @JvmField var perLevelValue: DoubleValue? = null

    constructor(initial: DoubleValue, perLevel: DoubleValue, key: PropertyKey?) {
        this.initialValue = initial
        this.perLevelValue = perLevel
        this.initial = initial.value.toString()
        this.perLevel = perLevel.value.toString()
        this.key = key
    }

    constructor(
        initial: Double,
        perLevel: Double,
        vInitial: EActionValue,
        vPerLevel: EActionValue,
        key: PropertyKey?
    ) {
        this.initialValue = DoubleValue(initial, vInitial)
        this.perLevelValue = DoubleValue(perLevel, vPerLevel)
        this.initial = initial.toString()
        this.perLevel = perLevel.toString()
        this.key = key
    }
}

open class ActionParameter {
    @JvmField var isEnemySkill: Boolean = false
    @JvmField var dependActionId: Int = 0
    @JvmField var childrenAction: List<Skill.Action>? = null
    @JvmField var enemyProperty: Property? = null
    @JvmField var actionId: Int = 0
    @JvmField var classId: Int = 0
    @JvmField var rawActionType: Int = 0
    @JvmField var actionDetail1: Int = 0
    @JvmField var actionDetail2: Int = 0
    @JvmField var actionDetail3: Int = 0
    @JvmField var actionDetails: ArrayList<Int> = ArrayList()
    @JvmField var actionValue1: DoubleValue = DoubleValue(0.0, EActionValue.ValueNull)
    @JvmField var actionValue2: DoubleValue = DoubleValue(0.0, EActionValue.ValueNull)
    @JvmField var actionValue3: DoubleValue = DoubleValue(0.0, EActionValue.ValueNull)
    @JvmField var actionValue4: DoubleValue = DoubleValue(0.0, EActionValue.ValueNull)
    @JvmField var actionValue5: DoubleValue = DoubleValue(0.0, EActionValue.ValueNull)
    @JvmField var actionValue6: DoubleValue = DoubleValue(0.0, EActionValue.ValueNull)
    @JvmField var actionValue7: DoubleValue = DoubleValue(0.0, EActionValue.ValueNull)
    @JvmField var rawActionValues: ArrayList<Double> = ArrayList()
    @JvmField var actionType: ActionType = ActionType.Unknown
    @JvmField var targetParameter: TargetParameter = TargetParameter(0, 0, 0, 0, 0, 0, null)

    @JvmField
    protected var actionValues: MutableList<ActionValue> = ArrayList()

    fun getActionValues(): MutableList<ActionValue> {
        return actionValues
    }

    fun setActionValues(actionValues: MutableList<ActionValue>) {
        this.actionValues = actionValues
    }

    fun init(
        isEnemySkill: Boolean,
        actionId: Int,
        dependActionId: Int,
        classId: Int,
        actionType: Int,
        actionDetail1: Int,
        actionDetail2: Int,
        actionDetail3: Int,
        actionValue1: Double,
        actionValue2: Double,
        actionValue3: Double,
        actionValue4: Double,
        actionValue5: Double,
        actionValue6: Double,
        actionValue7: Double,
        targetAssignment: Int,
        targetArea: Int,
        targetRange: Int,
        targetType: Int,
        targetNumber: Int,
        targetCount: Int,
        dependAction: Skill.Action?,
        childrenAction: List<Skill.Action>?
    ): ActionParameter {
        this.isEnemySkill = isEnemySkill
        this.actionId = actionId
        this.dependActionId = dependActionId
        this.classId = classId
        this.rawActionType = actionType
        this.actionType = ActionType.parse(actionType)
        this.actionDetail1 = actionDetail1
        this.actionDetail2 = actionDetail2
        this.actionDetail3 = actionDetail3
        if (actionDetail1 != 0) actionDetails.add(actionDetail1)
        if (actionDetail2 != 0) actionDetails.add(actionDetail2)
        if (actionDetail3 != 0) actionDetails.add(actionDetail3)
        this.actionValue1 = DoubleValue(actionValue1, EActionValue.Value1)
        this.actionValue2 = DoubleValue(actionValue2, EActionValue.Value2)
        this.actionValue3 = DoubleValue(actionValue3, EActionValue.Value3)
        this.actionValue4 = DoubleValue(actionValue4, EActionValue.Value4)
        this.actionValue5 = DoubleValue(actionValue5, EActionValue.Value5)
        this.actionValue6 = DoubleValue(actionValue6, EActionValue.Value6)
        this.actionValue7 = DoubleValue(actionValue7, EActionValue.Value7)
        if (actionValue1 != 0.0) rawActionValues.add(actionValue1)
        if (actionValue2 != 0.0) rawActionValues.add(actionValue2)
        if (actionValue3 != 0.0) rawActionValues.add(actionValue3)
        if (actionValue4 != 0.0) rawActionValues.add(actionValue4)
        if (actionValue5 != 0.0) rawActionValues.add(actionValue5)
        if (actionValue6 != 0.0) rawActionValues.add(actionValue6)
        if (actionValue7 != 0.0) rawActionValues.add(actionValue7)
        if (childrenAction != null) {
            this.childrenAction = childrenAction
        }
        targetParameter = TargetParameter(
            targetAssignment,
            targetNumber,
            targetType,
            targetRange,
            targetArea,
            targetCount,
            dependAction
        )
        childInit()
        return this
    }

    protected open fun childInit() {}

    private fun bracesIfNeeded(content: String): String {
        return if (content.contains("+")) String.format("(%s)", content) else content
    }

    open fun localizedDetail(level: Int, property: Property?, enemyProperty: Property?): String {
        this.enemyProperty = enemyProperty
        return localizedDetail(level, property)
    }

    open fun localizedDetail(level: Int, property: Property?): String {
        if (rawActionType == 0) {
            return I18N.getString(R.string.no_effect)
        }
        return I18N.getString(
            R.string.Unknown_effect_d1_to_s2_with_details_s3_values_s4,
            rawActionType,
            targetParameter.buildTargetClause(),
            actionDetails.toString(),
            rawActionValues.map { it.withoutNoise() }.toString()
        )
    }

    fun buildExpression(level: Int, property: Property?): String {
        return buildExpression(level, actionValues, null, property, false, false, false, ClassModifier.Unknown, false)
    }

    fun buildExpression(level: Int, roundingMode: RoundingMode?, property: Property?): String {
        return buildExpression(level, actionValues, roundingMode, property, false, false, false, ClassModifier.Unknown, false)
    }

    fun buildExpression(level: Int, actionValues: List<ActionValue>?, roundingMode: RoundingMode?, property: Property?): String {
        return buildExpression(level, actionValues, roundingMode, property, false, false, false, ClassModifier.Unknown, false)
    }

    @SuppressLint("DefaultLocale")
    fun buildExpression(
        level: Int,
        actionValuesParam: List<ActionValue>?,
        roundingModeParam: RoundingMode?,
        propertyParam: Property?,
        isHealing: Boolean,
        isSelfTPRestoring: Boolean,
        isDamageAction: Boolean,
        damageClass: ClassModifier,
        hasBracesIfNeeded: Boolean
    ): String {
        val actionValues = actionValuesParam ?: this.actionValues
        val roundingMode = roundingModeParam ?: RoundingMode.DOWN
        val property = propertyParam ?: Property()

        var equation = ""
        if (UserSettings.get().getExpression() == UserSettings.EXPRESSION_EXPRESSION) {
            val expression = StringBuilder()
            for (value in actionValues) {
                val part = StringBuilder()
                if (value.initial != null && value.perLevel != null) {
                    val initialValue = value.initial!!.toDouble()
                    val perLevelValue = value.perLevel!!.toDouble()
                    if (initialValue == 0.0 && perLevelValue == 0.0) {
                        continue
                    } else if (initialValue == 0.0) {
                        part.append(String.format("%s * %s (%d)", perLevelValue.withoutNoise(), I18N.getString(R.string.SLv), level))
                    } else if (perLevelValue == 0.0) {
                        if (actionValues.size == 1) {
                            part.append(" ")
                        } else if (value.key == null && roundingMode != RoundingMode.UNNECESSARY) {
                            val bigDecimal = BigDecimal(initialValue)
                            part.append(bigDecimal.wholeText(roundingMode))
                        } else {
                            part.append(initialValue.withoutNoise())
                        }
                    } else {
                        part.append(String.format("%s + %s * %s (%d)", initialValue.withoutNoise(), perLevelValue.withoutNoise(), I18N.getString(R.string.SLv), level))
                    }
                    if (value.key != null) {
                        if (initialValue == 0.0 && perLevelValue == 0.0) {
                            continue
                        } else if (initialValue == 0.0 || perLevelValue == 0.0) {
                            part.append(String.format(" * %s (%d)", value.key!!.description(), property.getItem(value.key).toLong()))
                        } else {
                            part.insert(0, "(")
                            part.append(String.format(") * %s (%d)", value.key!!.description(), property.getItem(value.key).toLong()))
                        }
                    }
                }
                if (part.isNotEmpty()) {
                    expression.append(part).append(" + ")
                }
            }
            // The calculated value follows, also when all coefficients are 0
            if (expression.isNotEmpty()) {
                expression.delete(expression.lastIndexOf(" +"), expression.length)
                equation = if (hasBracesIfNeeded) bracesIfNeeded(expression.toString()) else expression.toString()
                if (!(actionValues.size == 1 && actionValues[0].perLevel!!.toDouble() == 0.0)) {
                    equation += " = "
                } else {
                    equation = ""
                }
            }
        } else if (UserSettings.get().getExpression() == UserSettings.EXPRESSION_ORIGINAL) {
            val expression = StringBuilder()
            for (value in actionValues) {
                val part = StringBuilder()
                if (value.initial != null && value.perLevel != null) {
                    val initialValue = value.initial!!.toDouble()
                    val perLevelValue = value.perLevel!!.toDouble()
                    if (initialValue == 0.0 && perLevelValue == 0.0) {
                        continue
                    } else if (initialValue == 0.0) {
                        part.append(String.format("##%s##%s * %s (%d)", value.perLevelValue!!.description, perLevelValue.withoutNoise(), I18N.getString(R.string.SLv), level))
                    } else if (perLevelValue == 0.0) {
                        if (actionValues.size == 1) {
                            part.append(String.format("##%s##", value.initialValue!!.description))
                        } else if (value.key == null && roundingMode != RoundingMode.UNNECESSARY) {
                            val bigDecimal = BigDecimal(initialValue)
                            part.append(String.format("##%s##%s", value.initialValue!!.description, bigDecimal.wholeText(roundingMode)))
                        } else {
                            part.append(String.format("##%s##%s", value.initialValue!!.description, initialValue.withoutNoise()))
                        }
                    } else {
                        part.append(String.format("##%s##%s + ##%s##%s * %s (%d)", value.initialValue!!.description, initialValue.withoutNoise(), value.perLevelValue!!.description, perLevelValue.withoutNoise(), I18N.getString(R.string.SLv), level))
                    }
                    if (value.key != null) {
                        if (initialValue == 0.0 && perLevelValue == 0.0) {
                            continue
                        } else if (initialValue == 0.0 || perLevelValue == 0.0) {
                            part.append(String.format(" * %s (%d)", value.key!!.description(), property.getItem(value.key).toLong()))
                        } else {
                            part.insert(0, "(")
                            part.append(String.format(") * %s (%d)", value.key!!.description(), property.getItem(value.key).toLong()))
                        }
                    }
                }
                if (part.isNotEmpty()) {
                    expression.append(part).append(" + ")
                }
            }
            // The calculated value follows, also when all coefficients are 0
            if (expression.isNotEmpty()) {
                expression.delete(expression.lastIndexOf(" +"), expression.length)
                equation = if (hasBracesIfNeeded) bracesIfNeeded(expression.toString()) else expression.toString()
                if (!(actionValues.size == 1 && actionValues[0].perLevel!!.toDouble() == 0.0)) {
                    equation += " = "
                }
            }
        }
        var fixedValue = BigDecimal("0.0")
        for (value in actionValues) {
            val part = if (value.initial != null && value.perLevel != null)
                skillValue(value.initial!!, value.perLevel!!, level, value.key?.let { property.getItem(it) })
            else BigDecimal.ZERO
            fixedValue = fixedValue.add(part)
        }

        if (roundingMode == RoundingMode.UNNECESSARY) {
            return equation + fixedValue.withoutNoise().stripTrailingZeros().toPlainString()
        }

        return equation + fixedValue.wholeText(roundingMode)
    }

    companion object {
        @JvmStatic
        fun type(rawType: Int): ActionParameter {
            return when (rawType) {
                1 -> DamageAction()
                2 -> MoveAction()
                3 -> KnockAction()
                4 -> HealAction()
                5 -> CureAction()
                6 -> BarrierAction()
                7 -> ReflexiveAction()
                8, 9, 12, 13 -> AilmentAction()
                10 -> AuraAction()
                11 -> CharmAction()
                14 -> ModeChangeAction()
                15 -> SummonAction()
                16 -> ChangeEnergyAction()
                17 -> TriggerAction()
                18 -> DamageChargeAction()
                19 -> ChargeAction()
                20 -> DecoyAction()
                21 -> NoDamageAction()
                22 -> ChangePatternAction()
                23 -> IfForChildrenAction()
                24 -> RevivalAction()
                25 -> ContinuousAttackAction()
                26 -> AdditiveAction()
                27 -> MultipleAction()
                28 -> IfForAllAction()
                29 -> SearchAreaChangeAction()
                30 -> DestroyAction()
                31 -> ContinuousAttackNearbyAction()
                32 -> EnchantLifeStealAction()
                33 -> EnchantStrikeBackAction()
                34 -> AccumulativeDamageAction()
                35 -> SealAction()
                36 -> AttackFieldAction()
                37 -> HealFieldAction()
                38 -> ChangeParameterFieldAction()
                39 -> AbnormalStateFieldAction()
                40 -> ChangeSpeedFieldAction()
                41 -> UBChangeTimeAction()
                42 -> LoopTriggerAction()
                43 -> IfHasTargetAction()
                44 -> WaveStartIdleAction()
                45 -> SkillExecCountAction()
                46 -> RatioDamageAction()
                47 -> UpperLimitAttackAction()
                48 -> RegenerationAction()
                49 -> DispelAction()
                50 -> ChannelAction()
                51 -> DivisionAction()
                52 -> ChangeBodyWidthAction()
                53 -> IFExistsFieldForAllAction()
                54 -> StealthAction()
                55 -> MovePartsAction()
                56 -> CountBlindAction()
                57 -> CountDownAction()
                58 -> StopFieldAction()
                59 -> InhibitHealAction()
                60 -> AttackSealAction()
                61 -> FearAction()
                62 -> AweAction()
                63 -> LoopMotionRepeatAction()
                69 -> ToadAction()
                70 -> HpChangeAction()
                71 -> KnightGuardAction()
                72 -> DamageCutAction()
                73 -> LogBarrierAction()
                74 -> DivideAction()
                75 -> ActionByHitCountAction()
                76 -> HealDownAction()
                77 -> PassiveSealAction()
                78 -> PassiveDamageUpAction()
                79 -> DamageByBehaviourAction()
                81 -> NoTargetAction()
                83 -> ChangeSpeedOverlapAction()
                90 -> PassiveAction()
                91 -> PassiveInermittentAction()
                92 -> ChangeEnergyRecoveryRatioByDamageAction()
                93 -> IgnoreDecoyAction()
                94 -> EffectAction()
                95 -> SpyAction()
                96 -> ChangeEnergyFieldAction()
                97 -> ChangeEnergyByDamageAction()
                98 -> EnergyDamageReduceAction()
                99 -> ChangeSpeedOverwriteFieldAction()
                100 -> UnableStateGuardAction()
                101 -> SealV2Action()
                102 -> AccumulativeDamageV2Action()
                103 -> CopyAtkAction()
                105 -> EnvironmentAction()
                106 -> GuardAction()
                107 -> SumCriticalAction()
                110 -> DotUpAction()
                111 -> TriggerV2Action()
                114 -> SealCountAction()
                115 -> AuraV2Action()
                116 -> PersistentAction()
                121 -> MagicChangeAction()
                123 -> MagicChangeReduceDamageAction()
                124 -> TransferDamageAction()
                125 -> CannotSelectedAction()
                128 -> BuffDotAction()
                129 -> DamageToDotAction()
                130 -> ChangeDefMaxAction()
                132 -> DamageChangeAction()
                133 -> SealConsumeAction()
                901 -> ExEquipAction()
                902 -> ExEquipHalfAction()
                else -> ActionParameter()
            }
        }

        @JvmStatic
        fun description(type: Int): String {
            return when (type) {
                1 -> I18N.getString(R.string.damage_action_description)
                2 -> I18N.getString(R.string.move_action_description)
                3 -> I18N.getString(R.string.knock_action_description)
                4, 5, 48 -> I18N.getString(R.string.heal_action_description)
                6 -> I18N.getString(R.string.barrier_action_description)
                7 -> I18N.getString(R.string.reflexive_action_description)
                8 -> I18N.getString(R.string.ailment_action_description)
                9 -> I18N.getString(R.string.dot_action_description)
                10 -> I18N.getString(R.string.aura_action_description)
                11 -> I18N.getString(R.string.charm_action_description)
                12 -> I18N.getString(R.string.blind_action_description)
                13 -> I18N.getString(R.string.silence_action_description)
                14 -> I18N.getString(R.string.change_mode_action_description)
                15 -> I18N.getString(R.string.summon_action_description)
                16 -> I18N.getString(R.string.change_energy_action_description)
                17 -> I18N.getString(R.string.trigger_action_description)
                18, 19 -> I18N.getString(R.string.damage_charge_action_description)
                20 -> I18N.getString(R.string.decoy_action_description)
                21 -> I18N.getString(R.string.no_damage_action_description)
                22 -> I18N.getString(R.string.change_pattern_action_description)
                23, 28 -> I18N.getString(R.string.if_action_description)
                24 -> I18N.getString(R.string.revival_action_description)
                26 -> I18N.getString(R.string.additive_action_description)
                27 -> I18N.getString(R.string.multiple_action_description)
                30 -> I18N.getString(R.string.destroy_action_description)
                32 -> I18N.getString(R.string.enchant_life_steal_action_description)
                33 -> I18N.getString(R.string.enchant_strike_back_action_description)
                34 -> I18N.getString(R.string.accumulative_action_description)
                35 -> I18N.getString(R.string.seal_action_description)
                36 -> I18N.getString(R.string.attack_field_action_description)
                37 -> I18N.getString(R.string.heal_field_action_description)
                38 -> I18N.getString(R.string.change_parameter_field_action_description)
                39 -> I18N.getString(R.string.abnormal_state_field_action_description)
                42 -> I18N.getString(R.string.loop_trigger_action_description)
                44 -> I18N.getString(R.string.wave_start_idle_action_description)
                45 -> I18N.getString(R.string.skill_exec_count_action_description)
                46 -> I18N.getString(R.string.ratio_damage_action_description)
                47 -> I18N.getString(R.string.upper_limit_attack_action_description)
                49 -> I18N.getString(R.string.dispel_action_description)
                50 -> I18N.getString(R.string.channel_action_description)
                52 -> I18N.getString(R.string.change_body_width_action_description)
                53 -> I18N.getString(R.string.if_exists_field_action_description)
                54 -> I18N.getString(R.string.stealth_action_description)
                55 -> I18N.getString(R.string.move_part_action_description)
                56 -> I18N.getString(R.string.count_blind_action_description)
                57 -> I18N.getString(R.string.count_down_action_description)
                58 -> I18N.getString(R.string.stop_field_action_description)
                59 -> I18N.getString(R.string.inhibit_heal_action_description)
                60 -> I18N.getString(R.string.attack_seal_action_description)
                61 -> I18N.getString(R.string.fear_action_description)
                62 -> I18N.getString(R.string.awe_action_description)
                63 -> I18N.getString(R.string.loop_motion_repeat_action_description)
                69 -> I18N.getString(R.string.toad_action_description)
                70 -> I18N.getString(R.string.heal_action_description)
                71 -> I18N.getString(R.string.knight_guard_action_description)
                72 -> I18N.getString(R.string.damage_cut_action_description)
                73 -> I18N.getString(R.string.log_barrier_action_description)
                74 -> I18N.getString(R.string.divide_action_description)
                75 -> I18N.getString(R.string.action_by_hit_action_description)
                76 -> I18N.getString(R.string.heal_down_action_description)
                77 -> I18N.getString(R.string.passive_seal_action_description)
                78 -> I18N.getString(R.string.passive_damage_up_action_description)
                79 -> I18N.getString(R.string.damage_by_behaviour_action_description)
                81 -> I18N.getString(R.string.no_target)
                83 -> I18N.getString(R.string.change_speed_overlap_description)
                90 -> I18N.getString(R.string.passive_action_description)
                92 -> I18N.getString(R.string.change_energy_recovery_ratio_by_damage_action_description)
                93 -> I18N.getString(R.string.ignore_decoy_action_description)
                94 -> I18N.getString(R.string.effect_action_description)
                95 -> I18N.getString(R.string.spy_action_description)
                96 -> I18N.getString(R.string.change_energy_field_action_description)
                97 -> I18N.getString(R.string.change_energy_by_damage_action_description)
                98 -> I18N.getString(R.string.energy_damage_reduce_action_description)
                99 -> I18N.getString(R.string.change_speed_overwrite_field_action_description)
                100 -> I18N.getString(R.string.unable_state_guard_action_description)
                101, 114, 133 -> I18N.getString(R.string.seal_action_description)
                102 -> I18N.getString(R.string.accumulative_action_description)
                103, 107 -> I18N.getString(R.string.additive_action_description)
                105, 116, 130 -> I18N.getString(R.string.change_parameter_field_action_description)
                106 -> I18N.getString(R.string.knight_guard_action_description)
                110, 128, 129 -> I18N.getString(R.string.dot_action_description)
                111 -> I18N.getString(R.string.trigger_action_description)
                115 -> I18N.getString(R.string.aura_action_description)
                121 -> I18N.getString(R.string.change_mode_action_description)
                123 -> I18N.getString(R.string.damage_cut_action_description)
                124 -> I18N.getString(R.string.barrier_action_description)
                125 -> I18N.getString(R.string.stealth_action_description)
                132 -> I18N.getString(R.string.damage_by_behaviour_action_description)
                901, 902 -> I18N.getString(R.string.passive_action_description)
                else -> I18N.getString(R.string.unknown_action_description)
            }
        }
    }
}
