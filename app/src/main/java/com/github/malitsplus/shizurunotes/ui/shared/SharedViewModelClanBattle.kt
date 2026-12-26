package com.github.malitsplus.shizurunotes.ui.shared

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.github.malitsplus.shizurunotes.data.Enemy
import com.github.malitsplus.shizurunotes.data.SekaiEvent
import com.github.malitsplus.shizurunotes.db.DBHelper
import kotlin.concurrent.thread

class SharedViewModelClanBattle : ViewModel() {

    val loadingFlag = MutableLiveData(false)
    var selectedEnemyList: List<Enemy>? = null
    var selectedMinion: MutableList<Enemy>? = null
    var selectedEnemyTitle: String = ""

    var sekaiEventList = mutableListOf<SekaiEvent>()

    fun loadSekaiEvent() {
        if (sekaiEventList.isEmpty()) {
            thread(start = true) {
                loadingFlag.postValue(true)
                DBHelper.get().getSekaiEvents()?.let {
                    sekaiEventList.addAll(it)
                }
                loadingFlag.postValue(false)
            }
        }
    }

    fun mSetSelectedBoss(enemy: Enemy) {
        if (enemy.isMultiTarget) {
            enemy.skills.forEach {
                //多目标Boss技能值暂时仅供参考，非准确值
                it.setActionDescriptions(it.enemySkillLevel, enemy.children[0].property)
            }
        } else {
            enemy.skills.forEach {
                it.setActionDescriptions(it.enemySkillLevel, enemy.property)
            }
        }
        this.selectedEnemyList = listOf(enemy)
    }

    fun mSetSelectedBoss(enemyList: List<Enemy>, specifiedTitle: String = "") {
        enemyList.forEach { enemy ->
            if (enemy.isMultiTarget) {
                enemy.skills.forEach {
                    //多目标Boss技能值暂时仅供参考，非准确值
                    it.setActionDescriptions(it.enemySkillLevel, enemy.children[0].property)
                }
            } else {
                enemy.skills.forEach {
                    it.setActionDescriptions(it.enemySkillLevel, enemy.property)
                }
            }
        }
        this.selectedEnemyList = enemyList
        this.selectedEnemyTitle = specifiedTitle
    }
}
