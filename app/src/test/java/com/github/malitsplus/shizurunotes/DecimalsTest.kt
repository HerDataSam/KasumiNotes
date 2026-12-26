package com.github.malitsplus.shizurunotes

import com.github.malitsplus.shizurunotes.data.action.ActionValue
import com.github.malitsplus.shizurunotes.data.action.EActionValue
import com.github.malitsplus.shizurunotes.utils.Utils
import com.github.malitsplus.shizurunotes.utils.withoutNoise
import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigDecimal

class DecimalsTest {
    @Test
    fun removesFloatNoise() {
        assertEquals("1.4", 1.400000000001.withoutNoise().toString())
        assertEquals("0.3", (0.1 + 0.2).withoutNoise().toString())
        assertEquals("29.0", (0.29 * 100).withoutNoise().toString())
        assertEquals("-1.4", (-1.3999999999999).withoutNoise().toString())
        assertEquals("0.1", 0.1f.toDouble().withoutNoise().toString())
        assertEquals("1.4", BigDecimal("1.40000000000100").withoutNoise().toPlainString())
        assertEquals("0.3333333", (1 / 3.0).withoutNoise().toString())
    }

    @Test
    fun keepsRealValues() {
        listOf(
            0.0, 1.0, 0.0333, 0.033333, 1.000001, 12.000001, 0.000001, 12.5, 123456789.0, 36160692.0, 1234567.89, -0.25, 0.0000001234567,
            // Values of skills in the game
            0.0321818, 0.0001448, 0.0000225, 0.0000075, 0.0000889, 0.0000004
        ).forEach {
            assertEquals(it.toString(), it.withoutNoise().toString())
        }
        assertEquals("1.50", BigDecimal("1.50").withoutNoise().toPlainString())
        assertEquals(Double.NaN, Double.NaN.withoutNoise(), 0.0)
    }

    @Test
    fun roundIfNeedDropsNoiseAndZeros() {
        assertEquals("2", Utils.roundIfNeed(2.0))
        assertEquals("2", Utils.roundIfNeed(2.0000000000004))
        assertEquals("1.4", Utils.roundIfNeed(0.7 * 2.0000000000001))
    }

    /** Rounding down 28.999999999999996 must still give 28, so the calculated values stay as they are */
    @Test
    fun calculationKeepsTheExactValue() {
        val value = ActionValue(0.29 * 100, 0.0, EActionValue.Value1, EActionValue.Value2, null)
        assertEquals("28.999999999999996", value.initial)
    }
}
