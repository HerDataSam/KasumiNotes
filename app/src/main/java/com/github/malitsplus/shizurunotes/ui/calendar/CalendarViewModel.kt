package com.github.malitsplus.shizurunotes.ui.calendar

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.github.malitsplus.shizurunotes.data.EventSchedule
import com.github.malitsplus.shizurunotes.data.GachaSchedule
import com.github.malitsplus.shizurunotes.db.MasterSchedule

/***
 * The schedules of My Page, the calendar and the pickup list
 */
class CalendarViewModel(
    private val savedState: SavedStateHandle
) : ViewModel() {
    var allSchedules: List<EventSchedule> = emptyList()
        private set

    // Also restored after the system killed the process
    var selectedGacha: GachaSchedule?
        get() = savedState.get<Int>("selectedGachaId")?.let { id ->
            allSchedules.firstOrNull { it is GachaSchedule && it.id == id } as GachaSchedule?
        }
        set(value) {
            savedState["selectedGachaId"] = value?.id
        }

    fun initData() {
        if (allSchedules.isEmpty()) allSchedules = MasterSchedule().getSchedule(null)
    }

    /** Loads the schedules again the next time, for example after a new database */
    fun clear() {
        allSchedules = emptyList()
    }
}
