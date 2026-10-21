package com.github.malitsplus.shizurunotes.db

import com.github.malitsplus.shizurunotes.data.SkillPrefab

class SkillPrefabData(
    val Attack: SkillInfo? = null,
    val UnionBurstList: List<SkillInfoData> = emptyList(),
    val MainSkillList: List<SkillInfoData> = emptyList(),
    val SpecialSkillList: List<SkillInfoData> = emptyList(),
    val SpecialSkillEvolutionList: List<SkillInfoData> = emptyList(),
    val UnionBurstEvolutionList: List<SkillInfoData> = emptyList(),
    val MainSkillEvolutionList: List<SkillInfoData> = emptyList(),
    val SubUnionBurstList: List<SkillInfoData> = emptyList()
) {
    class SkillInfoData(
        val data: SkillInfo
    )

    class SkillInfo(
        val ActionParametersOnPrefab: List<SkillParametersData> = emptyList()
    )

    class SkillParametersData(
        val data: SkillParameters
    )

    class SkillParameters(
        val Visible: Int = 0,
        val ActionType: Int = 0,
        val Details: List<SkillDetailsData> = emptyList()
    )

    class SkillDetailsData(
        val data: SkillDetails
    )

    class SkillDetails(
        val Visible: Int = 0,
        val ExecTimeForPrefab: List<SkillExecTimeData> = emptyList(),
        val ActionId: Int = 0
    )

    class SkillExecTimeData(
        val data: SkillExecTime
    )

    class SkillExecTime(
        val Time: Double = 0.0,
        val DamageNumType: Int = 0,
        val Weight: Double = 0.0,
        val DamageNumScale: Double = 0.0
    ) {
        fun getSkillPrefab(): SkillPrefab {
            return SkillPrefab(Time, DamageNumType, Weight, DamageNumScale)
        }
    }
}
