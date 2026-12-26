package com.github.malitsplus.shizurunotes.data

import java.util.Locale

/***
 * @param rarity number of stars in the picture, see [rarity]
 * @param markId series, 0 = none
 * @param guild name of the guild that starts with it, empty = none
 */
class Relic(
    val id: Int,
    val name: String,
    rarity: Int,
    val markId: Int,
    val markName: String,
    val markCount: Int,
    val price: Long,
    val jewels: Int,
    val effect: String,
    val description: String,
    val guild: String,
    val iconUrl: String
) {
    /** The highest relic of a series has rarity 3 in the database, but 4 stars. Only these count as 5 relics */
    val rarity = if (rarity == 3 && markCount == 5) 4 else rarity
    val stars get() = "★".repeat(rarity)
    val badge get() = if (markId == 0) "" else "$markName+$markCount"

    /** @param query words that must all be in the name, the effect or the series */
    fun matches(query: String, markId: Int, rarity: Int): Boolean =
        (markId == 0 || this.markId == markId) && (rarity == 0 || this.rarity == rarity) &&
                query.split(" ").all { word -> listOf(name, effect, markName, guild).any { it.contains(word, ignoreCase = true) } }
}

/***
 * @param effects required number of relics to the effect
 */
class RelicSeries(val id: Int, val name: String, val description: String, val effects: List<Pair<Int, String>>)

/***
 * Battle cell of the map
 * @param type 1 = NORMAL, 2 = EXTREME, 3 = BOSS
 * @param rewardId the first digit is the difficulty from which the quest appears
 */
class LabyrinthQuest(val id: Int, val type: Int, val rewardId: Int, val level: Int) {
    val area get() = id / 100000 % 10

    companion object {
        const val BOSS = 3
        const val DIFFICULTIES = 5

        /***
         * Quests of a difficulty. The bosses get stronger with it, and difficulty 1 ends after area 3.
         * This is derived from the ids, levels and rewards, there is no column for it
         */
        fun ofDifficulty(quests: List<LabyrinthQuest>, difficulty: Int): List<LabyrinthQuest> {
            val (bosses, others) = quests.partition { it.type == BOSS }
            return others.filter { it.rewardId / 100 <= difficulty } + bosses.groupBy { it.area }.values.flatMap { area ->
                val tiers = area.groupBy { it.rewardId to it.level }.toSortedMap(compareBy({ it.second }, { it.first })).values.toList()
                tiers.getOrNull(difficulty - 1 - (DIFFICULTIES - tiers.size)).orEmpty()
            }
        }
    }
}

/***
 * Values of the alpha enhancement
 */
object AlphaEnhance {
    /** Like the parameter types of the skill trees */
    const val TALENT_BONUS = 104

    /** Effects without a parameter type are this number plus effect_type */
    const val OTHER = 1000
    const val START_RUPEES = OTHER + 3
    const val START_RELIC = OTHER + 6

    fun format(type: Int, value: Int): String = when (type) {
        START_RUPEES, START_RELIC -> "%,d".format(Locale.US, value)
        in 105..110 -> "${value / 100}"
        in 100..103, in OTHER..Int.MAX_VALUE -> "$value%"
        else -> "%.2f".format(Locale.US, value / 100.0).trimEnd('0').removeSuffix(".") + "%"
    }
}

/***
 * Reward for reaching a number of points in total
 */
class PointReward(val points: Long, val picture: Picture) {
    var isReached = false
    var isNext = false
}

/** Index of the first reward that needs more points, the last one when all are reached */
fun nextReward(rewards: List<PointReward>, points: Long): Int =
    rewards.indexOfFirst { it.points > points }.takeIf { it >= 0 } ?: rewards.lastIndex
