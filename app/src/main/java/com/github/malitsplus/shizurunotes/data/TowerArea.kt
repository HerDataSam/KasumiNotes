package com.github.malitsplus.shizurunotes.data

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.common.Statics
import com.github.malitsplus.shizurunotes.db.Column
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class TowerArea(
    @Column("tower_area_id") val areaId: Int,
    @Column("max_floor_num") val maxFloorNum: Int,
    @Column("cloister_quest_id") val cloisterId: Int,
    @Column("tower_ex_quest_id") val towerExQuestId: Int = 0,
    @Column("wave_group_id") val waveGroupId: Int = 0,
    @Column("start_time") val startTimeString: String = "",
    var minFloorNum: Int = 0
) {
    val startTime: LocalDateTime by lazy {
        val formatter = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss")
        try {
            LocalDateTime.parse(startTimeString, formatter)
        } catch (_: Exception) {
            LocalDateTime.now()
        }
    }

    val minFloorId: Int get() = 710000000 + areaId * 100000 + minFloorNum * 10 + 1
    val maxFloorId: Int get() = 710000000 + areaId * 100000 + maxFloorNum * 10 + 1
    val exQuestId: Int get() = 720000000 + areaId * 100000 + maxFloorNum * 10 + 1
    val minWaveId: Int get() = 710000000 + minFloorNum * 100 + 1
    val maxWaveId: Int get() = 710000000 + maxFloorNum * 100 + 100

    val towerWaveGroupMap = mutableMapOf<String, WaveGroup>()
    val towerString: String? get() = I18N.getString(R.string.tower_floor_from_d1_to_d2, minFloorNum, maxFloorNum)
    var bossId = 0

    val bossUrl: String
        get() = Statics.ICON_URL.format(bossId)

    val startTimeStr: String
        get() {
            val formatter = DateTimeFormatter.ofPattern(I18N.getString(R.string.text_year_month_day_format))
            if (startTime.isAfter(LocalDateTime.now())) {
                return I18N.getString(R.string.text_open, startTime.format(formatter))
            }
            return ""
        }
}
