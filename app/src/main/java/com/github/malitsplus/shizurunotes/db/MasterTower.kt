package com.github.malitsplus.shizurunotes.db

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.TowerArea

class MasterTower {
    fun getTower(): MutableList<TowerArea> {
        var lastMaxFloorNum = 0
        val towerList = DBHelper.get().getTowerArea() ?: mutableListOf()
        towerList.forEach { towerArea ->
            towerArea.minFloorNum = lastMaxFloorNum + 1
            lastMaxFloorNum = towerArea.maxFloorNum
            towerArea.bossId = DBHelper.get().getTowerEnemyBoss(towerArea.minWaveId, towerArea.maxWaveId)
        }
        return towerList.toMutableList()
    }

    fun getTowerWave(tower: TowerArea): TowerArea {
        DBHelper.get().getTowerWave((tower.minFloorId..tower.maxFloorId step 10).toList())?.forEach { wave ->
            tower.towerWaveGroupMap[I18N.getString(R.string.tower_d_floor, wave.id % 10000)] = wave.getWaveGroup(true)
        }

        DBHelper.get().getTowerWave(listOf(tower.exQuestId))?.forEach { wave ->
            tower.towerWaveGroupMap[I18N.getString(R.string.tower_d_floor_ex, tower.maxFloorNum)] =
                wave.getWaveGroup(true)
        }

        DBHelper.get().getTowerCloister(tower.cloisterId)?.let { cloister ->
            var waveNumber = 1
            DBHelper.get().getTowerWave(cloister.waveGroupId)?.forEach { wave ->
                tower.towerWaveGroupMap[I18N.getString(R.string.tower_cloister_d_wave, waveNumber)] =
                    wave.getWaveGroup(true)
                waveNumber++
            }
        }

        return tower
    }
}
