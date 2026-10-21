package com.github.malitsplus.shizurunotes.db

import com.github.malitsplus.shizurunotes.data.Enemy
import com.github.malitsplus.shizurunotes.data.WaveGroup

class TowerWave(
    val id: Int,
    @Column("wave_group_id") val waveGroupId: Int,
    val odds: Int,
    @Column("enemy_id_1") val enemyId1: Int,
    @Column("enemy_id_2") val enemyId2: Int,
    @Column("enemy_id_3") val enemyId3: Int,
    @Column("enemy_id_4") val enemyId4: Int,
    @Column("enemy_id_5") val enemyId5: Int
) {
    fun getWaveGroup(needEnemy: Boolean): WaveGroup {
        val waveGroup = WaveGroup(id, waveGroupId)
        if (needEnemy) {
            val enemyList = mutableListOf<Enemy>()
            val rawEnemyList = DBHelper.get().getTowerEnemy(arrayListOf(enemyId1, enemyId2, enemyId3, enemyId4, enemyId5))
            if (rawEnemyList != null) {
                for (rawEnemy in rawEnemyList) {
                    enemyList.add(rawEnemy.enemy)
                }
                waveGroup.enemyList = enemyList
            }
        }
        return waveGroup
    }
}
