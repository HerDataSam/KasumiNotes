package com.github.malitsplus.shizurunotes.data

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.db.RoleMasteryData
import java.util.Locale
import kotlin.math.roundToLong

/***
 * Role mastery. Only applies in battle and is not part of the stats on the character screen
 */
object RoleMastery {
    private const val TP_CHARGE = 14

    /***
     * Uses the highest step of each slot. Each row is the total of that step, steps must not be added up
     * @return role_param_type -> value
     */
    fun maxValues(rows: List<RoleMasteryData>): Map<Int, Int> {
        return rows.groupBy { it.masteryId }.values
            .mapNotNull { steps -> steps.maxWithOrNull(compareBy({ it.slotLevel }, { it.enhanceLevel })) }
            .flatMap { listOf(it.roleParamType1 to it.enhanceValue1, it.roleParamType2 to it.enhanceValue2) }
            .filter { (type, value) -> type != 0 && value != 0 }
            .groupBy({ it.first }, { it.second })
            .mapValues { it.value.sum() }
            .toSortedMap()
    }

    /*** @return null for effects other than base stats */
    fun key(roleParamType: Int, isMagic: Boolean): PropertyKey? = when (roleParamType) {
        1 -> PropertyKey.hp
        2 -> if (isMagic) PropertyKey.magicStr else PropertyKey.atk
        3 -> PropertyKey.def
        4 -> PropertyKey.magicDef
        5 -> if (isMagic) PropertyKey.magicCritical else PropertyKey.physicalCritical
        else -> null
    }

    fun format(roleParamType: Int, value: Int): String {
        val isTp = roleParamType == TP_CHARGE
        val text = "%.1f".format(Locale.US, value / if (isTp) 10.0 else 100.0).removeSuffix(".0")
        return if (isTp) "+$text" else "+$text%"
    }

    /***
     * @param total stats including EX equipment
     */
    fun texts(values: Map<Int, Int>, total: Property, isMagic: Boolean): List<String> {
        // The database name of 7 is wrong, it actually raises the damage dealt, so database names are not used
        val effects = I18N.getStringArray(R.array.role_mastery_effects)
        return values.mapNotNull { (type, value) ->
            val key = key(type, isMagic)
            if (key != null) {
                val base = total.getItem(key).roundToLong()
                val bonus = ExLoadout.rate(base, value.toDouble()).toLong()
                "${key.description()} ${base + bonus} (+$bonus)"
            } else {
                effects.getOrNull(type - 6)?.let { "$it ${format(type, value)}" }
            }
        }
    }
}
