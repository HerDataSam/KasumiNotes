package com.github.malitsplus.shizurunotes.db

import com.github.malitsplus.shizurunotes.data.Enemy
import com.github.malitsplus.shizurunotes.data.Property
import com.github.malitsplus.shizurunotes.data.Skill

class EnemyData(
    @Column("enemy_id") val enemyId: Int,
    @Column("unit_id") val unitId: Int = 0,
    val name: String = "",
    val level: Int = 0,
    @Column("resist_status_id") val resistStatusId: Int = 0,
    @Column("prefab_id") val prefabId: Int = 0,
    @Column("atk_type") val atkType: Int = 0,
    @Column("search_area_width") val searchAreaWidth: Int = 0,
    @Column("normal_atk_cast_time") val normalAtkCastTime: Double = 0.0,
    val comment: String? = "",
    @Column("unit_name") val unitName: String = "",
    val hp: String = "0",
    val atk: Int = 0,
    @Column("magic_str") val magicStr: Int = 0,
    val def: Int = 0,
    @Column("magic_def") val magicDef: Int = 0,
    @Column("physical_critical") val physicalCritical: Int = 0,
    @Column("magic_critical") val magicCritical: Int = 0,
    @Column("wave_hp_recovery") val waveHpRecovery: Int = 0,
    @Column("wave_energy_Recovery") val waveEnergyRecovery: Int = 0,
    val dodge: Int = 0,
    @Column("physical_penetrate") val physicalPenetrate: Int = 0,
    @Column("magic_penetrate") val magicPenetrate: Int = 0,
    @Column("life_steal") val lifeSteal: Int = 0,
    @Column("hp_recovery_rate") val hpRecoveryRate: Int = 0,
    @Column("energy_recovery_rate") val energyRecoveryRate: Int = 0,
    @Column("energy_reduce_rate") val energyReduceRate: Int = 0,
    val accuracy: Int = 0,
    @Column("union_burst_level") val unionBurstLevel: Int = 0,
    @Column("main_skill_lv_1") val mainSkillLv1: Int = 0,
    @Column("main_skill_lv_2") val mainSkillLv2: Int = 0,
    @Column("main_skill_lv_3") val mainSkillLv3: Int = 0,
    @Column("main_skill_lv_4") val mainSkillLv4: Int = 0,
    @Column("main_skill_lv_5") val mainSkillLv5: Int = 0,
    @Column("main_skill_lv_6") val mainSkillLv6: Int = 0,
    @Column("main_skill_lv_7") val mainSkillLv7: Int = 0,
    @Column("main_skill_lv_8") val mainSkillLv8: Int = 0,
    @Column("main_skill_lv_9") val mainSkillLv9: Int = 0,
    @Column("main_skill_lv_10") val mainSkillLv10: Int = 0,
    @Column("ex_skill_lv_1") val exSkillLv1: Int = 0,
    @Column("ex_skill_lv_2") val exSkillLv2: Int = 0,
    @Column("ex_skill_lv_3") val exSkillLv3: Int = 0,
    @Column("ex_skill_lv_4") val exSkillLv4: Int = 0,
    @Column("ex_skill_lv_5") val exSkillLv5: Int = 0,
    @Column("child_enemy_parameter_1") val childEnemyParameter1: Int = 0,
    @Column("child_enemy_parameter_2") val childEnemyParameter2: Int = 0,
    @Column("child_enemy_parameter_3") val childEnemyParameter3: Int = 0,
    @Column("child_enemy_parameter_4") val childEnemyParameter4: Int = 0,
    @Column("child_enemy_parameter_5") val childEnemyParameter5: Int = 0,
    @Column("union_burst") val unionBurst: Int = 0,
    @Column("main_skill_1") val mainSkill1: Int = 0,
    @Column("main_skill_2") val mainSkill2: Int = 0,
    @Column("main_skill_3") val mainSkill3: Int = 0,
    @Column("main_skill_4") val mainSkill4: Int = 0,
    @Column("main_skill_5") val mainSkill5: Int = 0,
    @Column("main_skill_6") val mainSkill6: Int = 0,
    @Column("main_skill_7") val mainSkill7: Int = 0,
    @Column("main_skill_8") val mainSkill8: Int = 0,
    @Column("main_skill_9") val mainSkill9: Int = 0,
    @Column("main_skill_10") val mainSkill10: Int = 0,
    @Column("ex_skill_1") val exSkill1: Int = 0,
    @Column("ex_skill_evolution_1") val exSkillEvolution1: Int = 0,
    @Column("ex_skill_2") val exSkill2: Int = 0,
    @Column("ex_skill_evolution_2") val exSkillEvolution2: Int = 0,
    @Column("ex_skill_3") val exSkill3: Int = 0,
    @Column("ex_skill_evolution_3") val exSkillEvolution3: Int = 0,
    @Column("ex_skill_4") val exSkill4: Int = 0,
    @Column("ex_skill_evolution_4") val exSkillEvolution4: Int = 0,
    @Column("ex_skill_5") val exSkill5: Int = 0,
    @Column("ex_skill_evolution_5") val exSkillEvolution5: Int = 0,
    @Column("sp_union_burst") val spUnionBurst: Int = 0,
    @Column("sp_skill_1") val spSkill1: Int = 0,
    @Column("sp_skill_2") val spSkill2: Int = 0,
    @Column("sp_skill_3") val spSkill3: Int = 0,
    @Column("sp_skill_4") val spSkill4: Int = 0,
    @Column("sp_skill_5") val spSkill5: Int = 0,
    @Column("union_burst_evolution") val unionBurstEvolution: Int = 0,
    @Column("main_skill_evolution_1") val mainSkillEvolution1: Int = 0,
    @Column("main_skill_evolution_2") val mainSkillEvolution2: Int = 0,
    @Column("break_durability") val breakDurability: Int = 0,
    @Column("virtual_hp") val virtualHp: Int = 0
) {
    val enemy: Enemy
        get() {
            val boss = Enemy(enemyId)
            val hpVal = hp.toDoubleOrNull() ?: 0.0
            val property = Property(
                hpVal, atk.toDouble(), magicStr.toDouble(), def.toDouble(),
                magicDef.toDouble(), physicalCritical.toDouble(), magicCritical.toDouble(),
                waveHpRecovery.toDouble(), waveEnergyRecovery.toDouble(), dodge.toDouble(),
                physicalPenetrate.toDouble(), magicPenetrate.toDouble(), lifeSteal.toDouble(),
                hpRecoveryRate.toDouble(), energyRecoveryRate.toDouble(), energyReduceRate.toDouble(),
                accuracy.toDouble()
            )
            val formattedComment = comment?.replace("\\n　", " ")?.replace("\\n", " ")?.replace("・", "\n・") ?: ""
            val enemyName = if (unitName.isEmpty()) name else unitName
            boss.setBasic(unitId, enemyName, formattedComment, level, prefabId, atkType, searchAreaWidth, normalAtkCastTime, resistStatusId, property, breakDurability == 1, virtualHp)

            val childIds = listOf(childEnemyParameter1, childEnemyParameter2, childEnemyParameter3, childEnemyParameter4, childEnemyParameter5)
            for (childId in childIds) {
                if (childId != 0) {
                    val rawChild = DBHelper.get().getEnemy(childId)
                    if (rawChild != null) {
                        boss.children.add(rawChild.enemy)
                        boss.isMultiTarget = true
                    }
                }
            }

            if (unionBurst != 0)
                boss.skills.add(Skill(unionBurst, Skill.SkillClass.UB, unionBurstLevel))
            if (unionBurstEvolution != 0)
                boss.skills.add(Skill(unionBurstEvolution, Skill.SkillClass.UB_EVO))
            if (mainSkill1 != 0)
                boss.skills.add(Skill(mainSkill1, Skill.SkillClass.MAIN1, mainSkillLv1))
            if (mainSkillEvolution1 != 0)
                boss.skills.add(Skill(mainSkillEvolution1, Skill.SkillClass.MAIN1_EVO))
            if (mainSkill2 != 0)
                boss.skills.add(Skill(mainSkill2, Skill.SkillClass.MAIN2, mainSkillLv2))
            if (mainSkillEvolution2 != 0)
                boss.skills.add(Skill(mainSkillEvolution2, Skill.SkillClass.MAIN2_EVO))
            if (mainSkill3 != 0)
                boss.skills.add(Skill(mainSkill3, Skill.SkillClass.MAIN3, mainSkillLv3))
            if (mainSkill4 != 0)
                boss.skills.add(Skill(mainSkill4, Skill.SkillClass.MAIN4, mainSkillLv4))
            if (mainSkill5 != 0)
                boss.skills.add(Skill(mainSkill5, Skill.SkillClass.MAIN5, mainSkillLv5))
            if (mainSkill6 != 0)
                boss.skills.add(Skill(mainSkill6, Skill.SkillClass.MAIN6, mainSkillLv6))
            if (mainSkill7 != 0)
                boss.skills.add(Skill(mainSkill7, Skill.SkillClass.MAIN7, mainSkillLv7))
            if (mainSkill8 != 0)
                boss.skills.add(Skill(mainSkill8, Skill.SkillClass.MAIN8, mainSkillLv8))
            if (mainSkill9 != 0)
                boss.skills.add(Skill(mainSkill9, Skill.SkillClass.MAIN9, mainSkillLv9))
            if (mainSkill10 != 0)
                boss.skills.add(Skill(mainSkill10, Skill.SkillClass.MAIN10, mainSkillLv10))
            if (spUnionBurst != 0)
                boss.skills.add(Skill(spUnionBurst, Skill.SkillClass.SPUB))
            if (spSkill1 != 0)
                boss.skills.add(Skill(spSkill1, Skill.SkillClass.SP1))
            if (spSkill2 != 0)
                boss.skills.add(Skill(spSkill2, Skill.SkillClass.SP2))
            if (spSkill3 != 0)
                boss.skills.add(Skill(spSkill3, Skill.SkillClass.SP3))
            if (spSkill4 != 0)
                boss.skills.add(Skill(spSkill4, Skill.SkillClass.SP4))
            if (spSkill5 != 0)
                boss.skills.add(Skill(spSkill5, Skill.SkillClass.SP5))
            if (exSkill1 != 0)
                boss.skills.add(Skill(exSkill1, Skill.SkillClass.EX1, exSkillLv1))
            if (exSkillEvolution1 != 0)
                boss.skills.add(Skill(exSkillEvolution1, Skill.SkillClass.EX1_EVO))
            if (exSkill2 != 0)
                boss.skills.add(Skill(exSkill2, Skill.SkillClass.EX2, exSkillLv2))
            if (exSkillEvolution2 != 0)
                boss.skills.add(Skill(exSkillEvolution2, Skill.SkillClass.EX2_EVO))
            if (exSkill3 != 0)
                boss.skills.add(Skill(exSkill3, Skill.SkillClass.EX3, exSkillLv3))
            if (exSkillEvolution3 != 0)
                boss.skills.add(Skill(exSkillEvolution3, Skill.SkillClass.EX3_EVO))
            if (exSkill4 != 0)
                boss.skills.add(Skill(exSkill4, Skill.SkillClass.EX4, exSkillLv4))
            if (exSkillEvolution4 != 0)
                boss.skills.add(Skill(exSkillEvolution4, Skill.SkillClass.EX4_EVO))
            if (exSkill5 != 0)
                boss.skills.add(Skill(exSkill5, Skill.SkillClass.EX5, exSkillLv5))
            if (exSkillEvolution5 != 0)
                boss.skills.add(Skill(exSkillEvolution5, Skill.SkillClass.EX5_EVO))

            // The icons are the ones of the skills
            boss.attackPatternList.forEach { it.setItems(boss.skills, boss.atkType) }
            return boss
        }
}
