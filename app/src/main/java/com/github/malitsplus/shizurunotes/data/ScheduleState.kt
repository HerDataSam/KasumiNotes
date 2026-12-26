package com.github.malitsplus.shizurunotes.data

import androidx.annotation.ColorRes
import androidx.annotation.StringRes
import com.github.malitsplus.shizurunotes.R
import java.time.LocalDateTime

/***
 * State of a schedule, shown as a chip. Ongoing has the color of the current time in the timeline
 */
enum class ScheduleState(@StringRes val label: Int, @ColorRes val color: Int) {
    ONGOING(R.string.today_ongoing, R.color.red_200),
    UPCOMING(R.string.today_upcoming, R.color.Cornflower),
    ENDED(R.string.today_ended, R.color.colorCustom),
    ALWAYS_OPEN(R.string.event_always_open, R.color.colorCustom);

    companion object {
        fun of(startTime: LocalDateTime, endTime: LocalDateTime, now: LocalDateTime): ScheduleState = when {
            endTime.year >= EventSchedule.ALWAYS_OPEN_YEAR -> ALWAYS_OPEN
            startTime.isAfter(now) -> UPCOMING
            endTime.isBefore(now) -> ENDED
            else -> ONGOING
        }
    }
}
