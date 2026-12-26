package com.github.malitsplus.shizurunotes.ui.drop

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Item
import com.github.malitsplus.shizurunotes.data.Quest
import com.github.malitsplus.shizurunotes.db.MasterQuest
import com.github.malitsplus.shizurunotes.ui.base.HintTextVT
import com.github.malitsplus.shizurunotes.ui.base.ViewType
import com.github.malitsplus.shizurunotes.user.UserSettings
import kotlin.concurrent.thread

class DropQuestViewModel : ViewModel() {
    val searchedQuestList = MutableLiveData<List<ViewType<*>>>()

    /** The quests with the most of the items first, then with the best chance */
    fun search(quests: List<Quest>, items: List<Item>) {
        thread(start = true) {
            val master = MasterQuest()
            val matches = quests
                .filter { !it.isExploration && UserSettings.get().contentsMaxArea >= it.areaId.rem(100) }
                .groupBy { quest -> items.count { quest.contains(it.itemId) } }
                .filterKeys { it > 0 }
                .mapValues { (_, same) -> same.sortedByDescending { it.getOdds(items) } }
            val groups = listOf(
                R.string.text_condition_and to matches[items.size].orEmpty(),
                R.string.text_condition_andor to matches.filterKeys { it in 2 until items.size }.values.flatten().sortedByDescending { it.getOdds(items) },
                R.string.text_condition_or to matches[1].orEmpty().takeIf { items.size > 1 }.orEmpty()
            ).filter { it.second.isNotEmpty() }
            searchedQuestList.postValue(groups.flatMap { (title, found) ->
                listOfNotNull(HintTextVT(I18N.getString(title)).takeIf { items.size > 1 }) + found.map { master.drops(it, items) }
            }.ifEmpty { listOf(HintTextVT(I18N.getString(R.string.text_no_data_in_db))) })
        }
    }
}
