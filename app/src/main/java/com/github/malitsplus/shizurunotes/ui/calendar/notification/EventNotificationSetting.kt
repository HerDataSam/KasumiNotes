package com.github.malitsplus.shizurunotes.ui.calendar.notification

import android.Manifest
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.preference.PreferenceFragmentCompat
import androidx.preference.SwitchPreferenceCompat
import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.ScheduleNotifications
import com.github.malitsplus.shizurunotes.ui.calendar.CalendarFilter
import com.google.android.material.snackbar.Snackbar

class EventNotificationSetting : PreferenceFragmentCompat() {
    /** The switch waiting for the permission */
    private var requested: CalendarFilter? = null

    private val requestPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) {
        val filter = requested ?: return@registerForActivityResult
        requested = null
        if (ScheduleNotifications.isAllowed(requireContext())) {
            ScheduleNotifications.turn(requireContext(), filter, true)
            findPreference<SwitchPreferenceCompat>(filter.notificationKey)?.isChecked = true
        } else {
            Snackbar.make(requireView(), R.string.notification_not_allowed, Snackbar.LENGTH_LONG).show()
        }
    }

    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        requested = savedInstanceState?.getString(REQUESTED)?.let { CalendarFilter.valueOf(it) }
        preferenceScreen = preferenceManager.createPreferenceScreen(requireContext()).apply {
            CalendarFilter.entries.forEach { filter ->
                addPreference(SwitchPreferenceCompat(context).apply {
                    key = filter.notificationKey
                    setTitle(filter.label)
                    setSummary(R.string.notification_summary)
                    isIconSpaceReserved = false
                    setOnPreferenceChangeListener { _, on -> onSwitched(filter, on as Boolean) }
                })
            }
        }
    }

    private fun onSwitched(filter: CalendarFilter, on: Boolean): Boolean {
        if (on && !ScheduleNotifications.isAllowed(requireContext())) {
            requested = filter
            requestPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            return false
        }
        ScheduleNotifications.turn(requireContext(), filter, on)
        return true
    }

    override fun onResume() {
        super.onResume()
        // The permission may have been taken away in the system settings
        if (!ScheduleNotifications.isAllowed(requireContext())) {
            CalendarFilter.entries.forEach { findPreference<SwitchPreferenceCompat>(it.notificationKey)?.isChecked = false }
            ScheduleNotifications.update(requireContext())
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(REQUESTED, requested?.name)
    }

    private companion object {
        const val REQUESTED = "requested"
    }
}
