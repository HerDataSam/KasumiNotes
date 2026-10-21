package com.github.malitsplus.shizurunotes.db

import com.github.malitsplus.shizurunotes.data.SpecialBattle

class SpecialEvent(
    @Column("boss_id") val bossId: Int,
    val name: String = "",
    @Column("max_raid_hp") val maxRaidHp: String = "0",
    @Column("restriction_group_id") val restrictionGroupId: Int = 0,
    @Column("wave_group_id") val waveGroupId: Int = 0,
    @Column("enemy_id_1") val enemyId1: Int = 0,
    @Column("enemy_id_2") val enemyId2: Int = 0,
    @Column("enemy_id_3") val enemyId3: Int = 0,
    @Column("enemy_id_4") val enemyId4: Int = 0,
    @Column("enemy_id_5") val enemyId5: Int = 0
) {
    fun getKaiserBattle(): SpecialBattle? {
        val rawRestriction = DBHelper.get().getKaiserRestriction(bossId)
        val charaList = rawRestriction?.map { it.unit_id } ?: emptyList()
        return commonPart(charaList)
    }

    fun getLegionBattle(): SpecialBattle? {
        val rawLegionEffectUnits = DBHelper.get().getLegionEffect(bossId)
        val charaList = rawLegionEffectUnits?.map { it.unit_id } ?: emptyList()
        return commonPart(charaList)
    }

    private fun commonPart(charaList: List<Int>): SpecialBattle? {
        val enemyIds = listOf(enemyId1, enemyId2, enemyId3, enemyId4, enemyId5).filter { it != 0 }
        val rawEnemyList = DBHelper.get().getEnemy(enemyIds) ?: emptyList()
        val enemyList = rawEnemyList.map { it.enemy }

        return if (enemyList.isNotEmpty()) {
            val hp = maxRaidHp.toLongOrNull() ?: 0L
            SpecialBattle(bossId, name, enemyList, hp, charaList)
        } else {
            null
        }
    }
}
