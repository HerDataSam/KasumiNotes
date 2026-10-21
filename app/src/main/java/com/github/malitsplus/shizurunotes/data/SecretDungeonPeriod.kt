package com.github.malitsplus.shizurunotes.data

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.db.Column
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class SecretDungeonPeriod(
    @Column("dungeon_area_id") val dungeonAreaId: Int,
    @Column("dungeon_name") val dungeonName: String = "",
    val description: String = "",
    @Column("teaser_time") val teaserTimeString: String = "",
    @Column("start_time") val startTimeString: String = "",
    @Column("count_start_time") val countStartTimeString: String = "",
    @Column("end_time") val endTimeString: String = "",
    @Column("close_time") val closeTimeString: String = ""
) {
    val teaserTime: LocalDateTime by lazy { parseTime(teaserTimeString) }
    val startTime: LocalDateTime by lazy { parseTime(startTimeString) }
    val countStartTime: LocalDateTime by lazy { parseTime(countStartTimeString) }
    val endTime: LocalDateTime by lazy { parseTime(endTimeString) }
    val closeTime: LocalDateTime by lazy { parseTime(closeTimeString) }

    private val pattern = DateTimeFormatter.ofPattern(I18N.getString(R.string.text_year_month_day_format))

    val title: String by lazy {
        I18N.getString(R.string.secret_dungeon_d_s_year_month,
            dungeonAreaId % 100, dungeonName,
            startTime.year % 100, startTime.month.value)
    }

    val isBeforeTeaser: Boolean
        get() = LocalDateTime.now().isBefore(teaserTime)

    val teaserTimeStringStr: String
        get() = I18N.getString(R.string.secret_dungeon_teaser_time, teaserTime.format(pattern))

    val startTimeStringStr: String
        get() = I18N.getString(R.string.secret_dungeon_start_time, startTime.format(pattern))

    val endTimeStringStr: String
        get() = I18N.getString(R.string.secret_dungeon_end_time, endTime.format(pattern))

    val dungeonFloor = mutableListOf<SecretDungeon>()

    val secretDungeonPeriod: SecretDungeonPeriod get() = this

    private fun parseTime(timeStr: String): LocalDateTime {
        if (timeStr.isBlank()) return LocalDateTime.now()
        val formatters = listOf(
            DateTimeFormatter.ofPattern("yyyy/MM/dd H:mm:ss"),
            DateTimeFormatter.ofPattern("yyyy/M/d H:m:s"),
            DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss")
        )
        for (f in formatters) {
            try { return LocalDateTime.parse(timeStr, f) } catch (_: Exception) {}
        }
        return LocalDateTime.now()
    }
}
