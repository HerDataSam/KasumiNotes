package com.github.malitsplus.shizurunotes

import com.github.malitsplus.shizurunotes.data.Format
import com.github.malitsplus.shizurunotes.data.roundNumber
import com.github.malitsplus.shizurunotes.data.shortNumber
import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigDecimal
import java.time.LocalDateTime

class FormatTest {
    private val now = LocalDateTime.of(2026, 12, 26, 22, 0)
    private val start = LocalDateTime.of(2026, 12, 2, 12, 0)
    private val end = LocalDateTime.of(2026, 12, 7, 4, 59)
    private val nextYear = LocalDateTime.of(2027, 1, 3, 4, 59)

    @Test
    fun currentYearIsLeftOut() {
        assertEquals("12.02", Format.date(start, now))
        assertEquals("2027.01.03", Format.date(nextYear, now))
        assertEquals("2026.12.02", Format.date(start, nextYear))
    }

    @Test
    fun periods() {
        assertEquals("12.02 12:00 ~ 12.07 04:59", Format.period(start, end, now))
        assertEquals("12.02 ~ 2027.01.03", Format.dates(start, nextYear, now))
        assertEquals("12.02", Format.dates(start, start.plusHours(3), now))
        assertEquals("2026년 12월", Format.month(start, "ko"))
        assertEquals("Dec 2026", Format.month(start, "en"))
    }

    @Test
    fun numbers() {
        assertEquals("4,200,420,000", Format.number(4_200_420_000))
        assertEquals("-1,234.5", Format.number(BigDecimal("-1234.50")))
        assertEquals("2", Format.number(2.0))
        assertEquals("1.4", Format.number(1.4))
        assertEquals("0", Format.number(0.0))
        assertEquals("+1,500", Format.signed(1500))
        assertEquals("×30", Format.count(30))
        assertEquals("16.2억", roundNumber(1_620_000_000))
        assertEquals("10만", shortNumber(100_000))
    }

    @Test
    fun separatorsInFinishedText() {
        assertEquals("[4,200,420,000]의 대미지", Format.grouped("[4200420000]의 대미지"))
        assertEquals("(12,345.6 + 0.1234 * 스킬레벨 (360))", Format.grouped("(12345.6 + 0.1234 * 스킬레벨 (360))"))
        assertEquals("[-3,620 * 카운터 1의 값]", Format.grouped("[-3620 * 카운터 1의 값]"))
        assertEquals("마크 [ID: 407001]", Format.grouped("마크 [ID: 407001]"))
        assertEquals("행동 패턴을 10030102(으)로 변경한다.", Format.grouped("행동 패턴을 10030102(으)로 변경한다."))
        assertEquals(
            "불명의 효과 [18], 내용 [1, 100700203], 계수 [1,600.0]",
            Format.grouped("불명의 효과 [18], 내용 [1, 100700203], 계수 [1600.0]")
        )
        assertEquals("40,743 (+11,263)", Format.grouped("40743 (+11263)"))
        assertEquals("1,234", Format.grouped("1,234"))
    }
}
