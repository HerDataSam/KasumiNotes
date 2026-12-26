package com.github.malitsplus.shizurunotes.ui.shared

import android.os.Bundle
import androidx.core.os.bundleOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.github.malitsplus.shizurunotes.data.Enemy
import com.github.malitsplus.shizurunotes.data.Item
import com.github.malitsplus.shizurunotes.data.ItemType
import com.github.malitsplus.shizurunotes.data.GeneralItem
import com.github.malitsplus.shizurunotes.db.DBHelper
import com.github.malitsplus.shizurunotes.db.MasterHatsune
import com.github.malitsplus.shizurunotes.db.MasterQuest
import com.github.malitsplus.shizurunotes.db.MasterSrt
import com.github.malitsplus.shizurunotes.db.MasterTower
import com.github.malitsplus.shizurunotes.user.UserSettings

/***
 * Saves and restores the current selections of the shared ViewModels, so that the previous screen can be shown again after the system killed the process.
 * Only ids are saved, and the data is read from the database again. For a new selectedXxx, add one entry each to [save] and [restore].
 */
class SelectionState : ViewModel() {

    /*** false = the ViewModel is new and has no selection */
    var ready = false

    private class Models(provider: ViewModelProvider) {
        val chara = provider[SharedViewModelChara::class.java]
        val equipment = provider[SharedViewModelEquipment::class.java]
        val clanBattle = provider[SharedViewModelClanBattle::class.java]
        val quest = provider[SharedViewModelQuest::class.java]
        val hatsune = provider[SharedViewModelHatsune::class.java]
        val tower = provider[SharedViewModelTower::class.java]
        val srt = provider[SharedViewModelSrt::class.java]
    }

    fun save(provider: ViewModelProvider): Bundle = with(Models(provider)) {
        bundleOf(
            CHARA to chara.selectedChara?.unitId,
            MINION to chara.selectedMinion?.map { it.unitId }?.toIntArray(),
            RARITY_6 to chara.selectedRarity6Status?.item?.itemId,
            SINGLE_CHARA to chara.showSingleChara,
            MY_CHARA to chara.useMyChara,
            BACK_FLAG to chara.backFlag,
            COMPARISON to intArrayOf(
                chara.rankComparisonFrom, chara.rankComparisonTo,
                chara.equipmentComparisonFrom, chara.equipmentComparisonTo
            ),
            COMPARISON_FROM_LIST to chara.equipmentComparisonFromList?.toIntArray(),
            COMPARISON_TO_LIST to chara.equipmentComparisonToList?.toIntArray(),
            ACTION_TYPE to chara.selectedActionType,
            ACTION_DETAILS to chara.selectedActionDetails,

            EQUIPMENT to equipment.selectedEquipment?.equipmentId,
            EQUIPMENT_ALL_KEY to equipment.equipmentAllKey?.name,
            DROPS to equipment.selectedDrops.value?.map { it.itemId }?.toIntArray(),

            PERIOD to clanBattle.selectedPeriod.value?.clanBattleId,
            ENEMY to clanBattle.selectedEnemyList?.map { it.enemyId }?.toIntArray(),
            ENEMY_TITLE to clanBattle.selectedEnemyTitle,
            ENEMY_MINION to clanBattle.selectedMinion?.map { it.enemyId }?.toIntArray(),
            SECRET_DUNGEON to clanBattle.selectedSecretDungeon.value?.dungeonAreaId,

            QUEST_AREA to quest.selectedQuestArea?.areaId,
            QUEST_NORMAL to quest.includeNormal,
            QUEST_HARD to quest.includeHard,

            HATSUNE to hatsune.selectedHatsune.value?.eventId,
            TOWER to tower.selectedTowerArea.value?.areaId,
            SRT to srt.selectedSrt?.let { intArrayOf(it.readingId, it.panelId) },
            SRT_FROM_LIST to srt.isFromList,
            EXTENSION to UserSettings.get().selectedExtension?.type?.name
        )
    }

    /***
     * The returned function reads the database and must run on a worker thread. Characters and equipment must be loaded before.
     * If it returns false, a selection could not be restored (for example because the database changed) and the screen must not be restored.
     */
    fun restore(provider: ViewModelProvider, state: Bundle): () -> Boolean {
        val models = Models(provider)
        return { models.restore(state) }
    }

    private fun Models.restore(state: Bundle): Boolean {
        var complete = true

        // Nothing saved = nothing to restore
        fun <T : Any> find(key: String, query: (Int) -> T?): T? {
            if (!state.containsKey(key) || state.getInt(key) == 0) return null
            return query(state.getInt(key)).also { if (it == null) complete = false }
        }

        fun <T : Any> findAll(key: String, query: (Int) -> T?): MutableList<T>? {
            val ids = state.getIntArray(key) ?: return null
            return ids.toList().mapNotNull(query).toMutableList().also { if (it.size != ids.size) complete = false }
        }

        val charas = chara.charaList.value.orEmpty()
        chara.mSetSelectedChara(find(CHARA) { id -> charas.find { it.unitId == id } })
        // The selection may come from a character viewed earlier, so search all characters if the current one doesn't have it
        val candidates = listOfNotNull(chara.selectedChara) + charas
        chara.selectedMinion = findAll(MINION) { id ->
            candidates.firstNotNullOfOrNull { c ->
                c.skills.firstNotNullOfOrNull { skill -> skill.friendlyMinionList.find { it.unitId == id } }
            }
        }
        chara.selectedRarity6Status = find(RARITY_6) { id ->
            candidates.firstNotNullOfOrNull { c -> c.rarity6Status.find { it.item.itemId == id } }
        }
        chara.showSingleChara = state.getBoolean(SINGLE_CHARA)
        chara.useMyChara = state.getBoolean(MY_CHARA)
        chara.backFlag = state.getBoolean(BACK_FLAG)
        state.getIntArray(COMPARISON)?.let {
            chara.rankComparisonFrom = it[0]
            chara.rankComparisonTo = it[1]
            chara.equipmentComparisonFrom = it[2]
            chara.equipmentComparisonTo = it[3]
        }
        chara.equipmentComparisonFromList = state.getIntArray(COMPARISON_FROM_LIST)?.toList()
        chara.equipmentComparisonToList = state.getIntArray(COMPARISON_TO_LIST)?.toList()
        chara.selectedActionType = state.getInt(ACTION_TYPE)
        chara.selectedActionDetails = state.getInt(ACTION_DETAILS, -1)

        val equipments = equipment.equipmentMap.value.orEmpty()
        equipment.selectedEquipment = find(EQUIPMENT) { id ->
            equipments[id] ?: charas.flatMap { listOf(it.uniqueEquipment, it.uniqueEquipment2) }
                .find { it.equipmentId == id }
        }
        equipment.equipmentAllKey = state.getString(EQUIPMENT_ALL_KEY)?.let { EquipmentAllKey.valueOf(it) }
        findAll(DROPS) { id -> equipments[id] ?: getItem(id) }?.let { equipment.selectedDrops.postValue(it) }

        find(PERIOD) { id -> DBHelper.get().getClanBattlePeriod()?.find { it.clanBattleId == id } }?.let { period ->
            // The phase fragments need phaseList when they are restored
            DBHelper.get().getClanBattlePhase(period.clanBattleId)?.let { period.phaseList.addAll(it) }
            clanBattle.selectedPeriod.postValue(period)
        }
        findAll(ENEMY) { id -> (DBHelper.get().getEnemy(id) ?: DBHelper.get().getSekaiEnemy(id))?.enemy }?.let {
            clanBattle.mSetSelectedBoss(it, state.getString(ENEMY_TITLE).orEmpty())
        }
        val enemyMinions = clanBattle.selectedEnemyList.orEmpty().withMinions()
        clanBattle.selectedMinion = findAll(ENEMY_MINION) { id ->
            enemyMinions.find { it.enemyId == id } ?: DBHelper.get().getEnemyMinion(id)?.enemy
        }
        find(SECRET_DUNGEON) { id -> DBHelper.get().getSecretDungeonPeriods()?.find { it.dungeonAreaId == id } }?.let {
            clanBattle.selectedSecretDungeon.postValue(it)
        }

        quest.selectedQuestArea = find(QUEST_AREA) { id -> MasterQuest().questArea?.find { it.areaId == id } }
        quest.includeNormal = state.getBoolean(QUEST_NORMAL)
        quest.includeHard = state.getBoolean(QUEST_HARD)

        find(HATSUNE) { id -> MasterHatsune().getHatsune().find { it.eventId == id } }?.let {
            hatsune.selectedHatsune.postValue(it)
        }
        find(TOWER) { id -> MasterTower().getTower().find { it.areaId == id } }?.let {
            tower.selectedTowerArea.postValue(it)
        }
        state.getIntArray(SRT)?.let { (readingId, panelId) ->
            val panels = MasterSrt().getSrtPanels()
            srt.srtList.postValue(panels)
            srt.selectedSrt = panels.find { it.readingId == readingId && it.panelId == panelId }
            srt.isFromList = state.getBoolean(SRT_FROM_LIST)
            if (srt.selectedSrt == null) complete = false
        }
        state.getString(EXTENSION)?.let { type ->
            UserSettings.get().selectedExtension =
                UserSettings.get().loadExtensionInfo().find { it.type.name == type }
            if (UserSettings.get().selectedExtension == null) complete = false
        }
        return complete
    }

    private fun getItem(id: Int): Item? {
        return DBHelper.get().getEquipmentPiece(id) ?: DBHelper.get().getItemData(id)?.let {
            GeneralItem(it.itemId, it.itemName, ItemType.GENERAL_ITEM, it.description, it.itemId)
        }
    }

    // Minions can have minions of their own
    private fun List<Enemy>.withMinions(): List<Enemy> {
        return flatMap { enemy -> listOf(enemy) + enemy.skills.flatMap { it.enemyMinionList }.withMinions() }
    }

    private companion object {
        const val CHARA = "chara"
        const val MINION = "minion"
        const val RARITY_6 = "rarity6"
        const val SINGLE_CHARA = "singleChara"
        const val MY_CHARA = "myChara"
        const val BACK_FLAG = "backFlag"
        const val COMPARISON = "comparison"
        const val COMPARISON_FROM_LIST = "comparisonFromList"
        const val COMPARISON_TO_LIST = "comparisonToList"
        const val ACTION_TYPE = "actionType"
        const val ACTION_DETAILS = "actionDetails"
        const val EQUIPMENT = "equipment"
        const val EQUIPMENT_ALL_KEY = "equipmentAllKey"
        const val DROPS = "drops"
        const val PERIOD = "period"
        const val ENEMY = "enemy"
        const val ENEMY_TITLE = "enemyTitle"
        const val ENEMY_MINION = "enemyMinion"
        const val SECRET_DUNGEON = "secretDungeon"
        const val QUEST_AREA = "questArea"
        const val QUEST_NORMAL = "questNormal"
        const val QUEST_HARD = "questHard"
        const val HATSUNE = "hatsune"
        const val TOWER = "tower"
        const val SRT = "srt"
        const val SRT_FROM_LIST = "srtFromList"
        const val EXTENSION = "extension"
    }
}
