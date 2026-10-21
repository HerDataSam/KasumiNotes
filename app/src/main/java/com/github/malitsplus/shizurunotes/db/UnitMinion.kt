package com.github.malitsplus.shizurunotes.db

import com.github.malitsplus.shizurunotes.data.Minion
import com.github.malitsplus.shizurunotes.data.Skill

class UnitMinion(
    @Column("unit_id") val unitId: Int,
    @Column("unit_name") val unitName: String = "",
    @Column("prefab_id") val prefabId: Int = 0,
    @Column("move_speed") val moveSpeed: Int = 0,
    @Column("search_area_width") val searchAreaWidth: Int = 0,
    @Column("atk_type") val atkType: Int = 0,
    @Column("normal_atk_cast_time") val normalAtkCastTime: Double = 0.0,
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
    @Column("main_skill_evolution_2") val mainSkillEvolution2: Int = 0
) {
    val unitMinion: Minion
        get() {
            val minion = Minion(
                unitId,
                unitName,
                prefabId,
                moveSpeed,
                searchAreaWidth,
                atkType,
                normalAtkCastTime
            )

            if (unionBurst != 0)
                minion.skills.add(Skill(unionBurst, Skill.SkillClass.UB))
            if (unionBurstEvolution != 0)
                minion.skills.add(Skill(unionBurstEvolution, Skill.SkillClass.UB_EVO))
            if (mainSkill1 != 0)
                minion.skills.add(Skill(mainSkill1, Skill.SkillClass.MAIN1))
            if (mainSkillEvolution1 != 0)
                minion.skills.add(Skill(mainSkillEvolution1, Skill.SkillClass.MAIN1_EVO))
            if (mainSkill2 != 0)
                minion.skills.add(Skill(mainSkill2, Skill.SkillClass.MAIN2))
            if (mainSkillEvolution2 != 0)
                minion.skills.add(Skill(mainSkillEvolution2, Skill.SkillClass.MAIN2_EVO))
            if (mainSkill3 != 0)
                minion.skills.add(Skill(mainSkill3, Skill.SkillClass.MAIN3))
            if (mainSkill4 != 0)
                minion.skills.add(Skill(mainSkill4, Skill.SkillClass.MAIN4))
            if (mainSkill5 != 0)
                minion.skills.add(Skill(mainSkill5, Skill.SkillClass.MAIN5))
            if (mainSkill6 != 0)
                minion.skills.add(Skill(mainSkill6, Skill.SkillClass.MAIN6))
            if (mainSkill7 != 0)
                minion.skills.add(Skill(mainSkill7, Skill.SkillClass.MAIN7))
            if (mainSkill8 != 0)
                minion.skills.add(Skill(mainSkill8, Skill.SkillClass.MAIN8))
            if (mainSkill9 != 0)
                minion.skills.add(Skill(mainSkill9, Skill.SkillClass.MAIN9))
            if (mainSkill10 != 0)
                minion.skills.add(Skill(mainSkill10, Skill.SkillClass.MAIN10))
            if (spUnionBurst != 0)
                minion.skills.add(Skill(spUnionBurst, Skill.SkillClass.SPUB))
            if (spSkill1 != 0)
                minion.skills.add(Skill(spSkill1, Skill.SkillClass.SP1))
            if (spSkill2 != 0)
                minion.skills.add(Skill(spSkill2, Skill.SkillClass.SP2))
            if (spSkill3 != 0)
                minion.skills.add(Skill(spSkill3, Skill.SkillClass.SP3))
            if (spSkill4 != 0)
                minion.skills.add(Skill(spSkill4, Skill.SkillClass.SP4))
            if (spSkill5 != 0)
                minion.skills.add(Skill(spSkill5, Skill.SkillClass.SP5))
            if (exSkill1 != 0)
                minion.skills.add(Skill(exSkill1, Skill.SkillClass.EX1))
            if (exSkillEvolution1 != 0)
                minion.skills.add(Skill(exSkillEvolution1, Skill.SkillClass.EX1_EVO))
            if (exSkill2 != 0)
                minion.skills.add(Skill(exSkill2, Skill.SkillClass.EX2))
            if (exSkillEvolution2 != 0)
                minion.skills.add(Skill(exSkillEvolution2, Skill.SkillClass.EX2_EVO))
            if (exSkill3 != 0)
                minion.skills.add(Skill(exSkill3, Skill.SkillClass.EX3))
            if (exSkillEvolution3 != 0)
                minion.skills.add(Skill(exSkillEvolution3, Skill.SkillClass.EX3_EVO))
            if (exSkill4 != 0)
                minion.skills.add(Skill(exSkill4, Skill.SkillClass.EX4))
            if (exSkillEvolution4 != 0)
                minion.skills.add(Skill(exSkillEvolution4, Skill.SkillClass.EX4_EVO))
            if (exSkill5 != 0)
                minion.skills.add(Skill(exSkill5, Skill.SkillClass.EX5))
            if (exSkillEvolution5 != 0)
                minion.skills.add(Skill(exSkillEvolution5, Skill.SkillClass.EX5_EVO))

            return minion
        }
}
