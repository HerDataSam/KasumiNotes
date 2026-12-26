package com.github.malitsplus.shizurunotes

import com.github.malitsplus.shizurunotes.data.PrincessKnight
import com.github.malitsplus.shizurunotes.data.mergeRanges
import com.github.malitsplus.shizurunotes.db.ContentRecord
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDateTime

class ContentTest {
    @Test
    fun princessKnightUnits() {
        assertEquals("+6", PrincessKnight.format(14, 6))
        assertEquals("+3%", PrincessKnight.format(100, 3))
        assertEquals("+3%", PrincessKnight.format(103, 3))
        assertEquals("+1.5%", PrincessKnight.format(1, 150))
    }

    @Test
    fun mergesCountsWithTheSameCost() {
        assertEquals(
            listOf(1..2 to 10, 3..3 to 20, 5..5 to 20),
            mergeRanges(listOf(1 to 10, 2 to 10, 3 to 20, 5 to 20))
        )
        assertEquals(emptyList<Pair<IntRange, Int>>(), mergeRanges(emptyList()))
    }

    @Test
    fun recordHandlesMissingAndMultilineValues() {
        val record = ContentRecord(mapOf("a" to "12", "b" to "x\\ny", "c" to null))
        assertEquals(12, record.int("a"))
        assertEquals(0, record.int("c"))
        assertEquals("", record.text("missing"))
        assertEquals("x\ny", record.text("b"))
        assertEquals("x y", record.line("b"))
    }

    @Test
    fun recordReadsTimesWithSingleDigitHours() {
        val record = ContentRecord(mapOf("a" to "2025/03/13 8:00:00", "b" to ""))
        assertEquals(LocalDateTime.of(2025, 3, 13, 8, 0), record.time("a"))
        assertEquals(null, record.time("b"))
    }

    @Test
    fun recordRemovesColorTags() {
        val record = ContentRecord(mapOf("a" to "[FF7C4E,D62146]x[-]y [z]"))
        assertEquals("xy [z]", record.text("a"))
    }
}
