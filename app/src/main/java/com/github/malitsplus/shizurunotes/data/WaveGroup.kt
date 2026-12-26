package com.github.malitsplus.shizurunotes.data

import com.github.malitsplus.shizurunotes.db.Column
import com.github.malitsplus.shizurunotes.db.DBHelper

class WaveGroup(
    val id: Int = 0, // mirage, tdf, shiori, seven and labyrinth don't have this column
    @Column("wave_group_id") val waveGroupId: Int,
    @Column("enemy_id_1") val enemyId1: Int = 0,
    @Column("drop_gold_1") val dropGold1: Int = 0,
    @Column("drop_reward_id_1") val dropRewardId1: Int = 0,
    @Column("enemy_id_2") val enemyId2: Int = 0,
    @Column("drop_gold_2") val dropGold2: Int = 0,
    @Column("drop_reward_id_2") val dropRewardId2: Int = 0,
    @Column("enemy_id_3") val enemyId3: Int = 0,
    @Column("drop_gold_3") val dropGold3: Int = 0,
    @Column("drop_reward_id_3") val dropRewardId3: Int = 0,
    @Column("enemy_id_4") val enemyId4: Int = 0,
    @Column("drop_gold_4") val dropGold4: Int = 0,
    @Column("drop_reward_id_4") val dropRewardId4: Int = 0,
    @Column("enemy_id_5") val enemyId5: Int = 0,
    @Column("drop_gold_5") val dropGold5: Int = 0,
    @Column("drop_reward_id_5") val dropRewardId5: Int = 0
) {
    var enemyList = listOf<Enemy>()
    var dropGoldList: List<Int>? = null
    var dropRewardList: List<EnemyRewardData>? = null

    fun getWaveGroup(needEnemy: Boolean): WaveGroup {
        if (needEnemy) {
            val enemyIds = listOf(enemyId1, enemyId2, enemyId3, enemyId4, enemyId5).filter { it != 0 }
            val eList = mutableListOf<Enemy>()
            DBHelper.get().getEnemy(enemyIds)?.forEach {
                eList.add(it.enemy)
            }
            this.enemyList = eList
        }

        val rewardIds = listOf(dropRewardId1, dropRewardId2, dropRewardId3, dropRewardId4, dropRewardId5).filter { it != 0 }
        val rList = mutableListOf<EnemyRewardData>()
        DBHelper.get().getEnemyRewardData(rewardIds)?.forEach {
            rList.add(it.enemyRewardData)
        }

        this.dropGoldList = listOf(dropGold1, dropGold2, dropGold3, dropGold4, dropGold5)
        this.dropRewardList = rList

        return this
    }

    fun getEnemyIconUrl(position: Int): String {
        return if (position in enemyList.indices) {
            enemyList[position].iconUrl
        } else ""
    }
}
