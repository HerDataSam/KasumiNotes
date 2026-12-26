package com.github.malitsplus.shizurunotes

import com.github.malitsplus.shizurunotes.data.RewardTotal
import com.github.malitsplus.shizurunotes.data.roundNumber
import com.github.malitsplus.shizurunotes.data.shortNumber
import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Test

class RewardTotalTest {
    @Test
    fun daysStartAtFive() {
        fun days(start: String, end: String) = RewardTotal.gameDays(LocalDateTime.parse(start), LocalDateTime.parse(end))
        assertEquals("starts and ends in the afternoon", 8, days("2027-02-12T15:00:00", "2027-02-19T14:59:59"))
        assertEquals("ends before the next day starts", 5, days("2026-12-02T12:00:00", "2026-12-07T04:59:59"))
        assertEquals(1, days("2026-12-02T04:00:00", "2026-12-02T04:59:59"))
        assertEquals("before and after 05:00", 2, days("2026-12-02T04:00:00", "2026-12-02T05:00:00"))
        assertEquals("ended before it started", 0, days("2026-12-05T12:00:00", "2026-12-02T12:00:00"))
    }

    @Test
    fun numbers() {
        assertEquals(listOf("15,750", "99,999", "1,900만", "123,456"), listOf(15_750L, 99_999, 19_000_000, 123_456).map { shortNumber(it) })
        assertEquals(listOf("1,200", "350만", "2억", "4.9억", "12.3억"), listOf(1_200L, 3_509_999, 200_000_000, 490_000_000, 1_234_567_890).map { roundNumber(it) })
    }

    @Test
    fun mergesEqualItems() {
        val order = RewardTotal.merge(listOf(
            Triple(12, 94002, 100), Triple(2, 25011, 3000), Triple(2, 25102, 135), Triple(8, 91002, 150),
            Triple(2, 25102, 70), Triple(8, 91002, 30), Triple(4, 25102, 1)
        ), { it.first to it.second }, { it.third })
        assertEquals(listOf(8 to 180, 4 to 1, 2 to 205, 2 to 3000, 12 to 100), order.map { (item, count) -> item.first to count })
    }
}
