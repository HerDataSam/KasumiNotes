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
    @Column("action_8") val action8: Int = 0,
    @Column("action_9") val action9: Int = 0,
    @Column("action_10") val action10: Int = 0,
    @Column("action_11") val action11: Int = 0,
    @Column("action_12") val action12: Int = 0,
    @Column("action_13") val action13: Int = 0,
    @Column("action_14") val action14: Int = 0,
    @Column("action_15") val action15: Int = 0,
    @Column("action_16") val action16: Int = 0,
    @Column("action_17") val action17: Int = 0,
    @Column("action_18") val action18: Int = 0,
    @Column("action_19") val action19: Int = 0,
    @Column("action_20") val action20: Int = 0,
    @Column("depend_action_1") val dependAction1: Int = 0,
    @Column("depend_action_2") val dependAction2: Int = 0,
    @Column("depend_action_3") val dependAction3: Int = 0,
    @Column("depend_action_4") val dependAction4: Int = 0,
    @Column("depend_action_5") val dependAction5: Int = 0,
    @Column("depend_action_6") val dependAction6: Int = 0,
    @Column("depend_action_7") val dependAction7: Int = 0,
    @Column("depend_action_8") val dependAction8: Int = 0,
    @Column("depend_action_9") val dependAction9: Int = 0,
    @Column("depend_action_10") val dependAction10: Int = 0,
    @Column("depend_action_11") val dependAction11: Int = 0,
    @Column("depend_action_12") val dependAction12: Int = 0,
    @Column("depend_action_13") val dependAction13: Int = 0,
    @Column("depend_action_14") val dependAction14: Int = 0,
    @Column("depend_action_15") val dependAction15: Int = 0,
    @Column("depend_action_16") val dependAction16: Int = 0,
    @Column("depend_action_17") val dependAction17: Int = 0,
    @Column("depend_action_18") val dependAction18: Int = 0,
    @Column("depend_action_19") val dependAction19: Int = 0,
    @Column("depend_action_20") val dependAction20: Int = 0,
    val description: String = "",
    @Column("icon_type") val iconType: Int = 0
) {
    val actions
        get() = listOf(
            action1, action2, action3, action4, action5, action6, action7, action8, action9, action10,
            action11, action12, action13, action14, action15, action16, action17, action18, action19, action20
        )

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
        val depends = listOf(
            dependAction1, dependAction2, dependAction3, dependAction4, dependAction5, dependAction6, dependAction7, dependAction8, dependAction9, dependAction10,
            dependAction11, dependAction12, dependAction13, dependAction14, dependAction15, dependAction16, dependAction17, dependAction18, dependAction19, dependAction20
        )
        for (i in actions.indices) {
            if (actions[i] != 0) {
                skill.actions.add(skill.Action(actions[i], depends[i]))
            }
        }
    }
}
