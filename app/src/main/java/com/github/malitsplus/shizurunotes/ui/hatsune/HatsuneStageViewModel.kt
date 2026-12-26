package com.github.malitsplus.shizurunotes.ui.hatsune

import androidx.lifecycle.ViewModel
import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.EventType
import com.github.malitsplus.shizurunotes.data.HatsuneStage
import com.github.malitsplus.shizurunotes.ui.base.HatsuneStageVT
import com.github.malitsplus.shizurunotes.ui.base.HintTextVT
import com.github.malitsplus.shizurunotes.ui.base.OnItemActionListener
import com.github.malitsplus.shizurunotes.ui.base.ViewType
import com.github.malitsplus.shizurunotes.ui.shared.SharedViewModelHatsune
import java.time.LocalDateTime

class HatsuneStageViewModel(
    private val sharedHatsune: SharedViewModelHatsune
) : ViewModel() {

    fun getViewList(types: Set<EventType>, query: String): MutableList<ViewType<*>> {
        val stages = getStages(types).filter { it.matches(query) }
        val viewList = mutableListOf<ViewType<*>>()
        if (stages.isEmpty() && !sharedHatsune.hatsuneStageList.value.isNullOrEmpty()) {
            val message = if (query.isBlank()) R.string.text_no_data_in_db else R.string.hint_text_search_no_result
            viewList.add(HintTextVT(I18N.getString(message)))
        }
        HatsuneStage.sort(stages)
            .groupBy { if (it.hasDates) I18N.getString(R.string.event_year_d, it.startTime.year) else I18N.getString(R.string.event_always_open) }
            .forEach { (title, events) ->
                viewList.add(HintTextVT(title))
                events.mapTo(viewList) { HatsuneStageVT(it) }
            }
        return viewList
    }

    fun getCurrent(types: Set<EventType>): HatsuneStage? = HatsuneStage.current(getStages(types), LocalDateTime.now())

    private fun getStages(types: Set<EventType>) = sharedHatsune.hatsuneStageList.value.orEmpty().filter { it.type in types }
}

interface OnHatsuneClickListener<T> : OnItemActionListener {
    fun onStageClicked(item: T)
}