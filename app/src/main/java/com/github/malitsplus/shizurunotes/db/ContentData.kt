package com.github.malitsplus.shizurunotes.db

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.common.Statics
import com.github.malitsplus.shizurunotes.data.RewardData
import com.github.malitsplus.shizurunotes.data.WaveGroup

/***
 * Shared tables of the new content. Only table names registered here are put into SQL
 */
object ContentTables {
    /** wave_group_data table prefix to enemy table */
    val enemyTables = mapOf(
        "abyss" to "abyss_enemy_parameter",
        "mirage" to "mirage_enemy_parameter",
        "talent_quest" to "talent_quest_enemy_parameter",
        "tdf" to "enemy_parameter", // there is no tdf_enemy_parameter
        "dome" to "enemy_parameter",
        "hatsune" to "enemy_parameter",
        "tower" to "tower_enemy_parameter",
        "shiori" to "shiori_enemy_parameter",
        "seven" to "seven_enemy_parameter",
        "sre" to "sre_enemy_parameter",
        "labyrinth" to "labyrinth_enemy_parameter"
    )

    /** Reward table to the column to look up */
    val rewardKeys = mapOf(
        "abyss_clear_reward" to "clear_reward_group_id",
        "abyss_score_reward" to "id",
        "mirage_clear_reward" to "clear_reward_group_id",
        "talent_quest_clear_reward_01" to "reward_group_id",
        "talent_quest_clear_reward_02" to "reward_group_id",
        "talent_quest_clear_reward_03" to "reward_group_id",
        "talent_quest_clear_reward_04" to "reward_group_id",
        "talent_quest_clear_reward_05" to "reward_group_id",
        "dome_quest_reward" to "quest_id",
        "trial_battle_reward_data" to "reward_group_id",
        "quest_reward_data" to "reward_group_id"
    )

    /** Battle effect table to WHERE condition (%d = quest_id) */
    val battleEffectConditions = mapOf(
        "abyss_battle_effect" to "quest_id = %d",
        "mirage_battle_effect" to "quest_id = %d",
        "talent_quest_battle_effect" to "quest_id = %d",
        "tdf_battle_effect" to "quest_id = %d",
        "labyrinth_difficulty_effect" to "difficulty = %d",
        // The dome effect table has no quest_id, dome_quest_data refers to it
        "dome_battle_effect" to """
            EXISTS (
            SELECT 1 FROM dome_quest_data q
            WHERE q.quest_id = %d
            AND battle_effect_id IN (q.battle_effect_id_1, q.battle_effect_id_2, q.battle_effect_id_3, q.battle_effect_id_4, q.battle_effect_id_5))
        """
    )
}

class RewardGroup(
    val rewards: List<RewardData> = emptyList()
) {
    fun getReward(position: Int): RewardData? = rewards.getOrNull(position)
}

class BattleEffect(
    @Column("effect_name") val name: String = "",
    @Column("description") private val rawDescription: String = "",
    @Column("icon_name") val iconName: String = ""
) {
    /** Can have colored values, see [MasterBattleEffect] */
    var description: CharSequence = rawDescription.replace("\\n", "\n")
}

/***
 * A unit of a preset team, with data from the enhance_data tables
 * @param level 0 = the table has no level (colosseum)
 * @param uniqueEquipmentLevel1 -1 = not equipped
 */
class PresetUnit(
    val unitId: Int,
    val rarity: Int,
    val level: Int,
    val rank: Int,
    val uniqueEquipmentLevel1: Int,
    val uniqueEquipmentLevel2: Int
) {
    val iconUrl: String
        get() = Statics.ICON_URL.format(
            unitId + when (rarity) {
                in 1..2 -> 10
                6 -> 60
                else -> 30
            }
        )

    val summary: String
        get() = listOfNotNull(
            "★$rarity",
            if (level > 0) I18N.getString(R.string.text_level) + level else null,
            I18N.getString(R.string.rank_d, rank),
            uniqueEquipmentLevel1.takeIf { it >= 0 }?.let { I18N.getString(R.string.unique_equipment_level_d, it) },
            uniqueEquipmentLevel2.takeIf { it >= 0 }?.let { I18N.getString(R.string.unique_equipment_level_d, it) }
        ).joinToString("\n")
}

class PresetTeam(
    val units: List<PresetUnit>
) {
    fun getUnit(position: Int): PresetUnit? = units.getOrNull(position)
}

/***
 * Bosses with several modes (miroku_special_battle, seven_special_battle_detail, hatsune_special_battle)
 */
class SpecialBattleMode(
    val mode: Int,
    @Column("trigger_hp") val triggerHp: Int = 0,
    @Column("wave_group_id") val waveGroupId: Int = 0
) {
    var waveGroup: WaveGroup? = null

    fun getEnemyIconUrl(position: Int): String = waveGroup?.getEnemyIconUrl(position) ?: ""
}
