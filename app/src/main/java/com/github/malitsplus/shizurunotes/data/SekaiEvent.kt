package com.github.malitsplus.shizurunotes.data

import com.github.malitsplus.shizurunotes.db.Column
import com.github.malitsplus.shizurunotes.db.DBHelper
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class SekaiEvent(
    @Column("sekai_id") val eventId: Int,
    val name: String,
    val description: String,
    @Column("boss_time_from") val bossTimeFrom: String = "",
    @Column("boss_time_to") val bossTimeTo: String = "",
    @Column("unit_name") val sekaiBossName: String = "",
    @Column("sekai_enemy_id") val SekaiBossId: Int
) {
    val startTime: LocalDateTime by lazy {
        val formatterDate = DateTimeFormatter.ofPattern("yyyy/MM/dd")
        val formatterDateTime = DateTimeFormatter.ofPattern("yyyy/MM/dd H:mm:ss")
        if (bossTimeFrom.length < 11) {
            try {
                LocalDate.parse(bossTimeFrom, formatterDate).atTime(0, 0)
            } catch (_: Exception) {
                LocalDateTime.now()
            }
        } else {
            try {
                LocalDateTime.parse(bossTimeFrom, formatterDateTime)
            } catch (_: Exception) {
                LocalDateTime.now()
            }
        }
    }

    val endTime: LocalDateTime by lazy {
        val formatterDateTime = DateTimeFormatter.ofPattern("yyyy/MM/dd H:mm:ss")
        try {
            LocalDateTime.parse(bossTimeTo, formatterDateTime)
        } catch (_: Exception) {
            LocalDateTime.now()
        }
    }

    val SekaiBoss: Enemy? by lazy {
        DBHelper.get().getSekaiEnemy(SekaiBossId)?.enemy
    }

    val sekaiEventName: String get() = name

    val sekaiEventText: String by lazy {
        val bossName = SekaiBoss?.name ?: ""
        "$name - $bossName"
    }
}
