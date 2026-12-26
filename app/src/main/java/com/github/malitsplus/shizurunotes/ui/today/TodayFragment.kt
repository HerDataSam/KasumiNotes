package com.github.malitsplus.shizurunotes.ui.today

import androidx.core.os.bundleOf
import com.github.malitsplus.shizurunotes.ui.MainActivity
import com.github.malitsplus.shizurunotes.ui.base.FOCUS_ID
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.edit
import androidx.core.view.doOnLayout
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.findNavController
import androidx.navigation.fragment.findNavController
import androidx.navigation.navOptions
import com.afollestad.materialdialogs.MaterialDialog
import com.afollestad.materialdialogs.list.listItems
import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.EventSchedule
import com.github.malitsplus.shizurunotes.databinding.FragmentTodayBinding
import com.github.malitsplus.shizurunotes.ui.calendar.CalendarViewModel
import com.github.malitsplus.shizurunotes.ui.calendar.CalendarViewModelFactory
import com.github.malitsplus.shizurunotes.ui.shared.SharedViewModelChara
import com.github.malitsplus.shizurunotes.user.UserSettings
import com.google.android.material.appbar.MaterialToolbar

class TodayFragment : Fragment() {
    private lateinit var binding: FragmentTodayBinding
    private lateinit var sharedChara: SharedViewModelChara
    private lateinit var sharedCalendar: CalendarViewModel
    private lateinit var todayVM: TodayViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        sharedChara = ViewModelProvider(requireActivity()).get(SharedViewModelChara::class.java)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        sharedCalendar = ViewModelProvider(requireActivity()).get(CalendarViewModel::class.java)
        sharedCalendar.initData()
        todayVM =
            ViewModelProvider(requireActivity(), CalendarViewModelFactory(sharedCalendar))[TodayViewModel::class.java]

        binding = FragmentTodayBinding.inflate(inflater, container, false)

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        with(binding) {
            todayTimelineScroll.setOnScrollChangeListener { _, x, _, _, _ ->
                todayVM.scrollX = x
                syncTimeline(x)
            }
            todayTimelineScroll.doOnLayout {
                val x = todayVM.scrollX ?: todayTimeline.initialScrollX
                it.scrollTo(x, 0)
                syncTimeline(it.scrollX)
            }
            setOptionItemClickListener(todayToolbar)

            var noticeString = ""
            if (UserSettings.get().isCustomDB()) {
                val memo = UserSettings.get().getCustomDBMemo()
                if (memo.isNotBlank())
                    noticeString =
                        I18N.getString(R.string.using_custom_db).plus("\n").plus(memo)
                customDbNotice.visibility = View.VISIBLE
            }
            customDbNotice.text = noticeString

            /*
            val packageName = "com.github.herdatasam.kasuminotes2.intendedMiss"

            try {
                context?.packageManager?.getPackageInfo(packageName, 0)
                newAppIntentButton.visibility = View.VISIBLE
            } catch (e: PackageManager.NameNotFoundException) {
                newAppIntentButton.visibility = View.GONE
            }

            clickListener = View.OnClickListener {
                val sendIntent: Intent? = context?.packageManager?.getLaunchIntentForPackage(packageName)?.apply {
                    action = Intent.ACTION_SEND
                    putExtra("userData",
                        UserSettings.get().getUserData())
                    type = "text/plain"
                    //setClassName(packageName,
                    //    "$packageName.MainActivity")
                }
                sendIntent?.let {
                    startActivity(it)
                }
            }
            */
            this
        }
    }

    private fun setOptionItemClickListener(toolbar: MaterialToolbar) {
        toolbar.setOnMenuItemClickListener {
            when (it.itemId) {
                R.id.menu_today_calendar -> {
                    findNavController().navigate(TodayFragmentDirections.actionTodayToNavCalendar())
                }

                R.id.menu_today_all_contents -> navigateTo(R.id.nav_information)
            }
            true
        }
    }

    override fun onResume() {
        super.onResume()
        showTimeline()
    }

    private fun showTimeline() {
        val timeline = todayVM.getTimeline()
        val preference = UserSettings.get().preference
        val showCampaign = preference.getBoolean(UserSettings.TIMELINE_SHOW_CAMPAIGN, false)
        binding.todayTimelineAxis.timeline = timeline
        binding.todayTimeline.setTimeline(timeline, showCampaign, ::onBarClicked) {
            preference.edit { putBoolean(UserSettings.TIMELINE_SHOW_CAMPAIGN, !showCampaign) }
            showTimeline()
        }
    }

    private fun syncTimeline(x: Int) {
        binding.todayTimelineAxis.stickyX = x
        binding.todayTimeline.setStickyX(x)
    }

    private fun onBarClicked(bar: TimelineBar) {
        val schedules = bar.schedules
        if (schedules.size == 1) {
            openSchedule(schedules.first())
            return
        }
        MaterialDialog(requireContext()).show {
            title(text = bar.group.label)
            listItems(items = schedules.map { it.title + "\n" + it.durationStringForToday }) { _, index, _ ->
                openSchedule(schedules[index])
            }
        }
    }
}

/** Opens the screen of the schedule, which highlights it */
fun Fragment.openSchedule(schedule: EventSchedule) = navigateTo(schedule.navTarget, schedule.listId)

private fun Fragment.navigateTo(navTarget: Int, focusId: Int = 0) = (requireActivity() as MainActivity).openScreen(navTarget, focusId)

fun MainActivity.openScreen(navTarget: Int, focusId: Int) {
    if (navTarget == R.id.nav_information) return openTab(navTarget)
    findNavController(R.id.nav_host_fragment).navigate(navTarget, bundleOf(FOCUS_ID to focusId), navOptions {
        launchSingleTop = true
        anim {
            enter = R.anim.slide_in_right
            exit = R.anim.slide_out_left
            popEnter = R.anim.slide_in_left
            popExit = R.anim.slide_out_right
        }
    })
}
