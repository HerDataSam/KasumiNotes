package com.github.malitsplus.shizurunotes.data

import com.github.malitsplus.shizurunotes.db.Column
import com.github.malitsplus.shizurunotes.db.DBHelper

class ClanBattlePhase(
    val phase: Int,
    @Column("wave_group_id_1") val waveGroupId1: Int? = null,
    @Column("wave_group_id_2") val waveGroupId2: Int? = null,
    @Column("wave_group_id_3") val waveGroupId3: Int? = null,
    @Column("wave_group_id_4") val waveGroupId4: Int? = null,
    @Column("wave_group_id_5") val waveGroupId5: Int? = null,
) {

    val bossList = mutableListOf<Enemy>()

    init {
        val waveGroupList = mutableListOf<WaveGroup>()
        DBHelper.get().getWaveGroupData(
            listOfNotNull(
                if (waveGroupId1 == 0) null else waveGroupId1,
                if (waveGroupId2 == 0) null else waveGroupId2,
                if (waveGroupId3 == 0) null else waveGroupId3,
                if (waveGroupId4 == 0) null else waveGroupId4,
                if (waveGroupId5 == 0) null else waveGroupId5
            )
        )?.forEach {
            waveGroupList.add(it.getWaveGroup(true))
        }

        waveGroupList.forEach { w ->
            w.enemyList.forEach { bossList.add(it) }
        }
    }

}
