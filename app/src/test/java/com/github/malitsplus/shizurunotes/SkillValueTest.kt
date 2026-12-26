package com.github.malitsplus.shizurunotes

import com.github.malitsplus.shizurunotes.data.Property
import com.github.malitsplus.shizurunotes.data.action.skillValue
import com.github.malitsplus.shizurunotes.data.action.wholeText
import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.RoundingMode

class SkillValueTest {
    private fun damage(initial: String, level: Int = 50000, stat: Double = 84000.0) =
        skillValue(initial, "1.0", level, stat).wholeText(RoundingMode.DOWN)

    @Test
    fun valuesAboveTheRangeOfInt() {
        assertEquals("4200420000", damage("5.0"))
        assertEquals("4200756000", damage("9.0"))
        assertEquals("4200924000", damage("11.0"))
        assertEquals("4201680000", damage("20.0"))
        // Twice around the range, so it was positive but wrong
        assertEquals("10000500000", damage("5.0", 100000, 100000.0))
    }

    @Test
    fun otherValuesAreTheSame() {
        assertEquals("0", skillValue("0.0", "0.0", 300, null).wholeText(RoundingMode.DOWN))
        assertEquals("-8", skillValue("-1.5", "-0.5", 14, null).wholeText(RoundingMode.DOWN))
        assertEquals("151", skillValue("0.1", "0.5", 301, null).wholeText(RoundingMode.UP))
        // Halves at the end of Float precision are not lost
        assertEquals("16777217", skillValue("16777217", "0.0", 1, null).wholeText(RoundingMode.DOWN))
    }

    @Test
    fun effectiveHpAboveTheRangeOfInt() {
        val property = Property().apply { setHp(1e9); setDef(900.0) }
        assertEquals(10_000_000_000L, property.effectivePhysicalHP)
    }
}
