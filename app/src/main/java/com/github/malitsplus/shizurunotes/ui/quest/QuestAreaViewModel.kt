package com.github.malitsplus.shizurunotes.ui.quest

import androidx.lifecycle.ViewModel
import com.github.malitsplus.shizurunotes.ui.base.OnItemActionListener
import com.github.malitsplus.shizurunotes.ui.base.QuestAreaVT
import com.github.malitsplus.shizurunotes.ui.base.ViewType
import com.github.malitsplus.shizurunotes.ui.shared.SharedViewModelQuest

class QuestAreaViewModel(
    val sharedQuest: SharedViewModelQuest
) : ViewModel() {
    fun getViewList(isExploration: Boolean): MutableList<ViewType<*>> {
        val areas = sharedQuest.questAreaList.value.orEmpty().filter { it.isExploration == isExploration }
        val sorted = if (isExploration) {
            areas.sortedByDescending { it.areaId }
        } else {
            areas.sortedWith(compareBy({ it.startTime }, { it.areaNum })).asReversed()
        }
        return sorted.map { QuestAreaVT(it) }.toMutableList()
    }
}

interface OnQuestAreaClickListener<T> : OnItemActionListener {
    fun onQuestAreaClicked(item: T)
}