package com.github.malitsplus.shizurunotes.data

import com.github.malitsplus.shizurunotes.utils.withoutNoise
import java.math.BigDecimal
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/***
 * How dates and numbers are written in the whole app, texts from the database stay as they are.
 * See the tests for examples
 */
object Format {
    private val DATE = DateTimeFormatter.ofPattern("yyyy.MM.dd", Locale.US)
    private val DATE_THIS_YEAR = DateTimeFormatter.ofPattern("MM.dd", Locale.US)
    private val TIME = DateTimeFormatter.ofPattern("HH:mm", Locale.US)

    /** Not the ids: marks and units, attack patterns and the details of an unknown effect */
    private val LONG_NUMBER = Regex(
        """(?<![\d.,#A-Za-z_])(?<!ID: |ID |패턴|패턴 |패턴을 |Pattern )(?<!(?:내용|doing) \[[\d, -]{0,60})\d{4,}(?!\d)"""
    )

    fun date(time: LocalDateTime, now: LocalDateTime = LocalDateTime.now()): String =
        time.format(if (time.year == now.year) DATE_THIS_YEAR else DATE)

    fun time(time: LocalDateTime): String = time.format(TIME)

    fun dateTime(time: LocalDateTime, now: LocalDateTime = LocalDateTime.now()): String = date(time, now) + " " + time(time)

    fun dates(start: LocalDateTime, end: LocalDateTime, now: LocalDateTime = LocalDateTime.now()): String =
        listOf(date(start, now), date(end, now)).distinct().joinToString(" ~ ")

    fun period(start: LocalDateTime, end: LocalDateTime, now: LocalDateTime = LocalDateTime.now()): String =
        dateTime(start, now) + " ~ " + dateTime(end, now)

    /** @param language as in the settings */
    fun month(time: LocalDateTime, language: String): String =
        time.format(if (language == "ko") DateTimeFormatter.ofPattern("yyyy년 M월", Locale.KOREAN) else DateTimeFormatter.ofPattern("MMM yyyy", Locale(language)))

    fun number(value: Long): String = "%,d".format(Locale.US, value)

    fun number(value: Int): String = number(value.toLong())

    /** 1.4, 2, 1,234.5 */
    fun number(value: BigDecimal): String {
        val (whole, fraction) = (value.abs().stripTrailingZeros().toPlainString() + ".").split(".")
        return (if (value.signum() < 0) "-" else "") + "%,d".format(Locale.US, whole.toBigInteger()) + if (fraction.isEmpty()) "" else ".$fraction"
    }

    fun number(value: Double): String = number(value.withoutNoise().toBigDecimal())

    fun signed(value: Long): String = (if (value > 0) "+" else "") + number(value)

    fun count(value: Long): String = "×" + number(value)

    /** Adds the separators to the numbers of a finished text, but not to ids */
    fun grouped(text: String): String = LONG_NUMBER.replace(text) { number(BigDecimal(it.value)) }
}

/** Large numbers in units of 10,000 when nothing is lost */
fun shortNumber(value: Long): String =
    if (value >= 100_000 && value % 10_000 == 0L) Format.number(value / 10_000) + "만" else Format.number(value)

/** Rounded down for the HP of bosses */
fun roundNumber(value: Long): String = when {
    value >= 100_000_000 -> "%,d.%d억".format(Locale.US, value / 100_000_000, value / 10_000_000 % 10).replace(".0", "")
    value >= 100_000 -> Format.number(value / 10_000) + "만"
    else -> Format.number(value)
}
