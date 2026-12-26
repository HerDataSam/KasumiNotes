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
    /** Same order as [UnitSkillData.prefabLists] */
    val skillLists
        get() = listOf(
            UnionBurstList, MainSkillList, SpecialSkillList, SpecialSkillEvolutionList,
            UnionBurstEvolutionList, MainSkillEvolutionList, SubUnionBurstList
        )

    /** The place of an action: its skill is number [skill] of the list number [list] */
    class ActionPlace(val list: Int, val skill: Int, val actionType: Int, val actionId: Int)

    // The attack isn't read
    val timedActions: List<Pair<ActionPlace, List<SkillExecTime>>> by lazy {
        skillLists.flatMapIndexed { list, skills ->
            skills.flatMapIndexed { skill, info ->
                info.data.ActionParametersOnPrefab.filter { it.data.Visible == 1 }.flatMap { parameters ->
                    parameters.data.Details.filter { it.data.Visible == 1 && it.data.ExecTimeForPrefab.isNotEmpty() }.map { details ->
                        ActionPlace(list, skill, parameters.data.ActionType, details.data.ActionId) to details.data.ExecTimeForPrefab.map { it.data }
                    }
                }
            }
        }
    }

    /**
     * The game copies the file of a unit for another one and may leave the old action ids inside.
     * Then the actions of the unit are found by skill, type and the last three digits. Different times for one action = unknown.
     * Only for files without any id of the unit: beside own ids, foreign ones are remains with other times
     */
    fun timesOfCopiedUnit(unitActions: List<ActionPlace>): Map<Int, List<SkillExecTime>> {
        val ids = timedActions.map { it.first.actionId }.toSet()
        if (unitActions.any { it.actionId in ids }) return emptyMap()
        return unitActions.associate { action ->
            action.actionId to timedActions.filter { (place, _) ->
                place.list == action.list && place.skill == action.skill &&
                    place.actionType == action.actionType && place.actionId % 1000 == action.actionId % 1000
            }.map { it.second }.distinct().singleOrNull().orEmpty()
        }.filterValues { it.isNotEmpty() }
    }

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

    data class SkillExecTime(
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
