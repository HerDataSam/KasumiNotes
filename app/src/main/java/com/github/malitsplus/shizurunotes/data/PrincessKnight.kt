package com.github.malitsplus.shizurunotes.data

import java.util.Locale

/***
 * Level of one talent or the knight rank
 * @param key preference that remembers the selected level
 * @param talentId 0 = knight rank
 * @param values level to the attack bonus, empty = no bonus
 * @param itemId material of talent levels, one is worth one point
 */
class KnightLevel(
    val key: String,
    val title: String,
    val talentId: Int,
    val costs: LevelCosts,
    val values: Map<Int, Long> = emptyMap(),
    val itemId: Int = 0,
    val itemName: String = ""
)

/***
 * @param pages node maps, the root is at the top of the first one
 * @param total effects of all nodes at their highest step
 * @param cost text of the cost of all nodes
 */
class SkillTree(
    val pages: List<NodeMap> = emptyList(),
    val total: List<SkillEffect> = emptyList(),
    val cost: String = ""
)

/***
 * @param talentIds talents of the characters it applies to
 * @param type parameter_type
 */
data class SkillEffect(val talentIds: List<Int>, val type: Int, val value: Int)

class MasteryRole(val id: Int, val name: String, val iconRes: Int, val slots: List<MasterySlot>)

/***
 * @param steps sorted by level and stars
 */
class MasterySlot(val id: Int, val name: String, val steps: List<MasteryStep>) {

    /** Items to pay from a step to the highest one, or from the start when it is the highest one already */
    fun remainingItems(index: Int): Map<Int, Int> = steps
        .drop(if (index >= steps.lastIndex) 0 else index + 1)
        .groupBy({ it.itemId }, { it.itemCount })
        .mapValues { it.value.sum() }
}

/***
 * @param level 1–5
 * @param star 0–5
 * @param itemCount cost to reach this step from the one before
 */
class MasteryStep(val level: Int, val star: Int, val value: String, val iconUrl: String, val itemId: Int, val itemCount: Int)

object PrincessKnight {
    private const val TP_CHARGE = 14

    /***
     * Values of talent_skill_enhance_data and team_skill_enhance_data
     * 100–103 are whole percents in these two tables, but 1/10000 in role mastery, see [RoleMastery.format]
     */
    fun format(parameterType: Int, value: Int): String = when (parameterType) {
        TP_CHARGE -> "+$value"
        in 100..103 -> "+$value%"
        else -> "+%.2f".format(Locale.US, value / 100.0).trimEnd('0').removeSuffix(".") + "%"
    }

    /** Adds up the effects of the same kind. Effects for all talents come first */
    fun total(effects: List<SkillEffect>): List<SkillEffect> = effects.groupBy { it.talentIds to it.type }
        .map { (key, same) -> SkillEffect(key.first, key.second, same.sumOf { it.value }) }
        .sortedWith(compareByDescending<SkillEffect> { it.talentIds.size }.thenBy { it.talentIds.firstOrNull() }.thenBy { it.type })
}
