package com.github.malitsplus.shizurunotes.db

import com.github.malitsplus.shizurunotes.data.Chara
import com.github.malitsplus.shizurunotes.data.Skill

class UnitSkillData(
    @Column("unit_id") val unitId: Int,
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
    @Column("main_skill_evolution_1_pro") val mainSkillEvolution1Pro: Int = 0,
    @Column("main_skill_evolution_2") val mainSkillEvolution2: Int = 0,
    @Column("sp_skill_evolution_1") val spSkillEvolution1: Int = 0,
    @Column("sp_skill_evolution_1_pro") val spSkillEvolution1Pro: Int = 0,
    @Column("sp_skill_evolution_2") val spSkillEvolution2: Int = 0
) {
    /** Skill ids in the order of [SkillPrefabData.skillLists] */
    val prefabLists
        get() = listOf(
            listOf(unionBurst),
            listOf(mainSkill1, mainSkill2, mainSkill3, mainSkill4, mainSkill5, mainSkill6, mainSkill7, mainSkill8, mainSkill9, mainSkill10),
            listOf(spSkill1, spSkill2, spSkill3, spSkill4, spSkill5),
            listOf(spSkillEvolution1, spSkillEvolution2),
            listOf(unionBurstEvolution),
            listOf(mainSkillEvolution1, mainSkillEvolution2),
            listOf(spUnionBurst)
        )

    fun getSkills(chara: Chara): List<Pair<Int, Skill.SkillClass>> = buildList {
        if (unionBurst != 0)
            add(unionBurst to Skill.SkillClass.UB)
        if (unionBurstEvolution != 0)
            add(unionBurstEvolution to Skill.SkillClass.UB_EVO)
        if (mainSkill1 != 0)
            add(mainSkill1 to Skill.SkillClass.MAIN1)
        if (mainSkillEvolution1 != 0 && chara.uniqueEquipment != null)
            add(mainSkillEvolution1 to Skill.SkillClass.MAIN1_EVO)
        if (mainSkillEvolution1Pro != 0 && chara.uniqueEquipment != null)
            add(mainSkillEvolution1Pro to Skill.SkillClass.MAIN1_EVO_PRO)
        if (mainSkill2 != 0)
            add(mainSkill2 to Skill.SkillClass.MAIN2)
        if (mainSkillEvolution2 != 0)
            add(mainSkillEvolution2 to Skill.SkillClass.MAIN2_EVO)
        if (mainSkill3 != 0)
            add(mainSkill3 to Skill.SkillClass.MAIN3)
        if (mainSkill4 != 0)
            add(mainSkill4 to Skill.SkillClass.MAIN4)
        if (mainSkill5 != 0)
            add(mainSkill5 to Skill.SkillClass.MAIN5)
        if (mainSkill6 != 0)
            add(mainSkill6 to Skill.SkillClass.MAIN6)
        if (mainSkill7 != 0)
            add(mainSkill7 to Skill.SkillClass.MAIN7)
        if (mainSkill8 != 0)
            add(mainSkill8 to Skill.SkillClass.MAIN8)
        if (mainSkill9 != 0)
            add(mainSkill9 to Skill.SkillClass.MAIN9)
        if (mainSkill10 != 0)
            add(mainSkill10 to Skill.SkillClass.MAIN10)
        if (spUnionBurst != 0)
            add(spUnionBurst to Skill.SkillClass.SPUB)
        if (spSkill1 != 0)
            add(spSkill1 to Skill.SkillClass.SP1)
        if (spSkillEvolution1 != 0)
            add(spSkillEvolution1 to Skill.SkillClass.SP1_EVO)
        if (spSkillEvolution1Pro != 0)
            add(spSkillEvolution1Pro to Skill.SkillClass.SP1_EVO_PRO)
        if (spSkill2 != 0)
            add(spSkill2 to Skill.SkillClass.SP2)
        if (spSkillEvolution2 != 0)
            add(spSkillEvolution2 to Skill.SkillClass.SP2_EVO)
        if (spSkill3 != 0)
            add(spSkill3 to Skill.SkillClass.SP3)
        if (spSkill4 != 0)
            add(spSkill4 to Skill.SkillClass.SP4)
        if (spSkill5 != 0)
            add(spSkill5 to Skill.SkillClass.SP5)
        if (exSkill1 != 0)
            add(exSkill1 to Skill.SkillClass.EX1)
        if (exSkillEvolution1 != 0)
            add(exSkillEvolution1 to Skill.SkillClass.EX1_EVO)
        if (exSkill2 != 0)
            add(exSkill2 to Skill.SkillClass.EX2)
        if (exSkillEvolution2 != 0)
            add(exSkillEvolution2 to Skill.SkillClass.EX2_EVO)
        if (exSkill3 != 0)
            add(exSkill3 to Skill.SkillClass.EX3)
        if (exSkillEvolution3 != 0)
            add(exSkillEvolution3 to Skill.SkillClass.EX3_EVO)
        if (exSkill4 != 0)
            add(exSkill4 to Skill.SkillClass.EX4)
        if (exSkillEvolution4 != 0)
            add(exSkillEvolution4 to Skill.SkillClass.EX4_EVO)
        if (exSkill5 != 0)
            add(exSkill5 to Skill.SkillClass.EX5)
        if (exSkillEvolution5 != 0)
            add(exSkillEvolution5 to Skill.SkillClass.EX5_EVO)
    }
}
