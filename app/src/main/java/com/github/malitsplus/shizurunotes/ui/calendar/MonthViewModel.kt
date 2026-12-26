package com.github.malitsplus.shizurunotes.ui.calendar

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import java.time.LocalDate
import java.time.LocalDateTime

/***
 * What the calendar shows, also restored after the system killed the process
 */
class MonthViewModel(private val savedState: SavedStateHandle) : ViewModel() {
    val today: LocalDate
        get() = gameDay(LocalDateTime.now())

    /** The month of this day is shown */
    var selectedDay: LocalDate
        get() = savedState.get<String>("selectedDay")?.let { LocalDate.parse(it) } ?: today
        set(value) {
            savedState["selectedDay"] = value.toString()
        }

    var hidden: Set<CalendarFilter>
        get() = savedState.get<ArrayList<String>>("hidden").orEmpty().map { CalendarFilter.valueOf(it) }.toSet()
        set(value) {
            savedState["hidden"] = ArrayList(value.map { it.name })
        }

    fun moveMonth(months: Int) {
        val month = selectedDay.withDayOfMonth(1).plusMonths(months.toLong())
        selectedDay = today.takeIf { it.withDayOfMonth(1) == month } ?: month
    }
}
