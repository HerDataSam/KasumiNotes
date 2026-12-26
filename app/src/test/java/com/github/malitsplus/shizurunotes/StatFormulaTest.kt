package com.github.malitsplus.shizurunotes

import com.github.malitsplus.shizurunotes.data.EnhanceRate
import com.github.malitsplus.shizurunotes.data.ExLoadout
import com.github.malitsplus.shizurunotes.data.Property
import com.github.malitsplus.shizurunotes.data.StatFormula
import com.github.malitsplus.shizurunotes.data.UnitCoefficient
import org.junit.Assert.assertEquals
import org.junit.Test

class StatFormulaTest {
    private fun atk(value: Double) = Property().apply { atk = value }
    private fun magic(value: Double) = Property().apply { magicStr = value }
    private fun sum(items: List<Property>) = items.fold(Property()) { sum, item -> sum.plusEqual(item) }

    // values of the DB for level 300, rank 35, rarity 6, everything at its maximum
    @Test
    fun pecorineAttack() {
        val base = StatFormula.base(atk(92.82), atk(19.64), atk(16434.0), null, 300, 35)
        assertEquals(23106.0, base.atk, 0.0)
        val equipments = listOf(577.0 to 115.4, 559.0 to 111.8).map { (base, rate) ->
            StatFormula.equipment(atk(base), listOf(EnhanceRate(atk(rate))), 5)
        }
        val unique2 = (0..5).map { StatFormula.equipment(atk(800.0), listOf(EnhanceRate(atk(800.0), 1)), it).atk.toInt() }
        assertEquals(listOf(800, 1600, 2400, 3200, 4000, 4800), unique2)
        val total = sum(equipments + base + atk(715.0) + atk(4800.0)).rounded
        assertEquals(30893.0, total.atk, 0.0)
        val slots = listOf(900.0, 134.0, 320.0).map { atk(it) }
        assertEquals(listOf(2781, 414, 989), slots.map { ExLoadout.bonus(total, listOf(it)).atk.toInt() })
        assertEquals(35077.0, total.atk + ExLoadout.bonus(total, slots).atk, 0.0)
    }

    @Test
    fun kyaruMagicAttack() {
        val base = StatFormula.base(magic(1832.6), magic(19.6), magic(40856.0), null, 300, 35)
        val equipments = listOf(606.0 to 121.2, 588.0 to 117.6, 493.0 to 98.6, 569.0 to 113.8, 531.0 to 106.2, 512.0 to 102.4)
            .map { (base, rate) -> StatFormula.equipment(magic(base), listOf(EnhanceRate(magic(rate))), 5) }
        val unique1 = StatFormula.equipment(magic(94.0), listOf(EnhanceRate(magic(4.7), 2)), 300)
        assertEquals(1500.0, unique1.magicStr, 0.0)
        val unique2 = StatFormula.equipment(magic(400.0), listOf(EnhanceRate(magic(400.0), 1)), 5)
        assertEquals(2400.0, unique2.magicStr, 0.0)
        val total = sum(equipments + base + unique1 + unique2 + magic(1105.0)).rounded
        assertEquals(60858.0, total.magicStr, 0.0)
        val slots = listOf(1188.0, 800.0, 467.0).map { magic(it) }
        assertEquals(listOf(7230, 4869, 2843), slots.map { ExLoadout.bonus(total, listOf(it)).magicStr.toInt() })
        assertEquals(75800.0, total.magicStr + ExLoadout.bonus(total, slots).magicStr, 0.0)
    }

    @Test
    fun baseIsRoundedOnceAndRankOnlyAffectsTheFirstSixStats() {
        // 0.3 + 0.1 * 1 + 0.1 * 1 = 0.5, rounded up; rounding each part would give 0
        assertEquals(1.0, StatFormula.base(atk(0.3), atk(0.1), null, null, 1, 1).atk, 0.0)
        val growth = Property().apply { physicalCritical = 1.0; magicCritical = 1.0 }
        val base = StatFormula.base(null, growth, null, null, 10, 5)
        assertEquals(15.0, base.physicalCritical, 0.0)
        assertEquals(10.0, base.magicCritical, 0.0)
    }

    @Test
    fun enhancementBracketsAreRoundedUpTogether() {
        // unique equipment 131301
        val rates = listOf(EnhanceRate(atk(0.7), 301), EnhanceRate(atk(0.5), 2, 260), EnhanceRate(atk(0.5), 261, 300))
        fun at(level: Int) = StatFormula.equipment(atk(10.0), rates, level).atk.toInt()
        assertEquals(10, at(1))
        assertEquals(11, at(2))
        assertEquals(10 + 130, at(260)) // 129.5
        assertEquals(10 + 130, at(261))
        assertEquals(10 + 150, at(300)) // 149.5
        assertEquals(10 + 199, at(370)) // 149.5 + 49
        assertEquals(10, StatFormula.equipment(atk(10.0), emptyList(), 5).atk.toInt())
    }

    @Test
    fun combatPowerFollowsCalcOverall() {
        val coefficient = UnitCoefficient(
            propertyHp = 0.1, propertyAtk = 1.0, propertyDef = 4.5, skillLvCoefficient = 10.0, exskillEvolutionCoefficient = 15,
            overallCoefficient = 1.0, skill1EvolutionCoefficient = 10, skill1EvolutionSlvCoefficient = 1.2,
            skill2EvolutionCoefficient = 10, skill2EvolutionSlvCoefficient = 1.2, ubEvolutionCoefficient = 200, ubEvolutionSlvCoefficient = 1.5
        )
        val property = Property().apply { hp = 1000.0; atk = 500.0; def = 10.0 } // 645
        fun power(rarity: Int, unique: Boolean, unique2: Boolean, exPower: Int = 0) =
            StatFormula.combatPower(property, coefficient, rarity, 100, unique, unique2, exPower)
        assertEquals(645 + 4000, power(4, unique = false, unique2 = false))
        assertEquals(645 + 4150, power(5, unique = false, unique2 = false))
        // UB 350, skill 1 130, skill 2 130, EX skill 115
        assertEquals(645 + 7250, power(6, unique = true, unique2 = true))
        assertEquals(645 + 6950, power(6, unique = true, unique2 = false))
        assertEquals(645 + 7250 + 30, power(6, unique = true, unique2 = true, exPower = 30))
    }
}
