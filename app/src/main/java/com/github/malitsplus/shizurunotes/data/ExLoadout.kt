package com.github.malitsplus.shizurunotes.data

import java.util.Locale
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.roundToLong

/***
 * The 6 slots of EX equipment: 0–2 normal, 3–5 clan battle
 */
object ExLoadout {
    const val SLOTS = 3

    /***
     * EX equipment available for each slot, the first one is the default
     * @return 6 lists, or an empty list without EX equipment data
     */
    fun candidates(all: List<ExEquipment>, categories: List<Int>, talent: Int): List<List<ExEquipment>> {
        // EX equipment of other talents can be equipped, but is not used as the default
        val order = compareBy<ExEquipment> { it.talentId != 0 && it.talentId != talent }
            .thenByDescending { it.rarity }
            .thenByDescending { it.talentId != 0 }
            .thenByDescending { it.mainStat }
            .thenBy { it.exEquipmentId }
        return listOf(false, true).flatMap { clanBattle ->
            categories.map { category ->
                all.filter {
                    // ponytail: restriction_id is 0 everywhere at the moment, not checked
                    it.category == category && it.isClanBattle == clanBattle
                }.sortedWith(order)
            }
        }.takeIf { slots -> slots.any { it.isNotEmpty() } }.orEmpty()
    }

    /***
     * @param saved null = not changed by the user, use the default equipment
     */
    fun resolve(saved: List<Int>?, candidates: List<List<ExEquipment>>): List<ExEquipment?> {
        return if (saved == null)
            candidates.map { it.firstOrNull() }
        else
            candidates.mapIndexed { slot, items -> items.find { it.exEquipmentId == saved.getOrNull(slot) } }
    }

    // eParamType 1–17 of the game
    val PARAM_KEYS = listOf(
        PropertyKey.hp, PropertyKey.atk, PropertyKey.def, PropertyKey.magicStr, PropertyKey.magicDef,
        PropertyKey.physicalCritical, PropertyKey.magicCritical, PropertyKey.dodge, PropertyKey.lifeSteal,
        PropertyKey.waveHpRecovery, PropertyKey.waveEnergyRecovery, PropertyKey.physicalPenetrate,
        PropertyKey.magicPenetrate, PropertyKey.energyRecoveryRate, PropertyKey.hpRecoveryRate,
        PropertyKey.energyReduceRate, PropertyKey.accuracy
    )

    // Only these stats are rates (0.01%), the others are fixed values
    val RATE_KEYS = PARAM_KEYS.take(7)

    // The same stat can be chosen more than once
    const val MAX_SUB_STATUS = 4

    /***
     * EX equipment bonus. Rate stats are rounded up per slot and then added, the rates must not be added first
     * @param total stats without EX equipment, passive skills, knight enhancements and role mastery
     * @param slots enhanced values of each slot, see [ExEquipment.getProperty]
     */
    fun bonus(total: Property, slots: List<Property>): Property {
        return PropertyKey.values().fold(Property()) { bonus, key ->
            val base = total.getItem(key).roundToLong()
            val value = slots.sumOf { slot ->
                if (key in RATE_KEYS) rate(base, slot.getItem(key)) else slot.getItem(key)
            }
            Property.getPropertyWithKeyAndValue(bonus, key, max(value, -base.toDouble()))
        }
    }

    /*** @param value in units of 0.01% */
    fun rate(base: Long, value: Double): Double = ceil(base * value / 10000.0)

    fun valueText(key: PropertyKey, value: Int): String {
        return key.description() + if (key in RATE_KEYS) " +%.2f%%".format(Locale.US, value / 100.0) else " " + Format.signed(value.toLong())
    }

    /*** Total, with the EX equipment part in brackets */
    @JvmStatic
    fun statText(total: Long, bonus: Long): String = Format.number(total) + if (bonus == 0L) "" else " (${Format.signed(bonus)})"
}
