package com.github.malitsplus.shizurunotes.data.action

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Property
import kotlin.math.abs

class MoveAction : ActionParameter() {

    enum class MoveType(val value: Int) {
        Unknown(0),
        TargetReturn(1),
        SelfReturn(2),
        Target(3),
        Direction(4),
        TargetSpeed(5),
        DirectionSpeed(6),
        Direction2(7);

        companion object {
            @JvmStatic
            fun parse(value: Int): MoveType {
                return entries.find { it.value == value } ?: Unknown
            }
        }
    }

    private var moveType: MoveType = MoveType.Unknown

    override fun childInit() {
        moveType = MoveType.parse(actionDetail1)
        actionValues.add(ActionValue(actionValue1, actionValue2, null))
    }

    override fun localizedDetail(level: Int, property: Property?): String {
        val targetClause = targetParameter.buildTargetClause()
        val distance = abs(actionValue1.value.toInt())
        val speed = actionValue2.value.toInt()
        val isForward = actionValue1.value >= 0

        return when (moveType) {
            MoveType.TargetReturn -> if (isForward) {
                I18N.getString(R.string.Change_self_position_s_forward_then_return, distance)
            } else {
                I18N.getString(R.string.Change_self_position_s_backward_then_return, distance)
            }
            MoveType.SelfReturn -> if (isForward) {
                I18N.getString(R.string.Change_self_position_s_forward_then_return, distance)
            } else {
                I18N.getString(R.string.Change_self_position_s_backward_then_return, distance)
            }
            MoveType.Target -> I18N.getString(R.string.Change_self_position_to_s, targetClause)
            MoveType.Direction, MoveType.Direction2 -> if (isForward) {
                I18N.getString(R.string.Change_self_position_s_forward, distance)
            } else {
                I18N.getString(R.string.Change_self_position_s_backward, distance)
            }
            MoveType.TargetSpeed -> I18N.getString(R.string.Move_to_s1_in_front_of_s2_with_velocity_s3_sec, distance, targetClause, speed)
            MoveType.DirectionSpeed -> if (isForward) {
                I18N.getString(R.string.Move_to_s1_in_front_of_s2_with_velocity_s3_sec, distance, targetClause, speed)
            } else {
                I18N.getString(R.string.Move_to_s1_behind_of_s2_with_velocity_s3_sec, distance, targetClause, speed)
            }
            else -> super.localizedDetail(level, property)
        }
    }
}
