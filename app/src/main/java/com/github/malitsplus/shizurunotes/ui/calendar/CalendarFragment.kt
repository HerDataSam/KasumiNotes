package com.github.malitsplus.shizurunotes.ui.calendar

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.data.EventSchedule
import com.github.malitsplus.shizurunotes.data.Format
import com.github.malitsplus.shizurunotes.databinding.FragmentCalendarBinding
import com.github.malitsplus.shizurunotes.databinding.ItemCalendarScheduleBinding
import com.github.malitsplus.shizurunotes.ui.MainActivity
import com.github.malitsplus.shizurunotes.ui.base.loadImage
import com.github.malitsplus.shizurunotes.ui.today.openSchedule
import com.github.malitsplus.shizurunotes.ui.today.timeText
import com.github.malitsplus.shizurunotes.user.UserSettings
import com.google.android.material.chip.Chip
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth
import java.time.format.TextStyle

class CalendarFragment : Fragment() {
    private lateinit var binding: FragmentCalendarBinding
    private lateinit var calendarVM: CalendarViewModel
    private lateinit var monthVM: MonthViewModel

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentCalendarBinding.inflate(inflater, container, false)
        calendarVM = ViewModelProvider(requireActivity())[CalendarViewModel::class.java]
        calendarVM.initData()
        monthVM = ViewModelProvider(this)[MonthViewModel::class.java]
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        with(binding) {
            calendarToolbar.setNavigationOnClickListener { findNavController().navigateUp() }
            calendarToolbar.setOnMenuItemClickListener {
                findNavController().navigate(CalendarFragmentDirections.actionNavCalendarToNavEventNotification())
                true
            }
            calendarPrevious.setOnClickListener { moveMonth(-1) }
            calendarNext.setOnClickListener { moveMonth(1) }
            calendarToday.setOnClickListener { select(monthVM.today) }
            calendarMonthView.onSwipe = ::moveMonth
            CalendarFilter.values().forEach { filter ->
                val chip = layoutInflater.inflate(R.layout.view_step_chip, calendarFilters, false) as Chip
                chip.setText(filter.label)
                chip.isChecked = filter !in monthVM.hidden
                chip.setOnCheckedChangeListener { _, isChecked ->
                    monthVM.hidden = if (isChecked) monthVM.hidden - filter else monthVM.hidden + filter
                    show()
                }
                calendarFilters.addView(chip)
            }
        }
        show()
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        (activity as MainActivity).hideBottomNavigation()
    }

    override fun onDetach() {
        (activity as MainActivity).showBottomNavigation()
        super.onDetach()
    }

    private fun moveMonth(months: Int) {
        monthVM.moveMonth(months)
        show()
        // The new month comes in from the side it was swiped from
        binding.calendarMonthView.apply {
            translationX = width * months / 3f
            alpha = 0f
            animate().translationX(0f).alpha(1f).setDuration(200).start()
        }
    }

    private fun select(day: LocalDate) {
        monthVM.selectedDay = day
        show()
    }

    private fun show() {
        val day = monthVM.selectedDay
        val calendar = MonthCalendar(calendarVM.allSchedules, YearMonth.from(day), monthVM.hidden)
        val schedules = calendar.schedules(day)
        with(binding) {
            calendarMonth.text = Format.month(day.atStartOfDay(), UserSettings.get().getLanguage())
            calendarMonthView.setMonth(calendar, monthVM.today, day, ::select)
            calendarDay.text = getString(
                R.string.calendar_day_s_s, Format.date(day.atStartOfDay()),
                day.dayOfWeek.getDisplayName(TextStyle.SHORT, resources.configuration.locale)
            )
            calendarEmpty.isVisible = schedules.isEmpty()
            calendarSchedules.removeAllViews()
            schedules.forEach { calendarSchedules.addView(scheduleView(it)) }
        }
    }

    private fun scheduleView(schedule: EventSchedule): View =
        ItemCalendarScheduleBinding.inflate(layoutInflater, binding.calendarSchedules, false).apply {
            scheduleColor.setBackgroundColor(ContextCompat.getColor(requireContext(), schedule.group.color))
            scheduleTitle.text = schedule.title.trim()
            schedulePeriod.text = schedule.durationString
            scheduleTime.text = schedule.timeText(requireContext(), LocalDateTime.now())
            schedule.unitIconUrls.take(MAX_ICONS).forEach { url ->
                val icon = ImageView(requireContext())
                loadImage(icon, url, R.drawable.mic_chara_icon_place_holder, R.drawable.mic_chara_icon_error)
                val size = resources.getDimensionPixelSize(R.dimen.calendar_icon)
                scheduleIcons.addView(icon, size, size)
            }
            root.setOnClickListener { openSchedule(schedule) }
        }.root

    private companion object {
        const val MAX_ICONS = 2
    }
}
