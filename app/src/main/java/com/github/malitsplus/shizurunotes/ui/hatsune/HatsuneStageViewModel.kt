package com.github.malitsplus.shizurunotes.ui.hatsune

import androidx.lifecycle.ViewModel
import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.EventType
import com.github.malitsplus.shizurunotes.ui.base.HatsuneStageVT
import com.github.malitsplus.shizurunotes.ui.base.HintTextVT
import com.github.malitsplus.shizurunotes.ui.base.OnItemActionListener
import com.github.malitsplus.shizurunotes.ui.base.ViewType
import com.github.malitsplus.shizurunotes.ui.shared.SharedViewModelHatsune

class HatsuneStageViewModel(
    private val sharedHatsune: SharedViewModelHatsune
) : ViewModel() {

    fun getViewList(types: Set<EventType>, showAlwaysOpen: Boolean): MutableList<ViewType<*>> {
        val stages = sharedHatsune.hatsuneStageList.value.orEmpty().filter { it.type in types }.sortedByDescending { it.startTime }
        // All Shiori events are always open, hiding them would leave an empty list
        val shown = stages.filter { showAlwaysOpen || it.type == EventType.Shiori || !it.isAlwaysOpen }
        val viewList = mutableListOf<ViewType<*>>()
        if (shown.size < stages.size) {
            viewList.add(HintTextVT(I18N.getString(R.string.event_always_open_hidden, stages.size - shown.size)))
        } else if (stages.isEmpty() && !sharedHatsune.hatsuneStageList.value.isNullOrEmpty()) {
            viewList.add(HintTextVT(I18N.getString(R.string.text_no_data_in_db)))
        }
        return viewList.apply { addAll(shown.map { HatsuneStageVT(it) }) }
    }
}

interface OnHatsuneClickListener<T> : OnItemActionListener {
    fun onStageClicked(item: T)
}