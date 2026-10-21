package com.github.malitsplus.shizurunotes.db

import com.github.malitsplus.shizurunotes.data.Skill

class SkillAction(
    @Column("action_id") val actionId: Int,
    @Column("class_id") val classId: Int = 0,
    @Column("action_type") val actionType: Int = 0,
    @Column("action_detail_1") val actionDetail1: Int = 0,
    @Column("action_detail_2") val actionDetail2: Int = 0,
    @Column("action_detail_3") val actionDetail3: Int = 0,
    @Column("action_value_1") val actionValue1: Double = 0.0,
    @Column("action_value_2") val actionValue2: Double = 0.0,
    @Column("action_value_3") val actionValue3: Double = 0.0,
    @Column("action_value_4") val actionValue4: Double = 0.0,
    @Column("action_value_5") val actionValue5: Double = 0.0,
    @Column("action_value_6") val actionValue6: Double = 0.0,
    @Column("action_value_7") val actionValue7: Double = 0.0,
    @Column("target_assignment") val targetAssignment: Int = 0,
    @Column("target_area") val targetArea: Int = 0,
    @Column("target_range") val targetRange: Int = 0,
    @Column("target_type") val targetType: Int = 0,
    @Column("target_number") val targetNumber: Int = 0,
    @Column("target_count") val targetCount: Int = 0
) {
    fun setActionData(action: Skill.Action) {
        action.setActionData(
            classId,
            actionType,
            actionDetail1,
            actionDetail2,
            actionDetail3,
            actionValue1,
            actionValue2,
            actionValue3,
            actionValue4,
            actionValue5,
            actionValue6,
            actionValue7,
            targetAssignment,
            targetArea,
            targetRange,
            targetType,
            targetNumber,
            targetCount
        )
    }
}
