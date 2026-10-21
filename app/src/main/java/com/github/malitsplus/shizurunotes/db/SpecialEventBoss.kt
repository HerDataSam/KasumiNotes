package com.github.malitsplus.shizurunotes.db

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.SpecialBattle

class SpecialEventBoss(
    val mode: Int,
    @Column("purpose_count") val purposeCount: Int = 0,
    @Column("trigger_hp") val triggerHp: Int = 0,
    @Column("wave_group_id") val waveGroupId: Int = 0,
    @Column("enemy_id_1") val enemyId1: Int = 0,
    @Column("enemy_id_2") val enemyId2: Int = 0,
    @Column("enemy_id_3") val enemyId3: Int = 0,
    @Column("enemy_id_4") val enemyId4: Int = 0,
    @Column("enemy_id_5") val enemyId5: Int = 0
) {
    fun getKaiserBattle(): SpecialBattle? {
        val bossId = DBHelper.get().getKaiserSpecialBossGuess()
        val rawRestriction = DBHelper.get().getKaiserRestriction(bossId)
        val charaList = rawRestriction?.map { it.unit_id } ?: emptyList()
        val bossName = I18N.getString(R.string.text_kaiser_mode, mode)
        return commonPart(bossId, bossName, charaList)
    }

    fun getLegionBattle(): SpecialBattle? {
        val bossId = DBHelper.get().getKaiserSpecialBossGuess()
        val rawLegionEffectUnits = DBHelper.get().getLegionEffect(bossId)
        val charaList = rawLegionEffectUnits?.map { it.unit_id } ?: emptyList()
        val bossName = I18N.getString(R.string.text_boss_mode, mode)
        return commonPart(bossId, bossName, charaList)
    }

    private fun commonPart(bossId: Int, name: String, charaList: List<Int>): SpecialBattle? {
        val enemyIds = listOf(enemyId1, enemyId2, enemyId3, enemyId4, enemyId5).filter { it != 0 }
        val rawEnemyList = DBHelper.get().getEnemy(enemyIds) ?: emptyList()
        val enemyList = rawEnemyList.map { it.enemy }

        if (enemyList.isNotEmpty()) {
            var finalName = name
            if (purposeCount > 0) {
                finalName += " (count: $purposeCount)"
            } else if (triggerHp > 0) {
                finalName += " (HP: $triggerHp%)"
            }
            return SpecialBattle(bossId, finalName, enemyList, 0, charaList)
        }
        return null
    }
}
