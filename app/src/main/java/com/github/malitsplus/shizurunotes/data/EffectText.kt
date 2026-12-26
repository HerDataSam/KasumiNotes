package com.github.malitsplus.shizurunotes.data

import java.util.Locale
import kotlin.math.ceil

/***
 * An action of the hidden enemy that casts the battle effects
 * @param values action_value_1–7
 * @param onMonsters whether it is cast on the monsters' side
 */
class EffectAction(
    val type: Int,
    val detail1: Int,
    val detail2: Int,
    private val values: List<Double>,
    private val level: Int,
    val onMonsters: Boolean
) {
    private fun value(index: Int) = values[index] + values[index + 1] * level

    val param = detail1 % 1000 / 10
    val isReduce = detail1 % 10 == 1

    /** Not affected by debuffs */
    val isConstant = detail1 / 1000 == 1

    /** The change is a percentage of the current value, so it compounds */
    val isCurrentPercent = type == BUFF && values[0].toInt() == CURRENT_PERCENT

    val valueText: String
        get() = when (type) {
            BUFF -> number(ceil(round(value(1)))).let {
                when (values[0].toInt()) {
                    2 -> "$it%"
                    CURRENT_PERCENT -> "현재값의 $it%"
                    else -> it
                }
            }
            HEAL_DOWN -> number(round((values[0] + values[3] * level) * 100)) + "%"
            SPEED -> "×" + number(value(0))
            REGENERATION -> number(value(0)) + "/s"
            else -> number(value(0))
        }

    /** Whether an effect text already has the value, such as 물리 데미지 50％ 컷 */
    fun isWrittenIn(text: String): Boolean {
        val compact = text.filterNot { it.isWhitespace() }.replace('％', '%')
        return when {
            type == DAMAGE_CUT -> WRITTEN_CUT.findAll(compact).any {
                it.groupValues[2] == valueText && (it.groupValues[1].isEmpty() || it.groupValues[1] == CUT_KINDS[detail1])
            }
            type == BUFF && param == MAX_HP && isReduce -> compact.contains("최대HP가${valueText}감소")
            else -> false
        }
    }

    private fun round(value: Double) = Math.round(value * 1e6) / 1e6

    private fun number(value: Double) = "%,.2f".format(Locale.US, value).trimEnd('0').removeSuffix(".")

    companion object {
        const val SPEED = 8
        const val BUFF = 10
        const val TP = 16
        const val REGENERATION = 48
        const val HEAL_DOWN = 59
        const val DAMAGE_CUT = 72
        private const val CURRENT_PERCENT = 3
        private const val MAX_HP = 0
        private val WRITTEN_CUT = Regex("""(물리|마법)?데미지(\d+)%컷""")

        /** detail1 of a damage cut, the other value is both */
        private val CUT_KINDS = mapOf(1 to "물리", 2 to "마법")
    }
}

/***
 * Puts the values of the actions after the size words in an effect text, such as (대). Percentages that are already in
 * the text are values too
 * @param isBonus bonus of a character in an event, where the allies are the characters
 */
class EffectText(text: String, actions: List<EffectAction>, isBonus: Boolean = false) {
    val text: String

    /** Positions of the values in [text] */
    val valueRanges: List<IntRange>
    val usedActions: Set<EffectAction>

    init {
        // Line breaks can be in the middle of a word, so search without spaces
        val positions = text.indices.filterNot { text[it].isWhitespace() }
        val compact = positions.map { text[it] }.joinToString("")
        val used = mutableSetOf<EffectAction>()
        val ranges = mutableListOf<IntRange>()
        val result = StringBuilder()
        var copied = 0
        SIZE.findAll(compact).forEach { size ->
            val matched = find(compact, size.range, actions, isBonus)
            // Several different values, so it isn't clear which one is meant
            val value = matched.map { it.valueText }.distinct().singleOrNull() ?: return@forEach
            used += matched
            val end = positions[size.range.last] + 1
            result.append(text, copied, end).append(' ')
            ranges += result.length until result.length + value.length
            result.append(value)
            copied = end
        }
        this.text = result.append(text, copied, text.length).toString()
        valueRanges = ranges + PERCENT.findAll(this.text).map { it.range }.filter { range -> ranges.none { it.first <= range.last && range.first <= it.last } }
        usedActions = used
    }

    private fun find(text: String, size: IntRange, actions: List<EffectAction>, isBonus: Boolean): List<EffectAction> {
        val from = SEPARATOR.findAll(text.substring(0, size.first)).lastOrNull()?.range?.last ?: -1
        val clause = text.substring(from + 1, size.first)
        val change = CHANGE.find(text, size.last + 1)?.takeIf { it.range.first - size.last <= MAX_DISTANCE }?.value ?: return emptyList()
        val onMonsters = when {
            isBonus -> clause.contains("적전체")
            // The allies and enemies of a boss, there are no actions to compare
            clause.contains("적전원") || clause.contains("아군") -> return emptyList()
            clause.contains("몬스터") || clause.contains("섀도우") -> true
            clause.contains("캐릭터") -> false
            else -> null
        }
        val candidates = actions.filter { onMonsters == null || it.onMonsters == onMonsters }
        if (change == "회복") {
            if (!clause.contains("TP")) return emptyList()
            return if (clause.contains("지속")) candidates.filter { it.type == EffectAction.REGENERATION && it.detail2 == REGENERATION_TP }
            else candidates.filter { it.type == EffectAction.TP && it.detail1 in TP_RECOVERY }
        }
        val isReduce = change == "감소"
        if (clause.contains("행동속도"))
            return candidates.filter { it.type == EffectAction.SPEED && it.detail1 == if (isReduce) SLOW else HASTE }
        if (clause.contains("회복량")) return candidates.filter { isReduce && it.type == EffectAction.HEAL_DOWN }
        val params = PARAMS.filter { (word, _) -> clause.contains(word) }.flatMap { it.second }.distinct()
        val isConstant = CONSTANT.any { text.contains(it) }
        val buffs = candidates.filter {
            it.type == EffectAction.BUFF && it.param in params && it.isReduce == isReduce && it.isConstant == isConstant
        }
        // A phrase about two stats needs both
        return buffs.takeIf { params.all { param -> buffs.any { it.param == param } } }.orEmpty()
    }

    private companion object {
        val SIZE = Regex("""\((소|중|대|특대|극대|절대)\)""")

        val PERCENT = Regex("""\d[\d,]*[%％]""")

        /** Between two phrases, but not the slash of 물리/마법 */
        val SEPARATOR = Regex("""[.「]|(?<!물리)/|\((소|중|대|특대|극대|절대)\)""")
        val CHANGE = Regex("증가|감소|회복")
        const val MAX_DISTANCE = 4
        val CONSTANT = listOf("감소불가", "감소의영향을받지않는다")
        val PARAMS = listOf(
            "물리공격력" to listOf(1), "물리방어력" to listOf(2), "마법공격력" to listOf(3), "마법방어력" to listOf(4),
            "물리크리티컬" to listOf(6), "마법크리티컬" to listOf(7), "물리와마법크리티컬" to listOf(6, 7), "물리/마법공격력" to listOf(1, 3), "물리/마법방어력" to listOf(2, 4),
            "TP상승" to listOf(8), "HP흡수" to listOf(9)
        )
        const val SLOW = 1
        const val HASTE = 2
        const val REGENERATION_TP = 4
        val TP_RECOVERY = listOf(1, 4)
    }
}
