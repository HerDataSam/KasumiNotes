package com.github.malitsplus.shizurunotes.data

import com.github.malitsplus.shizurunotes.common.Statics

/***
 * EX equipment
 * @param talentId 0 = no talent restriction
 * @param defaultProperty in units of 0.01% (468 = 4.68%)
 * @param maxProperty in units of 0.01%
 */
class ExEquipment(
    val exEquipmentId: Int,
    val name: String,
    val description: String,
    val rarity: Int,
    val category: Int,
    val talentId: Int,
    val isClanBattle: Boolean,
    val defaultProperty: Property,
    val maxProperty: Property,
    private val passiveSkillIds: List<Int>
) {
    val iconUrl: String = Statics.EX_EQUIPMENT_ICON_URL.format(exEquipmentId)

    // Skill reads the database, so only access it when needed and from a coroutine
    val passiveSkills: List<Skill> by lazy {
        passiveSkillIds.map { Skill(it, Skill.SkillClass.UNKNOWN) }
    }
}
