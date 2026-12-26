package com.github.malitsplus.shizurunotes.data

import com.github.malitsplus.shizurunotes.db.Column
import com.github.malitsplus.shizurunotes.db.DBHelper

class SecretDungeon(
    @Column("dungeon_area_id") val dungeonAreaId: Int,
    @Column("wave_group_id") val waveGroupId: Int,
    val difficulty: Int = 0,
    @Column("floor_num") val floor: Int = 0,
    @Column("enemy_id_1") val enemyId1: Int = 0,
    @Column("enemy_id_2") val enemyId2: Int = 0,
    @Column("enemy_id_3") val enemyId3: Int = 0,
    @Column("enemy_id_4") val enemyId4: Int = 0,
    @Column("enemy_id_5") val enemyId5: Int = 0
) {
    val dungeonBoss: List<Enemy> by lazy {
        val enemyIds = listOf(enemyId1, enemyId2, enemyId3, enemyId4, enemyId5).filter { it != 0 }
        val list = mutableListOf<Enemy>()
        DBHelper.get().getEnemy(enemyIds)?.forEach {
            list.add(it.enemy)
        }
        list
    }
}
