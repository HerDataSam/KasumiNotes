package com.github.malitsplus.shizurunotes.ui.today

import androidx.lifecycle.ViewModel
import com.github.malitsplus.shizurunotes.ui.calendar.CalendarViewModel
import java.time.LocalDateTime

class TodayViewModel(
    val calendarVM: CalendarViewModel
) : ViewModel() {

    /** Horizontal position of the timeline, null shows today */
    var scrollX: Int? = null

    fun getTimeline(): Timeline = Timeline(calendarVM.allSchedules, LocalDateTime.now())
}
