package com.github.malitsplus.shizurunotes.data

import java.util.Locale

/***
 * Level of one talent
 * @param key preference that remembers the selected level
 * @param values level to the attack bonus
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
 * The rank follows from the materials that were used
 * @param points item id to the points for each one, other items give no points
 * @param totals points needed for each rank, starting with rank 1
 */
class KnightRank(private val points: Map<Int, Long>, private val totals: List<Long>) {
    val isEmpty get() = totals.isEmpty()

    fun points(itemId: Int, count: Long) = count * (points[itemId] ?: 0)

    fun points(steps: List<SkillStep>) = steps.sumOf { points(it.itemId, it.itemCount) }

    fun rank(points: Long) = totals.indexOfLast { it <= points } + 1

    /** Points needed for a rank, null = it doesn't exist */
    fun total(rank: Int): Long? = totals.getOrNull(rank - 1)

    val max get() = totals.size

    /** @param progress to the next rank, 0 to 1 */
    fun points(rank: Int, progress: Double): Long {
        val start = total(rank) ?: 0
        return start + (((total(rank + 1) ?: start) - start) * progress).toLong()
    }
}

/***
 * @param requires nodes that must be enhanced before
 */
class SkillNode(val id: Int, val requires: List<Int>, val steps: List<SkillStep>)

/***
 * @param effects total up to this step, steps must not be added up
 */
class SkillStep(val effects: List<SkillEffect>, val itemId: Int, val itemCount: Long, val mana: Long)

/***
 * Talent skills or master skills. The progress is a map of the node id to its level, without the nodes at level 0
 * @param pages node maps, growing from the bottom to the top like in the game
 * @param nodes in the order to unlock
 * @param iconUrls parameter_type to icon
 */
class SkillTree(
    val pages: List<NodeMap> = emptyList(),
    val nodes: List<SkillNode> = emptyList(),
    val iconUrls: Map<Int, String> = emptyMap(),
    val itemNames: Map<Int, String> = emptyMap()
) {
    private val nodeById = nodes.associateBy { it.id }
    val maxLevels = nodes.associate { it.id to it.steps.size }

    fun node(id: Int) = nodeById[id]

    fun isUnlocked(levels: Map<Int, Int>, node: SkillNode) = node.requires.all { it in levels }

    fun state(levels: Map<Int, Int>, node: SkillNode): NodeState = when (levels[node.id] ?: 0) {
        0 -> if (isUnlocked(levels, node)) NodeState.OPEN else NodeState.LOCKED
        node.steps.size -> NodeState.DONE
        else -> NodeState.IN_PROGRESS
    }

    /** Progress that ends at this node: it and everything it needs at the maximum, nothing that comes after it */
    fun fillTo(levels: Map<Int, Int>, id: Int): Map<Int, Int> {
        val result = levels.toMutableMap()
        val visited = mutableSetOf<Int>()
        val open = ArrayDeque(listOf(id))
        while (open.isNotEmpty()) {
            val node = nodeById[open.removeFirst()] ?: continue
            if (!visited.add(node.id)) continue
            result[node.id] = node.steps.size
            open += node.requires
        }
        return setLevel(result, id, 0) + (id to (maxLevels[id] ?: 0))
    }

    /** Without the node, the nodes after it are not possible either */
    fun setLevel(levels: Map<Int, Int>, id: Int, level: Int): Map<Int, Int> {
        if (level > 0) return levels + (id to level)
        val result = (levels - id).toMutableMap()
        // The nodes are in the order to unlock, so one pass is enough
        nodes.forEach { if (it.id in result && !isUnlocked(result, it)) result -= it.id }
        return result
    }

    fun total(levels: Map<Int, Int>): List<SkillEffect> =
        PrincessKnight.total(nodes.flatMap { node -> node.steps.getOrNull((levels[node.id] ?: 0) - 1)?.effects.orEmpty() })

    fun reachedSteps(levels: Map<Int, Int>): List<SkillStep> = nodes.flatMap { it.steps.take(levels[it.id] ?: 0) }

    fun remainingSteps(levels: Map<Int, Int>): List<SkillStep> = nodes.flatMap { it.steps.drop(levels[it.id] ?: 0) }

    /** The node to show first */
    fun lastReached(levels: Map<Int, Int>): Int? = (nodes.lastOrNull { it.id in levels } ?: nodes.firstOrNull())?.id

    fun save(levels: Map<Int, Int>) = levels.entries.joinToString(",") { "${it.key}:${it.value}" }

    /** Ignores nodes that don't exist any more */
    fun load(text: String): Map<Int, Int> = text.split(",").mapNotNull { entry ->
        val (id, level) = entry.split(":").map { it.toIntOrNull() }.takeIf { it.size == 2 } ?: return@mapNotNull null
        val max = maxLevels[id] ?: return@mapNotNull null
        if (id == null || level == null || level <= 0) null else id to minOf(level, max)
    }.toMap()
}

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

    /** parameter_type to value for the characters of one talent, sorted by type */
    fun forTalent(effects: List<SkillEffect>, talentId: Int): Map<Int, Int> = effects.filter { talentId in it.talentIds }
        .groupBy({ it.type }, { it.value }).mapValues { it.value.sum() }.toSortedMap()
}
