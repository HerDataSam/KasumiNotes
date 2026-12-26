package com.github.malitsplus.shizurunotes.ui.shared

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.github.malitsplus.shizurunotes.data.Quest
import com.github.malitsplus.shizurunotes.db.MasterQuest
import kotlin.concurrent.thread

/** All quests with their drops, for the search */
class SharedViewModelQuest : ViewModel() {
    val questList = MutableLiveData<List<Quest>>()

    fun loadData() {
        if (questList.value.isNullOrEmpty()) thread(start = true) { questList.postValue(MasterQuest().quest) }
    }
}
