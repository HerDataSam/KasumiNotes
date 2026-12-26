package com.github.malitsplus.shizurunotes.utils

import java.math.BigDecimal
import java.math.RoundingMode

/** Precision of a 32-bit float, relative to the value */
private val FLOAT_PRECISION = BigDecimal("0.0000001")

/** Longer decimals than this are checked for noise */
private const val MAX_DECIMALS = 6
private val MAX_ERROR = BigDecimal("0.000001")

/***
 * Only for display, never for a value that is calculated or rounded later.
 * The error is relative, so real small values such as 0.0000225 keep all their digits.
 * @return the shortest decimal that is the same within the precision of a float, such as 1.4 for 1.400000000001
 */
fun BigDecimal.withoutNoise(): BigDecimal {
    val exact = stripTrailingZeros()
    if (exact.scale() <= MAX_DECIMALS) return this
    val decimals = maxOf(MAX_DECIMALS, 7 - (exact.precision() - exact.scale()))
    val error = (abs() * FLOAT_PRECISION).min(MAX_ERROR)
    val short = (0..decimals).firstNotNullOfOrNull { scale -> setScale(scale, RoundingMode.HALF_UP).takeIf { (this - it).abs() <= error } }
        ?: setScale(decimals, RoundingMode.HALF_UP)
    return if (short.compareTo(this) == 0) this else short
}

fun Double.withoutNoise(): Double =
    if (isNaN() || isInfinite()) this else BigDecimal.valueOf(this).withoutNoise().toDouble()
