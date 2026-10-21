package com.github.malitsplus.shizurunotes.db

import com.github.malitsplus.shizurunotes.data.Skill

class SkillData(
    @Column("skill_id") val skillId: Int,
    val name: String = "",
    @Column("skill_type") val skillType: Int = 0,
    @Column("skill_area_width") val skillAreaWidth: Int = 0,
    @Column("skill_cast_time") val skillCastTime: Double = 0.0,
    @Column("boss_ub_cool_time") val bossUbCoolTime: Double = 0.0,
    @Column("action_1") val action1: Int = 0,
    @Column("action_2") val action2: Int = 0,
    @Column("action_3") val action3: Int = 0,
    @Column("action_4") val action4: Int = 0,
    @Column("action_5") val action5: Int = 0,
    @Column("action_6") val action6: Int = 0,
    @Column("action_7") val action7: Int = 0,
    @Column("depend_action_1") val dependAction1: Int = 0,
    @Column("depend_action_2") val dependAction2: Int = 0,
    @Column("depend_action_3") val dependAction3: Int = 0,
    @Column("depend_action_4") val dependAction4: Int = 0,
    @Column("depend_action_5") val dependAction5: Int = 0,
    @Column("depend_action_6") val dependAction6: Int = 0,
    @Column("depend_action_7") val dependAction7: Int = 0,
    val description: String = "",
    @Column("icon_type") val iconType: Int = 0
) {
    fun setSkillData(skill: Skill) {
        skill.setSkillData(
            name,
            skillType,
            skillAreaWidth,
            skillCastTime,
            bossUbCoolTime,
            description,
            iconType
        )
        val actions = listOf(action1, action2, action3, action4, action5, action6, action7)
        val depends = listOf(dependAction1, dependAction2, dependAction3, dependAction4, dependAction5, dependAction6, dependAction7)
        for (i in actions.indices) {
            if (actions[i] != 0) {
                skill.actions.add(skill.Action(actions[i], depends[i]))
            }
        }
    }
}
