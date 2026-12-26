package com.github.malitsplus.shizurunotes.data

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.db.Column
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class QuestArea(
    @Column("area_id") val areaId: Int,
    @Column("area_name") val areaName: String,
    @Column("map_type") val mapType: Int = 0,
    @Column("sheet_id") val sheetId: String = "",
    @Column("que_id") val queId: String = "",
    @Column("start_time") val startTimeString: String = "",
    @Column("end_time") val endTimeString: String = ""
) {
    val startTime: LocalDateTime by lazy {
        var parsed: LocalDateTime? = null
        val formatters = listOf(
            DateTimeFormatter.ofPattern("yyyy/MM/dd H:mm:ss"),
            DateTimeFormatter.ofPattern("yyyy/M/d H:m:s"),
            DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss")
        )
        for (f in formatters) {
            try {
                parsed = LocalDateTime.parse(startTimeString, f)
                break
            } catch (_: Exception) {}
        }
        parsed ?: LocalDateTime.now()
    }

    val areaNum: Int = areaId.rem(1000)

    val isExploration: Boolean
        get() = areaId >= Quest.EXPLORATION_AREA_ID

    val startTimeStr: String
        get() {
            val formatter = DateTimeFormatter.ofPattern(I18N.getString(R.string.text_year_month_day_format))
            if (startTime.isAfter(LocalDateTime.now())) {
                return I18N.getString(R.string.text_open, startTime.format(formatter))
            }
            return ""
        }

    val questType: Quest.QuestType by lazy {
        when (areaId) {
            in 11000..11999 -> Quest.QuestType.Normal
            in 12000..12999 -> Quest.QuestType.Hard
            in 13000..13999 -> Quest.QuestType.VeryHard
            else -> Quest.QuestType.Others
        }
    }
}
