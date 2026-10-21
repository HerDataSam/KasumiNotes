package com.github.malitsplus.shizurunotes.data

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.db.Column
import com.github.malitsplus.shizurunotes.db.DBHelper
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class SecretDungeon(
    @Column("dungeon_area_id") val dungeonAreaId: Int,
    @Column("wave_group_id") val waveGroupId: Int,
    val difficulty: Int = 0,
    @Column("floor_num") val floor: Int = 0,
    @Column("enemy_id_1") val enemyId1: Int = 0,
    @Column("enemy_id_2") val enemyId2: Int = 0,
    @Column("enemy_id_3") val enemyId3: Int = 0,
    @Column("enemy_id_4") val enemyId4: Int = 0,
    @Column("enemy_id_5") val enemyId5: Int = 0,
    @Column("start_time") val startTimeString: String = "",
    @Column("end_time") val endTimeString: String = ""
) {
    val dungeonBoss: List<Enemy> by lazy {
        val enemyIds = listOf(enemyId1, enemyId2, enemyId3, enemyId4, enemyId5).filter { it != 0 }
        val list = mutableListOf<Enemy>()
        DBHelper.get().getEnemy(enemyIds)?.forEach {
            list.add(it.enemy)
        }
        list
    }

    val startTime: LocalDateTime by lazy {
        val formatter = DateTimeFormatter.ofPattern("yyyy/MM/dd H:mm:ss")
        try {
            LocalDateTime.parse(startTimeString, formatter)
        } catch (_: Exception) {
            LocalDateTime.now()
        }
    }

    val endTime: LocalDateTime by lazy {
        val formatter = DateTimeFormatter.ofPattern("yyyy/MM/dd H:mm:ss")
        try {
            LocalDateTime.parse(endTimeString, formatter)
        } catch (_: Exception) {
            LocalDateTime.now()
        }
    }

    val difficultyText: String by lazy {
        I18N.getString(R.string.secret_dungeon_difficulty, difficulty)
    }

    val floorText: String by lazy {
        I18N.getString(R.string.secret_dungeon_floor, floor)
    }
}
