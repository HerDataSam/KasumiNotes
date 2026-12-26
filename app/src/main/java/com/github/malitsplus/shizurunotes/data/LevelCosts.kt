package com.github.malitsplus.shizurunotes.data

import androidx.annotation.DrawableRes
import com.github.malitsplus.shizurunotes.db.ExEquipmentEnhanceData
import com.github.malitsplus.shizurunotes.db.ExEquipmentRankUpData

/***
 * Cost of a range of levels or steps
 * @param totals level to the cost of reaching it from the lowest level
 */
class LevelCosts(private val totals: Map<Int, Long>) {
    val min = totals.keys.minOrNull() ?: 0
    val max = totals.keys.maxOrNull() ?: 0

    /** From the lowest level */
    fun total(level: Int): Long = totals[level] ?: 0

    /** From level to the highest level. At the highest level nothing is left to pay, so it is the total from the start */
    fun remaining(level: Int, max: Int = this.max): Long {
        val end = totals[max] ?: return 0
        return end - (totals[start(level, min, max)] ?: 0)
    }

    companion object {
        /** @param costs cost of each step, the first one leads to min + 1 */
        fun ofSteps(min: Int, costs: List<Long>): LevelCosts =
            LevelCosts(costs.runningFold(0L) { sum, cost -> sum + cost }.withIndex().associate { (index, total) -> min + index to total })

        fun start(level: Int, min: Int, max: Int): Int = if (level >= max) min else level.coerceAtLeast(min)
    }
}

/***
 * Costs of EX equipment levels. The first level of a rank also needs the limit break of that rank
 */
class ExEnhanceCosts(enhances: List<ExEquipmentEnhanceData>, rankUps: List<ExEquipmentRankUpData>) {
    private val gold = rankUps.associate { it.rankUpLevel to it.consumeGold.toLong() }
    private val newRanks = enhances.mapIndexed { index, it ->
        it.rankUpLevel.takeIf { rank -> rank in gold && rank != enhances.getOrNull(index - 1)?.rankUpLevel }
    }

    val points = LevelCosts.ofSteps(0, enhances.map { it.neededPoint.toLong() })
    val enhanceMana = LevelCosts.ofSteps(0, enhances.map { it.neededPoint.toLong() * it.neededMana })

    /** Number of limit breaks, one of the same equipment each */
    val rankUps = LevelCosts.ofSteps(0, newRanks.map { if (it == null) 0L else 1L })
    val rankUpMana = LevelCosts.ofSteps(0, newRanks.map { gold[it] ?: 0L })
}

/***
 * @param name read aloud and shown after a long press
 * @param link opened after a tap, null = nothing happens
 * @param isMarked something that was searched
 */
class Picture(val url: String?, val name: String, val caption: String, val link: ContentLink? = null, val isMarked: Boolean = false)

/***
 * @param title shown above the pictures, can be empty
 * @param link opened after a tap anywhere, null = nothing happens
 * @param imageRes bundled picture after the title, 0 = none
 * @param note at the end of the line with the title, can be empty
 */
class PictureGrid(
    val title: String,
    val pictures: List<Picture>,
    val link: ContentLink? = null,
    val state: ScheduleState? = null,
    @DrawableRes val imageRes: Int = 0,
    val note: String = ""
)

/***
 * Value with a few steps to choose from, see StepChips
 * @param value text of the step with the given index
 * @param detail smaller text below, can be empty
 * @param iconUrl shown in front of the value
 * @param pictures of the step with the given index
 */
class Stepper(
    val title: String,
    val labels: List<String>,
    val value: (Int) -> String,
    val detail: (Int) -> String = { "" },
    val iconUrl: String = "",
    val pictures: (Int) -> List<Picture> = { emptyList() }
) {
    var selected = labels.lastIndex
}
