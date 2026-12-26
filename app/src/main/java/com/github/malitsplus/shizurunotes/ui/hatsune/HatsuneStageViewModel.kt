package com.github.malitsplus.shizurunotes.ui.hatsune

import androidx.lifecycle.ViewModel
import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.EventSchedule
import com.github.malitsplus.shizurunotes.data.EventType
import com.github.malitsplus.shizurunotes.ui.base.HatsuneStageVT
import com.github.malitsplus.shizurunotes.ui.base.HintTextVT
import com.github.malitsplus.shizurunotes.ui.base.OnItemActionListener
import com.github.malitsplus.shizurunotes.ui.base.ViewType
import com.github.malitsplus.shizurunotes.ui.shared.SharedViewModelHatsune

class HatsuneStageViewModel(
    private val sharedHatsune: SharedViewModelHatsune
) : ViewModel() {

    fun getViewList(types: Set<EventType>, showAlwaysOpen: Boolean, query: String): MutableList<ViewType<*>> {
        val stages = sharedHatsune.hatsuneStageList.value.orEmpty()
            .filter { it.type in types && it.matches(query) }
            .sortedByDescending { it.startTime }
        // All Shiori events are always open, hiding them would leave an empty list
        val shown = stages.filter { showAlwaysOpen || it.type == EventType.Shiori || !it.isAlwaysOpen }
        val viewList = mutableListOf<ViewType<*>>()
        if (shown.size < stages.size) {
            viewList.add(HintTextVT(I18N.getString(R.string.event_always_open_hidden, stages.size - shown.size)))
        } else if (stages.isEmpty() && !sharedHatsune.hatsuneStageList.value.isNullOrEmpty()) {
            val message = if (query.isBlank()) R.string.text_no_data_in_db else R.string.hint_text_search_no_result
            viewList.add(HintTextVT(I18N.getString(message)))
        }
        shown.groupBy { it.startTime.year }.forEach { (year, events) ->
            viewList.add(
                HintTextVT(
                    if (year >= EventSchedule.ALWAYS_OPEN_YEAR) I18N.getString(R.string.event_always_open)
                    else I18N.getString(R.string.event_year_d, year)
                )
            )
            events.mapTo(viewList) { HatsuneStageVT(it) }
        }
        return viewList
    }
}

interface OnHatsuneClickListener<T> : OnItemActionListener {
    fun onStageClicked(item: T)
}