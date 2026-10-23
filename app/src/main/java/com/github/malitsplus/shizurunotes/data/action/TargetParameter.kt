package com.github.malitsplus.shizurunotes.data.action

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Skill

enum class TargetAssignment(val value: Int) {
    none(0),
    enemy(1),
    friendly(2),
    all(3);

    companion object {
        @JvmStatic
        fun parse(value: Int): TargetAssignment {
            return entries.find { it.value == value } ?: none
        }
    }

    fun description(): String {
        return when (this) {
            enemy -> I18N.getString(R.string.enemy)
            friendly -> I18N.getString(R.string.friendly)
            all -> I18N.getString(R.string.both_sides)
            else -> ""
        }
    }
}

enum class TargetNumber(val value: Int) {
    first(0),
    second(1),
    third(2),
    fourth(3),
    fifth(4),
    other(5);

    companion object {
        @JvmStatic
        fun parse(value: Int): TargetNumber {
            return entries.find { it.value == value } ?: other
        }
    }

    fun description(): String {
        return when (this) {
            first -> I18N.getString(R.string.first)
            second -> I18N.getString(R.string.second)
            third -> I18N.getString(R.string.third)
            fourth -> I18N.getString(R.string.fourth)
            fifth -> I18N.getString(R.string.fifth)
            else -> ""
        }
    }
}

enum class TargetType(val value: Int) {
    unknown(-1),
    zero(0),
    none(1),
    random(2),
    near(3),
    far(4),
    hpAscending(5),
    hpDescending(6),
    self(7),
    randomOnce(8),
    forward(9),
    backward(10),
    absolute(11),
    tpDescending(12),
    tpAscending(13),
    atkDescending(14),
    atkAscending(15),
    magicSTRDescending(16),
    magicSTRAscending(17),
    summon(18),
    tpReducing(19),
    physics(20),
    magic(21),
    allSummonRandom(22),
    selfSummonRandom(23),
    boss(24),
    hpAscendingOrNear(25),
    hpDescendingOrNear(26),
    tpDescendingOrNear(27),
    tpAscendingOrNear(28),
    atkDescendingOrNear(29),
    atkAscendingOrNear(30),
    magicSTRDescendingOrNear(31),
    magicSTRAscendingOrNear(32),
    shadow(33),
    nearWithoutSelf(34),
    hpDescendingOrNearForward(35),
    hpAscendingOrNearForward(36),
    tpDescendingOrMaxForward(37),
    bothAtkDescending(38),
    bothAtkAscending(39),
    energyAscBackWithoutOwner(41),
    parentTargetParts(42),
    atkDecForwardWithoutOwner(43),
    hpAscBackWithoutOwner(44),
    defAscending(45),
    magicDefAscending(46),
    flight(47),
    magicStrDecForwardWithoutOwner(50),
    atkDecForwardWithoutMagic(51),
    elementFire(14001),
    elementWater(14002),
    elementWind(14003),
    elementLight(14004),
    elementDark(14005);

    enum class ExclusiveAllType {
        not, exclusive, halfExclusive
    }

    companion object {
        @JvmStatic
        fun parse(value: Int): TargetType {
            return when (value) {
                14001, 15001 -> elementFire
                14002, 15002 -> elementWater
                14003, 15003 -> elementWind
                14004, 15004 -> elementLight
                14005, 15005 -> elementDark
                else -> entries.find { it.value == value } ?: unknown
            }
        }
    }

    fun exclusiveWithAll(): ExclusiveAllType {
        return when (this) {
            unknown, magic, physics, summon, boss -> ExclusiveAllType.not
            nearWithoutSelf -> ExclusiveAllType.halfExclusive
            else -> ExclusiveAllType.exclusive
        }
    }

    fun ignoresOne(): Boolean {
        return when (this) {
            unknown, random, randomOnce, absolute, summon, selfSummonRandom, allSummonRandom, magic, physics -> false
            else -> true
        }
    }

    fun description(): String {
        return when (this) {
            unknown -> I18N.getString(R.string.unknown)
            random, randomOnce -> I18N.getString(R.string.random)
            zero, near, none -> I18N.getString(R.string.the_nearest)
            far -> I18N.getString(R.string.the_farthest)
            hpAscending, hpAscendingOrNear -> I18N.getString(R.string.the_lowest_HP_ratio)
            hpAscendingOrNearForward -> I18N.getString(R.string.the_lowest_HP)
            hpDescendingOrNearForward -> I18N.getString(R.string.the_highest_HP)
            hpDescending, hpDescendingOrNear -> I18N.getString(R.string.the_highest_HP_ratio)
            self -> I18N.getString(R.string.self)
            forward -> I18N.getString(R.string.the_most_backward)
            backward -> I18N.getString(R.string.the_most_forward)
            absolute -> I18N.getString(R.string.targets_within_the_scope)
            tpDescending, tpDescendingOrNear, tpDescendingOrMaxForward -> I18N.getString(R.string.the_highest_TP)
            tpAscending, tpReducing, tpAscendingOrNear -> I18N.getString(R.string.the_lowest_TP)
            atkDescending, atkDescendingOrNear -> I18N.getString(R.string.the_highest_ATK)
            atkAscending, atkAscendingOrNear -> I18N.getString(R.string.the_lowest_ATK)
            magicSTRDescending, magicSTRDescendingOrNear -> I18N.getString(R.string.the_highest_Magic_STR)
            magicSTRAscending, magicSTRAscendingOrNear -> I18N.getString(R.string.the_lowest_Magic_STR)
            summon -> I18N.getString(R.string.minion)
            physics -> I18N.getString(R.string.physics)
            magic -> I18N.getString(R.string.magic)
            allSummonRandom -> I18N.getString(R.string.random_minion)
            selfSummonRandom -> I18N.getString(R.string.random_self_minion)
            boss -> I18N.getString(R.string.boss)
            shadow -> I18N.getString(R.string.shadow)
            nearWithoutSelf -> I18N.getString(R.string.nearest_without_self)
            bothAtkDescending -> I18N.getString(R.string.the_highest_ATK_or_Magic_STR)
            bothAtkAscending -> I18N.getString(R.string.the_lowest_ATK_or_Magic_STR)
            energyAscBackWithoutOwner -> I18N.getString(R.string.the_lowest_TP_except_self)
            parentTargetParts -> I18N.getString(R.string.parts)
            atkDecForwardWithoutOwner -> I18N.getString(R.string.the_highest_ATK_except_caster)
            hpAscBackWithoutOwner -> I18N.getString(R.string.the_lowest_HP_except_self)
            defAscending -> I18N.getString(R.string.the_lowest_DEF)
            magicDefAscending -> I18N.getString(R.string.the_lowest_Magic_DEF)
            flight -> I18N.getString(R.string.flying_status)
            magicStrDecForwardWithoutOwner -> I18N.getString(R.string.the_highest_Magic_STR_except_caster)
            atkDecForwardWithoutMagic -> I18N.getString(R.string.the_highest_ATK_except_caster_and_magic)
            elementFire -> I18N.getString(R.string.element_fire)
            elementWater -> I18N.getString(R.string.element_water)
            elementWind -> I18N.getString(R.string.element_wind)
            elementLight -> I18N.getString(R.string.element_light)
            elementDark -> I18N.getString(R.string.element_dark)
            else -> ""
        }
    }

    fun description(targetCount: TargetCount, localizedCount: String?): String {
        val localizedModifier = localizedCount ?: targetCount.description()
        return when (this) {
            unknown -> I18N.getString(R.string.s_unknown_type, localizedModifier)
            zero, near, none -> I18N.getString(R.string.s_nearest, localizedModifier)
            far -> I18N.getString(R.string.s_farthest, localizedModifier)
            hpAscending -> I18N.getString(R.string.s_lowest_HP_ratio, localizedModifier)
            hpDescending -> I18N.getString(R.string.s_highest_HP_ratio, localizedModifier)
            hpAscendingOrNearForward -> I18N.getString(R.string.s_lowest_HP, localizedModifier)
            hpDescendingOrNearForward -> I18N.getString(R.string.s_highest_HP, localizedModifier)
            forward -> I18N.getString(R.string.s_most_backward, localizedModifier)
            backward -> I18N.getString(R.string.s_most_forward, localizedModifier)
            tpDescending, tpDescendingOrNear, tpDescendingOrMaxForward -> I18N.getString(R.string.s_highest_TP, localizedModifier)
            tpAscending, tpReducing, tpAscendingOrNear -> I18N.getString(R.string.s_lowest_TP, localizedModifier)
            atkDescending, atkDescendingOrNear -> I18N.getString(R.string.s_highest_ATK, localizedModifier)
            atkAscending, atkAscendingOrNear -> I18N.getString(R.string.s_lowest_ATK, localizedModifier)
            magicSTRDescending, magicSTRDescendingOrNear -> I18N.getString(R.string.s_highest_Magic_STR, localizedModifier)
            magicSTRAscending, magicSTRAscendingOrNear -> I18N.getString(R.string.s_lowest_Magic_STR, localizedModifier)
            random, randomOnce -> I18N.getString(R.string.s_random, localizedModifier)
            summon -> I18N.getString(R.string.s_minion, localizedModifier)
            physics -> I18N.getString(R.string.s_physics, localizedModifier)
            magic -> I18N.getString(R.string.s_magic, localizedModifier)
            boss -> I18N.getString(R.string.s_boss, localizedModifier)
            shadow -> I18N.getString(R.string.s_shadow, localizedModifier)
            nearWithoutSelf -> I18N.getString(R.string.s_nearest_without_self, localizedModifier)
            bothAtkDescending -> I18N.getString(R.string.s_the_highest_ATK_or_Magic_STR, localizedModifier)
            bothAtkAscending -> I18N.getString(R.string.s_the_lowest_ATK_or_Magic_STR, localizedModifier)
            energyAscBackWithoutOwner -> I18N.getString(R.string.s_the_lowest_TP_except_self, localizedModifier)
            atkDecForwardWithoutOwner -> I18N.getString(R.string.s1_the_highest_ATK_except_caster)
            hpAscBackWithoutOwner -> I18N.getString(R.string.s_lowest_HP_except_self, localizedModifier)
            defAscending -> I18N.getString(R.string.s_lowest_DEF, localizedModifier)
            magicDefAscending -> I18N.getString(R.string.s_lowest_Magic_DEF, localizedModifier)
            flight -> I18N.getString(R.string.s_flying_status, localizedModifier)
            magicStrDecForwardWithoutOwner -> I18N.getString(R.string.s_highest_Magic_STR_except_caster, localizedModifier)
            atkDecForwardWithoutMagic -> I18N.getString(R.string.s_highest_ATK_except_caster_and_magic, localizedModifier)
            elementFire -> I18N.getString(R.string.s_element_fire, localizedModifier)
            elementWater -> I18N.getString(R.string.s_element_water, localizedModifier)
            elementWind -> I18N.getString(R.string.s_element_wind, localizedModifier)
            elementLight -> I18N.getString(R.string.s_element_light, localizedModifier)
            elementDark -> I18N.getString(R.string.s_element_dark, localizedModifier)
            else -> description()
        }
    }

    fun description(targetNumber: TargetNumber, localizedNumber: String?): String {
        return if (targetNumber == TargetNumber.second ||
            targetNumber == TargetNumber.third ||
            targetNumber == TargetNumber.fourth ||
            targetNumber == TargetNumber.fifth
        ) {
            val localizedModifier = localizedNumber ?: targetNumber.description()
            when (this) {
                unknown -> I18N.getString(R.string.the_s_unknown_type, localizedModifier)
                zero, near, none -> I18N.getString(R.string.the_s_nearest, localizedModifier)
                far -> I18N.getString(R.string.the_s_farthest, localizedModifier)
                hpAscending, hpAscendingOrNear -> I18N.getString(R.string.the_s_lowest_HP_ratio, localizedModifier)
                hpDescending, hpDescendingOrNear -> I18N.getString(R.string.the_s_highest_HP_ratio, localizedModifier)
                hpAscendingOrNearForward -> I18N.getString(R.string.the_s_lowest_HP, localizedModifier)
                hpDescendingOrNearForward -> I18N.getString(R.string.the_s_highest_HP, localizedModifier)
                forward -> I18N.getString(R.string.the_s_most_backward, localizedModifier)
                backward -> I18N.getString(R.string.the_s_most_forward, localizedModifier)
                tpDescending, tpDescendingOrNear -> I18N.getString(R.string.the_s_highest_TP, localizedModifier)
                tpAscending, tpReducing, tpAscendingOrNear -> I18N.getString(R.string.the_s_lowest_TP, localizedModifier)
                atkDescending, atkDescendingOrNear -> I18N.getString(R.string.the_s_highest_ATK, localizedModifier)
                atkAscending, atkAscendingOrNear -> I18N.getString(R.string.the_s_lowest_ATK, localizedModifier)
                magicSTRDescending, magicSTRDescendingOrNear -> I18N.getString(R.string.the_s_highest_Magic_STR, localizedModifier)
                magicSTRAscending, magicSTRAscendingOrNear -> I18N.getString(R.string.the_s_lowest_Magic_STR, localizedModifier)
                nearWithoutSelf -> I18N.getString(R.string.the_s_nearest_without_self)
                bothAtkDescending -> I18N.getString(R.string.the_s_highest_ATK_or_Magic_STR, localizedModifier)
                bothAtkAscending -> I18N.getString(R.string.the_s_lowest_ATK_or_Magic_STR, localizedModifier)
                energyAscBackWithoutOwner -> I18N.getString(R.string.the_s_th_lowest_TP_except_self, localizedModifier)
                atkDecForwardWithoutOwner -> I18N.getString(R.string.the_s1_highest_ATK_except_caster)
                else -> description()
            }
        } else {
            description()
        }
    }
}

enum class TargetCount(val value: Int) {
    zero(0),
    one(1),
    two(2),
    three(3),
    four(4),
    all(99);

    enum class PluralModifier {
        one,
        many;

        fun description(): String {
            return when (this) {
                one -> I18N.getString(R.string.target)
                else -> I18N.getString(R.string.targets)
            }
        }
    }

    @JvmField
    var pluralModifier: PluralModifier = if (value == 1) PluralModifier.one else PluralModifier.many

    companion object {
        @JvmStatic
        fun parse(value: Int): TargetCount {
            return entries.find { it.value == value } ?: all
        }
    }

    fun description(): String {
        return when (this) {
            zero -> ""
            one -> I18N.getString(R.string.one)
            two -> I18N.getString(R.string.two)
            three -> I18N.getString(R.string.three)
            four -> I18N.getString(R.string.four)
            else -> I18N.getString(R.string.all)
        }
    }
}

enum class DirectionType(val value: Int) {
    front(1),
    frontAndBack(2),
    all(3);

    companion object {
        @JvmStatic
        fun parse(value: Int): DirectionType {
            return entries.find { it.value == value } ?: all
        }
    }

    fun description(): String {
        return when (this) {
            front -> I18N.getString(R.string.front_including_self)
            frontAndBack -> I18N.getString(R.string.front_and_back)
            else -> ""
        }
    }

    fun rawDescription(): String {
        return when (this) {
            front -> I18N.getString(R.string.front)
            frontAndBack -> I18N.getString(R.string.front_and_back)
            else -> ""
        }
    }
}

class TargetRange private constructor(@JvmField val rawRange: Int) {
    @JvmField var rangeType: Int = UNKNOWN

    init {
        when {
            rawRange == -1 -> rangeType = INFINITE
            rawRange == 0 -> rangeType = ZERO
            rawRange in 1..2159 -> rangeType = FINITE
            rawRange >= 2160 -> {
                rangeType = ALL
            }
            else -> rangeType = UNKNOWN
        }
    }

    companion object {
        const val ZERO = 0
        const val ALL = 1
        const val FINITE = 2
        const val INFINITE = 3
        const val UNKNOWN = 4

        @JvmStatic
        fun parse(range: Int): TargetRange {
            return TargetRange(range)
        }
    }
}

class TargetParameter(
    targetAssignment: Int,
    targetNumber: Int,
    targetType: Int,
    targetRange: Int,
    targetArea: Int,
    targetCount: Int,
    private val dependAction: Skill.Action?
) {
    @JvmField var targetAssignment: TargetAssignment = TargetAssignment.parse(targetAssignment)
    @JvmField var targetNumber: TargetNumber = TargetNumber.parse(targetNumber)
    @JvmField var rawTargetType: Int = targetType
    @JvmField var targetType: TargetType = TargetType.parse(targetType)
    @JvmField var targetRange: TargetRange = TargetRange.parse(targetRange)
    @JvmField var direction: DirectionType = DirectionType.parse(targetArea)
    @JvmField var targetCount: TargetCount = TargetCount.parse(targetCount)

    private var hasRelationPhrase = false
    private var hasCountPhrase = false
    private var hasRangePhrase = false
    private var hasNthModifier = false
    private var hasDirectionPhrase = false
    private var hasTargetType = false

    init {
        setBooleans()
    }

    private fun hasDependAction(): Boolean {
        return dependAction != null && dependAction.hasParameter && (dependAction.actionId != 0 &&
                targetType != TargetType.absolute &&
                (ActionType.IfForChildren == dependAction.parameter.actionType ||
                        ActionType.IfForAll == dependAction.parameter.actionType ||
                        ActionType.Damage == dependAction.parameter.actionType ||
                        ActionType.Aura == dependAction.parameter.actionType ||
                        ActionType.Knock == dependAction.parameter.actionType))
    }

    private fun setBooleans() {
        hasRelationPhrase = targetType != TargetType.self && targetType != TargetType.absolute
        hasCountPhrase = targetType != TargetType.self && !(targetType == TargetType.none && targetCount == TargetCount.zero)
        hasRangePhrase = targetRange.rangeType == TargetRange.FINITE
        hasNthModifier = targetNumber == TargetNumber.second ||
                targetNumber == TargetNumber.third ||
                targetNumber == TargetNumber.fourth ||
                targetNumber == TargetNumber.fifth
        hasDirectionPhrase = direction == DirectionType.front && (hasRangePhrase || targetCount == TargetCount.all)
        hasTargetType = !(targetType.exclusiveWithAll() == TargetType.ExclusiveAllType.exclusive && targetCount == TargetCount.all)
    }

    @JvmOverloads
    fun buildTargetClause(anyOfModifier: Boolean = false): String {
        return if (targetCount.pluralModifier == TargetCount.PluralModifier.many && anyOfModifier) {
            I18N.getString(R.string.any_of_s, buildTargetClauseInternal())
        } else {
            buildTargetClauseInternal()
        }
    }



    private fun buildTargetClauseInternal(): String {
        if (hasDependAction()) {
            return if (dependAction!!.hasParameter && dependAction.parameter.actionType == ActionType.Damage) {
                I18N.getString(R.string.targets_those_damaged_by_effect_d, dependAction.actionId % 100)
            } else {
                I18N.getString(R.string.targets_of_effect_d, dependAction.actionId % 100)
            }
        } else if (!hasRelationPhrase) {
            return targetType.description()
        } else if (!hasCountPhrase && !hasNthModifier && !hasRangePhrase && hasRelationPhrase) {
            return I18N.getString(R.string.targets_of_last_effect)
        } else if (hasCountPhrase && !hasNthModifier && !hasRangePhrase && hasRelationPhrase && !hasDirectionPhrase) {
            if (targetCount == TargetCount.all) {
                return when (targetType.exclusiveWithAll()) {
                    TargetType.ExclusiveAllType.exclusive -> I18N.getString(R.string.all_s_targets, targetAssignment.description())
                    TargetType.ExclusiveAllType.not -> I18N.getString(R.string.all_s_s_targets, targetAssignment.description(), targetType.description())
                    TargetType.ExclusiveAllType.halfExclusive -> I18N.getString(R.string.all_s_targets, targetAssignment.description()) + I18N.getString(R.string.except_self)
                }
            } else if (targetCount == TargetCount.one && targetType.ignoresOne()) {
                return I18N.getString(R.string.s_s_target, targetType.description(), targetAssignment.description())
            } else {
                return I18N.getString(R.string.s_s_s, targetType.description(), targetAssignment.description(), targetCount.description())
            }
        } else if (hasCountPhrase && !hasNthModifier && !hasRangePhrase && hasRelationPhrase && hasDirectionPhrase && targetType.exclusiveWithAll() == TargetType.ExclusiveAllType.exclusive) {
            return when (targetAssignment) {
                TargetAssignment.enemy -> I18N.getString(R.string.all_front_enemy_targets)
                TargetAssignment.friendly -> I18N.getString(R.string.all_front_including_self_friendly_targets)
                else -> I18N.getString(R.string.all_front_targets)
            }
        } else if (hasCountPhrase && !hasNthModifier && !hasRangePhrase && hasRelationPhrase && hasDirectionPhrase && targetType.exclusiveWithAll() == TargetType.ExclusiveAllType.not) {
            return when (targetAssignment) {
                TargetAssignment.enemy -> I18N.getString(R.string.all_front_s_enemy_targets, targetType.description())
                TargetAssignment.friendly -> I18N.getString(R.string.all_front_including_self_s_friendly_targets, targetType.description())
                else -> I18N.getString(R.string.all_front_s_targets, targetType.description())
            }
        } else if (hasCountPhrase && !hasNthModifier && !hasRangePhrase && hasRelationPhrase && hasDirectionPhrase && targetType.exclusiveWithAll() == TargetType.ExclusiveAllType.halfExclusive) {
            return when (targetAssignment) {
                TargetAssignment.enemy -> I18N.getString(R.string.all_front_enemy_targets) + I18N.getString(R.string.except_self)
                TargetAssignment.friendly -> I18N.getString(R.string.all_front_including_self_friendly_targets)
                else -> I18N.getString(R.string.all_front_targets) + I18N.getString(R.string.except_self)
            }
        } else if (!hasCountPhrase && !hasNthModifier && hasRangePhrase && hasRelationPhrase && !hasDirectionPhrase) {
            return I18N.getString(R.string.s1_targets_in_range_d2, targetAssignment.description(), targetRange.rawRange)
        } else if (!hasCountPhrase && !hasNthModifier && hasRangePhrase && hasRelationPhrase && hasDirectionPhrase) {
            return I18N.getString(R.string.front_s1_targets_in_range_d2, targetAssignment.description(), targetRange.rawRange)
        } else if (!hasCountPhrase && hasNthModifier && hasRangePhrase && hasRelationPhrase) {
            return I18N.getString(R.string.targets_of_last_effect)
        } else if (hasCountPhrase && !hasNthModifier && hasRangePhrase && hasRelationPhrase && !hasDirectionPhrase) {
            if (targetCount == TargetCount.all) {
                return when (targetType.exclusiveWithAll()) {
                    TargetType.ExclusiveAllType.exclusive -> I18N.getString(R.string.s1_targets_in_range_d2, targetAssignment.description(), targetRange.rawRange)
                    TargetType.ExclusiveAllType.not -> I18N.getString(R.string.s1_s2_target_in_range_d3, targetAssignment.description(), targetType.description(), targetRange.rawRange)
                    TargetType.ExclusiveAllType.halfExclusive -> I18N.getString(R.string.s1_targets_in_range_d2, targetAssignment.description() + I18N.getString(R.string.except_self), targetRange.rawRange)
                }
            } else if (targetCount == TargetCount.one && targetType.ignoresOne()) {
                return I18N.getString(R.string.s1_s2_target_in_range_d3, targetType.description(), targetAssignment.description(), targetRange.rawRange)
            } else {
                return I18N.getString(R.string.s1_s2_s3_in_range_d4, targetType.description(), targetAssignment.description(), targetCount.description(), targetRange.rawRange)
            }
        } else if (hasCountPhrase && !hasNthModifier && hasRangePhrase && hasRelationPhrase && hasDirectionPhrase) {
            if (targetCount == TargetCount.all) {
                return when (targetType.exclusiveWithAll()) {
                    TargetType.ExclusiveAllType.exclusive -> I18N.getString(R.string.front_s1_targets_in_range_d2, targetAssignment.description(), targetRange.rawRange)
                    TargetType.ExclusiveAllType.not -> I18N.getString(R.string.front_s1_s2_targets_in_range_d3, targetAssignment.description(), targetType.description(), targetRange.rawRange)
                    TargetType.ExclusiveAllType.halfExclusive -> I18N.getString(R.string.front_s1_targets_in_range_d2, targetAssignment.description() + I18N.getString(R.string.except_self), targetRange.rawRange)
                }
            } else if (targetCount == TargetCount.one && targetType.ignoresOne()) {
                return I18N.getString(R.string.s1_front_s2_target_in_range_d3, targetType.description(), targetAssignment.description(), targetRange.rawRange)
            } else {
                return I18N.getString(R.string.s1_front_s2_s3_in_range_d4, targetType.description(), targetAssignment.description(), targetCount.description(), targetRange.rawRange)
            }
        } else if (hasCountPhrase && hasNthModifier && !hasRangePhrase && hasRelationPhrase && !hasDirectionPhrase) {
            if (targetCount == TargetCount.one && targetType.ignoresOne()) {
                return I18N.getString(R.string.s_s_target, targetType.description(targetNumber, null), targetAssignment.description())
            } else {
                val modifier = I18N.getString(R.string.s1_to_s2, targetNumber.description(), getUntilNumber().description())
                return I18N.getString(R.string.s_s_s, targetType.description(targetNumber, modifier), targetAssignment.description(), targetCount.pluralModifier.description())
            }
        } else if (hasCountPhrase && hasNthModifier && !hasRangePhrase && hasRelationPhrase && hasDirectionPhrase) {
            val modifier = I18N.getString(R.string.s1_to_s2, targetNumber.description(), getUntilNumber().description())
            return I18N.getString(R.string.s1_front_s2_s3, targetType.description(targetNumber, modifier), targetAssignment.description(), targetCount.pluralModifier.description())
        } else if (hasCountPhrase && hasNthModifier && hasRangePhrase && hasRelationPhrase && !hasDirectionPhrase) {
            if (targetCount == TargetCount.one && targetType.ignoresOne()) {
                return I18N.getString(R.string.s1_s2_target_in_range_d3, targetType.description(targetNumber, null), targetAssignment.description(), targetRange.rawRange)
            } else {
                val modifier = I18N.getString(R.string.s1_to_s2, targetNumber.description(), getUntilNumber().description())
                return I18N.getString(R.string.s1_s2_s3_in_range_d4, targetType.description(targetNumber, modifier), targetAssignment.description(), targetCount.pluralModifier.description(), targetRange.rawRange)
            }
        } else if (hasCountPhrase && hasNthModifier && hasRangePhrase && hasRelationPhrase && hasDirectionPhrase) {
            if (targetCount == TargetCount.one && targetType.ignoresOne()) {
                return I18N.getString(R.string.s1_front_s2_target_in_range_d3, targetType.description(targetNumber, null), targetAssignment.description(), targetRange.rawRange)
            } else {
                val modifier = I18N.getString(R.string.s1_to_s2, targetNumber.description(), getUntilNumber().description())
                return I18N.getString(R.string.s1_front_s2_s3_in_range_d4, targetType.description(targetNumber, modifier), targetAssignment.description(), targetCount.pluralModifier.description(), targetRange.rawRange)
            }
        }
        return ""
    }

    private fun getUntilNumber(): TargetNumber {
        val tUntil = TargetNumber.parse(targetNumber.value + targetCount.value)
        return if (tUntil == TargetNumber.other) TargetNumber.fifth else tUntil
    }
}
