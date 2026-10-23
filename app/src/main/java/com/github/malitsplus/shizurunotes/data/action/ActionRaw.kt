package com.github.malitsplus.shizurunotes.data.action

class ActionRaw(@JvmField var actionId: Int, @JvmField var dependAction: Int) {

    @JvmField var classId: Int = 0
    @JvmField var actionType: Int = 0
    @JvmField var actionDetail1: Int = 0
    @JvmField var actionDetail2: Int = 0
    @JvmField var actionDetail3: Int = 0

    @JvmField var actionValue1: Double = 0.0
    @JvmField var actionValue2: Double = 0.0
    @JvmField var actionValue3: Double = 0.0
    @JvmField var actionValue4: Double = 0.0
    @JvmField var actionValue5: Double = 0.0
    @JvmField var actionValue6: Double = 0.0
    @JvmField var actionValue7: Double = 0.0

    @JvmField var targetAssignment: Int = 0
    @JvmField var targetArea: Int = 0
    @JvmField var targetRange: Int = 0
    @JvmField var targetType: Int = 0
    @JvmField var targetNumber: Int = 0
    @JvmField var targetCount: Int = 0

    fun setActionData(
        classId: Int,
        actionType: Int,
        actionDetail1: Int,
        actionDetail2: Int,
        actionDetail3: Int,
        actionValue1: Double,
        actionValue2: Double,
        actionValue3: Double,
        actionValue4: Double,
        actionValue5: Double,
        actionValue6: Double,
        actionValue7: Double,
        targetAssignment: Int,
        targetArea: Int,
        targetRange: Int,
        targetType: Int,
        targetNumber: Int,
        targetCount: Int
    ) {
        this.classId = classId
        this.actionType = actionType
        this.actionDetail1 = actionDetail1
        this.actionDetail2 = actionDetail2
        this.actionDetail3 = actionDetail3
        this.actionValue1 = actionValue1
        this.actionValue2 = actionValue2
        this.actionValue3 = actionValue3
        this.actionValue4 = actionValue4
        this.actionValue5 = actionValue5
        this.actionValue6 = actionValue6
        this.actionValue7 = actionValue7
        this.targetAssignment = targetAssignment
        this.targetArea = targetArea
        this.targetRange = targetRange
        this.targetType = targetType
        this.targetNumber = targetNumber
        this.targetCount = targetCount
    }
}
