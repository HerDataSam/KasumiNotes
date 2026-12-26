package com.github.malitsplus.shizurunotes

import com.github.malitsplus.shizurunotes.data.isSameDrop
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class QuestDropTest {
    @Test
    fun equipmentMatchesItsPieces() {
        assertTrue(isSameDrop(114461, 104461))
        assertTrue(isSameDrop(11001039, 10001039))
    }

    @Test
    fun newItemsWithTheSameLastDigitsDiffer() {
        assertFalse(isSameDrop(11061039, 11001039))
        assertFalse(isSameDrop(101039, 11001039))
    }
}
