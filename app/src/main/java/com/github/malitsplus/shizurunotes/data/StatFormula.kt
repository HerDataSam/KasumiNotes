package com.github.malitsplus.shizurunotes.data

import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt

/***
 * Same stat calculation as the game. When values are rounded affects the result, so don't change the order
 */
object StatFormula {

    /***
     * All stats except equipment and stories, added as decimals and rounded only once
     */
    fun base(initial: Property?, growth: Property?, promotionStatus: Property?, promotionBonus: Property?, level: Int, rank: Int): Property {
        // The rank only affects the growth of eParamType 1–6
        val rankGrowth = Property()
        growth?.let {
            rankGrowth.hp = it.hp
            rankGrowth.atk = it.atk
            rankGrowth.magicStr = it.magicStr
            rankGrowth.def = it.def
            rankGrowth.magicDef = it.magicDef
            rankGrowth.physicalCritical = it.physicalCritical
        }
        return Property()
            .plusEqual(promotionStatus)
            .plusEqual(initial)
            .plusEqual(growth?.multiply(level.toDouble()))
            .plusEqual(rankGrowth.multiply(rank.toDouble()))
            .plusEqual(promotionBonus)
            .rounded
    }

    /***
     * Enhanced equipment stats. The enhance values of all ranges are added and then rounded up once
     * ponytail: unique_equipment_bonus has no data at the moment, not calculated
     */
    fun equipment(base: Property, rates: List<EnhanceRate>, level: Int): Property {
        val enhance = Property()
        rates.sortedBy { it.minLevel }.forEach {
            val last = if (it.maxLevel < 0) level else min(level, it.maxLevel)
            enhance.plusEqual(it.property.multiply(max(0, last - it.minLevel + 1).toDouble()))
        }
        return base.plus(enhance.ceiled)
    }

    /***
     * CalcOverall of the game, assuming all skill levels equal the character level. Without role mastery and princess knight enhancements
     * @param property with EX equipment, without passive skills
     * @param exPassivePower sum of passive_skill_power of the EX equipment in use
     */
    fun combatPower(
        property: Property, coefficient: UnitCoefficient, rarity: Int, level: Int,
        hasUniqueEquipment: Boolean, hasUniqueEquipment2: Boolean, exPassivePower: Int
    ): Int {
        val ub = if (rarity >= 6) coefficient.ubEvolutionSlvCoefficient * level + coefficient.ubEvolutionCoefficient else level.toDouble()
        val skill1 = if (hasUniqueEquipment) coefficient.skill1EvolutionSlvCoefficient * level + coefficient.skill1EvolutionCoefficient else level.toDouble()
        val skill2 = if (hasUniqueEquipment2) coefficient.skill2EvolutionSlvCoefficient * level + coefficient.skill2EvolutionCoefficient else level.toDouble()
        val exSkill = level + if (rarity >= 5) coefficient.exskillEvolutionCoefficient else 0
        val sum = property.multiplyElementWise(coefficient.property) + exPassivePower +
                (ub + skill1 + skill2 + exSkill) * coefficient.skillLvCoefficient
        return sum.pow(coefficient.overallCoefficient).roundToInt()
    }
}

/***
 * Stats gained per level
 * @param minLevel gains start from this level
 * @param maxLevel negative = no limit
 */
class EnhanceRate(val property: Property, val minLevel: Int = 1, val maxLevel: Int = -1)
