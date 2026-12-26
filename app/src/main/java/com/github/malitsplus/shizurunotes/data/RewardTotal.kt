package com.github.malitsplus.shizurunotes.data

import java.time.LocalDateTime
import java.time.temporal.ChronoUnit
import java.util.Locale

/***
 * Everything a player can get once in one schedule
 * @param note what is included
 * @param pictures sum of all sources
 * @param sources title and rewards of the quests, missions and scores
 */
class RewardTotal(
    val note: String,
    val pictures: List<Picture>,
    val sources: List<Pair<String, List<Picture>>>
) {
    var isExpanded = false

    companion object {
        private const val JEWEL = 8
        private const val MANA = 12
        private const val RESET_HOUR = 5L

        fun merge(rewards: List<RewardData>): List<RewardData> =
            merge(rewards, { it.rewardType to it.rewardId }, { it.rewardNum })
                .map { (item, count) -> RewardData(item.first, item.second, count, 0) }

        /***
         * One entry for each item. Jewels first, then from few to many, mana last
         * @param item type and id
         */
        fun <T> merge(rewards: List<T>, item: (T) -> Pair<Int, Int>, count: (T) -> Int): List<Pair<Pair<Int, Int>, Int>> = rewards
            .groupBy(item)
            .map { (id, same) -> id to same.sumOf(count) }
            .sortedWith(compareBy({ it.first.first != JEWEL }, { it.first.first == MANA }, { it.second }, { it.first.first }, { it.first.second }))

        /** Number of days with daily missions, a day starts at 05:00 */
        fun gameDays(start: LocalDateTime, end: LocalDateTime): Int = maxOf(
            0, ChronoUnit.DAYS.between(start.minusHours(RESET_HOUR).toLocalDate(), end.minusHours(RESET_HOUR).toLocalDate()).toInt() + 1
        )
    }
}

/** Large numbers in units of 10,000 when nothing is lost */
fun shortNumber(value: Long): String =
    if (value >= 100_000 && value % 10_000 == 0L) "%,d만".format(Locale.US, value / 10_000) else "%,d".format(Locale.US, value)

/** Rounded down for the HP of bosses */
fun roundNumber(value: Long): String = when {
    value >= 100_000_000 -> "%,d.%d억".format(Locale.US, value / 100_000_000, value / 10_000_000 % 10).replace(".0", "")
    value >= 100_000 -> "%,d만".format(Locale.US, value / 10_000)
    else -> "%,d".format(Locale.US, value)
}
