package com.github.malitsplus.shizurunotes.data

import com.github.malitsplus.shizurunotes.common.Statics
import kotlin.math.ceil

/***
 * EX equipment
 * @param talentId 0 = no talent. Characters of other talents can equip it too, but the passive skill doesn't trigger
 * @param defaultProperty in units of 0.01% (468 = 4.68%)
 * @param maxProperty in units of 0.01%. Stats outside [ExLoadout.RATE_KEYS] are fixed values
 * @param maxLevel maximum enhance level of ★1–4, 0 = no enhance data
 * @param subStatuses sub stats available for ★5
 */
class ExEquipment(
    val exEquipmentId: Int,
    val name: String,
    val description: String,
    val rarity: Int,
    val category: Int,
    val talentId: Int,
    val isClanBattle: Boolean,
    val defaultProperty: Property,
    val maxProperty: Property,
    private val passiveSkillIds: List<Int>,
    val categoryName: String = "",
    val categoryColor: String = "",
    val maxLevel: Int = 0,
    val subStatuses: List<ExSubStatus> = emptyList(),
    val passiveSkillPower: Int = 0
) {
    val iconUrl: String = Statics.EX_EQUIPMENT_ICON_URL.format(exEquipmentId)

    val mainStat: Double = PropertyKey.values().maxOf { maxProperty.getItem(it) }

    /***
     * Values after enhancement
     * @param enhance ★1–4: [enhance level], empty = maximum level. ★5: one entry per sub stat, see [ExSubStatus.code]
     */
    fun getProperty(enhance: List<Int> = emptyList()): Property {
        if (rarity >= 5) {
            return subStatuses.fold(Property().plusEqual(defaultProperty)) { sum, sub ->
                (1..sub.values.size).fold(sum) { property, step ->
                    val count = enhance.count { it == sub.code(step) }
                    Property.getPropertyWithKeyAndValue(property, sub.key, sub.values[step - 1] * count.toDouble())
                }
            }
        }
        val level = getLevel(enhance)
        if (level == maxLevel) return Property().plusEqual(maxProperty)
        return PropertyKey.values().fold(Property()) { property, key ->
            val default = defaultProperty.getItem(key)
            val value = ceil(default + level.toDouble() / maxLevel * (maxProperty.getItem(key) - default))
            Property.getPropertyWithKeyAndValue(property, key, value)
        }
    }

    fun getLevel(enhance: List<Int>): Int = (enhance.firstOrNull() ?: maxLevel).coerceIn(0, maxLevel)

    val statText: String
        get() = getStatText()
    val defaultStatText: String
        get() = getText(defaultProperty)

    fun getStatText(enhance: List<Int> = emptyList()): String {
        return getText(getProperty(enhance))
    }

    private fun getText(property: Property): String {
        return property.nonZeroPropertiesMap.entries.sortedBy { it.key }.joinToString { (key, value) -> ExLoadout.valueText(key, value) }
    }

    // Skill reads the database, so only access it when needed and from a coroutine
    val passiveSkills: List<Skill> by lazy {
        passiveSkillIds.map { Skill(it, Skill.SkillClass.EX_EQUIPMENT) }.filter { it.actions.isNotEmpty() }
    }
}

/***
 * Sub stats of ★5
 * @param paramType eParamType of the game
 * @param values values of steps 1–5
 */
class ExSubStatus(val paramType: Int, val values: List<Int>) {
    val key: PropertyKey = ExLoadout.PARAM_KEYS.getOrElse(paramType - 1) { PropertyKey.unknown }

    /*** Number used for saving */
    fun code(step: Int): Int = paramType * 10 + step

    fun getText(step: Int): String = ExLoadout.valueText(key, values[step - 1])

    companion object {
        /** Names of steps 1–5 in the game */
        val GRADES = listOf("D", "C", "B", "A", "S")
    }
}
