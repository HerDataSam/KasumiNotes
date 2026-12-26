package com.github.malitsplus.shizurunotes.ui.gacha

import androidx.lifecycle.ViewModel
import com.github.malitsplus.shizurunotes.data.EventType
import com.github.malitsplus.shizurunotes.data.GachaSchedule
import com.github.malitsplus.shizurunotes.ui.base.GachaListVT
import com.github.malitsplus.shizurunotes.ui.base.OnItemActionListener
import com.github.malitsplus.shizurunotes.ui.base.ViewType
import com.github.malitsplus.shizurunotes.ui.calendar.CalendarViewModel
import java.time.LocalDateTime

class GachaListViewModel(
    private val sharedCalendar: CalendarViewModel
) : ViewModel() {
    /** @param focusId the gacha the list was opened for, also shown when it has ended */
    fun getViewList(focusId: Int): List<ViewType<*>> = sharedCalendar.allSchedules
        .filter { it.type == EventType.PickUp && (it.id == focusId || it.endTime.isAfter(LocalDateTime.now())) }
        .sortedBy { it.startTime }
        .map { GachaListVT(it as GachaSchedule) }
}

interface OnGachaClickListener<T> : OnItemActionListener {
    fun onGachaClickedListener(item: GachaSchedule)
}