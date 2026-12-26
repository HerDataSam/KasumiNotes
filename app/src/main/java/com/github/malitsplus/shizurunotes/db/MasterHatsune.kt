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
        return (db.getHatsuneSchedule(null).orEmpty().toStages(EventType.Hatsune) +
                db.getShioriSchedule(includeAlwaysOpen = true).sortedByDescending { it.eventId }.toStages(EventType.Shiori) +
                db.getSevenSchedule().sortedByDescending { it.eventId }.toStages(EventType.Seven)).toMutableList()
    }

    private fun List<HatsuneSchedule>.toStages(type: EventType): List<HatsuneStage> {
        val formatter = DateTimeFormatter.ofPattern("yyyy/M/d H:m:s")
        return map {
            HatsuneStage(
                it.eventId,
                LocalDateTime.parse(it.teaserTime, formatter),
                LocalDateTime.parse(it.startTime, formatter),
                LocalDateTime.parse(it.endTime, formatter),
                it.title,
                type,
                it.bannerUnitId,
                it.originalEventId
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

            EventType.Seven -> db.getSevenBosses(hatsune.eventId).forEach {
                val name = if (it.mode == 0) it.questName else I18N.getString(R.string.event_boss_mode, it.questName, it.mode)
                addWave(name, db.getWaveGroup("seven", it.waveGroupId))
            }

            else -> {
                db.getHatsuneBattle(hatsune.eventId)?.forEach {
                    addWave(it.questName, db.getWaveGroupData(it.waveGroupId1)?.getWaveGroup(true))
                }
                db.getHatsuneSP(hatsune.eventId)?.forEach {
                    addWave(I18N.getString(R.string.sp_mode_d, it.mode), db.getWaveGroupData(it.waveGroupId)?.getWaveGroup(true))
                }
                db.getHatsuneItem(hatsune.eventId)?.forEach { hatsune.hatsuneItem.addAll(it.unitMaterials()) }
            }
        }
        return hatsune
    }
}
