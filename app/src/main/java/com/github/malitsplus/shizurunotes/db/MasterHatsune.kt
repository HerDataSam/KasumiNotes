package com.github.malitsplus.shizurunotes.db

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.EventType
import com.github.malitsplus.shizurunotes.data.HatsuneStage
import com.github.malitsplus.shizurunotes.data.WaveGroup
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class MasterHatsune {
    /** All Hatsune, Shiori and Seven events, newest first within each type */
    fun getHatsune(): MutableList<HatsuneStage> {
        val db = DBHelper.get()
        val runs = db.getHatsuneSchedule(null, includeUntitled = true).orEmpty()
        val sideStories = db.getShioriSchedule(includeAlwaysOpen = true).sortedByDescending { it.eventId }
        val sevens = db.getSevenSchedule().sortedByDescending { it.eventId }
        val titles = titlesByRoot(runs + sideStories)
        val names = getCharaNames(db)
        return (runs.toStages(EventType.Hatsune, titles, names) +
                sideStories.toStages(EventType.Shiori, titles, names) +
                sevens.toStages(EventType.Seven, titles, names)).toMutableList()
    }

    /** Names of the featured characters by event id, used by the search */
    private fun getCharaNames(db: DBHelper): Map<Int, List<String>> = listOf(
        "SELECT event_id, banner_unit_id AS unit_id FROM hatsune_schedule",
        "SELECT event_id, unit_id FROM hatsune_unlock_unit_condition",
        "SELECT event_id, banner_unit_id AS unit_id FROM seven_event_setting"
    ).flatMap { db.getContentRecords("SELECT e.event_id, u.unit_name FROM ($it) e JOIN unit_data u ON u.unit_id = e.unit_id") }
        .groupBy({ it.int("event_id") }, { it.text("unit_name") })

    private fun List<HatsuneSchedule>.toStages(
        type: EventType, titles: Map<Int, String>, names: Map<Int, List<String>>
    ): List<HatsuneStage> {
        val formatter = DateTimeFormatter.ofPattern("yyyy/M/d H:m:s")
        return map {
            HatsuneStage(
                it.eventId,
                LocalDateTime.parse(it.teaserTime, formatter),
                LocalDateTime.parse(it.startTime, formatter),
                LocalDateTime.parse(it.endTime, formatter),
                it.title.ifEmpty { titles[it.rootId].orEmpty() },
                type,
                it.bannerUnitId,
                it.originalEventId,
                (names[it.eventId].orEmpty() + names[it.rootId].orEmpty()).distinct()
            )
        }
    }

    fun getHatsuneBattleWave(hatsune: HatsuneStage): HatsuneStage {
        val db = DBHelper.get()
        fun addWave(name: String, wave: WaveGroup?) {
            wave?.let { hatsune.battleWaveGroupMap[name] = it }
        }
        when (hatsune.type) {
            EventType.Shiori -> {
                db.getShioriBosses(hatsune.eventId).forEach {
                    addWave(it.questName, db.getWaveGroupData(it.waveGroupId1)?.getWaveGroup(true))
                }
                db.getShioriItem(hatsune.eventId).forEach { hatsune.hatsuneItem.addAll(it.unitMaterials()) }
            }

            EventType.Seven -> {
                hatsune.bonuses = MasterBattleEffect().getSevenBonuses(hatsune.eventId)
                db.getSevenBosses(hatsune.eventId).forEach {
                    val name = if (it.mode == 0) it.questName else I18N.getString(R.string.event_boss_mode, it.questName, it.mode)
                    addWave(name, db.getWaveGroup("seven", it.waveGroupId))
                }
            }

            else -> {
                hatsune.bonuses = MasterBattleEffect().getHatsuneBonuses(hatsune.eventId)
                db.getHatsuneBattle(hatsune.eventId)?.forEach {
                    addWave(it.questName, db.getWaveGroupData(it.waveGroupId1)?.getWaveGroup(true))
                }
                db.getHatsuneSP(hatsune.eventId)?.forEach {
                    addWave(I18N.getString(R.string.sp_mode_d, it.mode), db.getWaveGroupData(it.waveGroupId)?.getWaveGroup(true))
                }
                db.getHatsuneItem(hatsune.eventId)?.forEach { hatsune.hatsuneItem.addAll(it.unitMaterials()) }
            }
        }
        hatsune.rewardTotal = MasterReward().event(hatsune.type, hatsune.eventId, hatsune.startTime, hatsune.endTime, hatsune.isRerun)
        hatsune.isLoaded = true
        return hatsune
    }

    companion object {
        /***
         * The title of an event moves to its rerun or side story, so a past run often has none of its own
         */
        fun titlesByRoot(schedules: List<HatsuneSchedule>): Map<Int, String> =
            schedules.filter { it.title.isNotEmpty() }.associate { it.rootId to it.title }
    }
}
