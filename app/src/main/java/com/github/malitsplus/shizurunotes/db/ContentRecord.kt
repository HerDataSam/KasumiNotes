package com.github.malitsplus.shizurunotes.db

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

/***
 * A row of a query result. Tables that are only displayed don't get entity classes of their own
 */
class ContentRecord(private val values: Map<String, String?>) {
    fun int(column: String): Int = values[column]?.toIntOrNull() ?: 0
    fun long(column: String): Long = values[column]?.toLongOrNull() ?: 0

    /** Without color tags such as [FF7C4E,D62146] and [-] */
    fun text(column: String): String = values[column].orEmpty().replace("\\n", "\n").replace(COLOR_TAG, "")

    fun time(column: String): LocalDateTime? = try {
        LocalDateTime.parse(values[column].orEmpty(), TIME_FORMAT)
    } catch (e: DateTimeParseException) {
        null
    }

    /** On a single line */
    fun line(column: String): String = text(column).replace("\n", " ")

    private companion object {
        val TIME_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy/M/d H:m:s")
        val COLOR_TAG = Regex("""\[(-|[0-9A-Fa-f]{6}(,[0-9A-Fa-f]{6})*)]""")
    }
}
