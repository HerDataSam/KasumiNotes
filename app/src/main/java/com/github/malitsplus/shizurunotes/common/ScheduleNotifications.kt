package com.github.malitsplus.shizurunotes.common

import android.Manifest
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import com.github.malitsplus.shizurunotes.utils.FileUtils
import com.github.malitsplus.shizurunotes.utils.LogUtils
import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.data.EventSchedule
import com.github.malitsplus.shizurunotes.db.MasterSchedule
import com.github.malitsplus.shizurunotes.ui.MainActivity
import com.github.malitsplus.shizurunotes.ui.calendar.CalendarFilter
import com.github.malitsplus.shizurunotes.user.UserSettings
import java.time.LocalDateTime
import java.time.ZoneOffset
import kotlin.concurrent.thread

const val NOTIFICATION_CHANNEL_SCHEDULE = "schedule"

class ScheduleNotice(val time: LocalDateTime, val schedule: EventSchedule, val isEnd: Boolean)

/***
 * Notifications at the start of a schedule and at 20:00 on the day before its end.
 * Only the next one has an alarm. What it shows is read from the database when it goes off, so a new database can't leave old alarms behind.
 */
object ScheduleNotifications {
    /** Last time whose notices were shown, in seconds */
    private const val LAST_SHOWN = "scheduleNotificationLastShown"
    private const val END_NOTICE_HOUR = 20

    /** Notices missed for longer, for example while the phone was off, are not shown any more */
    private const val MAX_DELAY_HOURS = 12L
    private const val MAX_LINES = 6

    /** The times in the database are Korean and Japanese time */
    private val GAME_ZONE: ZoneOffset = ZoneOffset.ofHours(9)

    fun notices(schedules: List<EventSchedule>, filters: Set<CalendarFilter>): List<ScheduleNotice> = schedules
        .filter { !it.isAlwaysOpen && it.startTime < it.endTime && CalendarFilter.of(it) in filters }
        .flatMap {
            val beforeEnd = it.endTime.toLocalDate().minusDays(1).atTime(END_NOTICE_HOUR, 0)
            listOfNotNull(
                ScheduleNotice(it.startTime, it, false),
                if (beforeEnd > it.startTime) ScheduleNotice(beforeEnd, it, true) else null
            )
        }.sortedBy { it.time }

    /** Notices after [last] that can be shown at [now] */
    fun due(notices: List<ScheduleNotice>, last: LocalDateTime, now: LocalDateTime): List<ScheduleNotice> =
        notices.filter { it.time > maxOf(last, now.minusHours(MAX_DELAY_HOURS)) && it.time <= now && it.schedule.endTime > now }

    /** The next alarm. In the past when notices are due, then it goes off at once */
    fun next(notices: List<ScheduleNotice>, last: LocalDateTime, now: LocalDateTime): LocalDateTime? =
        (due(notices, last, now).firstOrNull() ?: notices.firstOrNull { it.time > now })?.time

    fun isAllowed(context: Context): Boolean = NotificationManagerCompat.from(context).areNotificationsEnabled()

    fun turn(context: Context, filter: CalendarFilter, on: Boolean) {
        val preference = UserSettings.get().preference
        // Nothing from before the first switch was turned on
        if (on && enabledFilters().isEmpty()) setLastShown(LocalDateTime.now(GAME_ZONE))
        preference.edit { putBoolean(filter.notificationKey, on) }
        update(context)
    }

    /** Sets or cancels the alarm of the next notices */
    fun update(context: Context) {
        val appContext = context.applicationContext
        thread { synchronized(this) { setAlarm(appContext) } }
    }

    /** Shows what is due and sets the next alarm, not on the main thread */
    @Synchronized
    fun showDue(context: Context) {
        val now = LocalDateTime.now(GAME_ZONE)
        val due = due(loadNotices(), lastShown(), now)
        if (due.isNotEmpty()) {
            if (isAllowed(context)) show(context, due)
            setLastShown(now)
        }
        setAlarm(context)
    }

    private fun enabledFilters(): Set<CalendarFilter> =
        CalendarFilter.entries.filter { UserSettings.get().preference.getBoolean(it.notificationKey, false) }.toSet()

    private fun loadNotices(): List<ScheduleNotice> {
        val filters = enabledFilters()
        if (filters.isEmpty() || !FileUtils.checkFile(FileUtils.getDbFilePath())) return emptyList()
        return try {
            notices(MasterSchedule().getSchedule(null), filters)
        } catch (e: Exception) {
            LogUtils.file(LogUtils.E, "ScheduleNotifications", e.message, e.stackTrace)
            emptyList()
        }
    }

    private fun setAlarm(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = PendingIntent.getBroadcast(
            context, 0, Intent(context, ScheduleNotificationReceiver::class.java), PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val time = next(loadNotices(), lastShown(), LocalDateTime.now(GAME_ZONE))
        if (time == null) {
            alarmManager.cancel(intent)
        } else {
            // Inexact, so no permission for exact alarms is needed
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, time.toInstant(GAME_ZONE).toEpochMilli(), intent)
        }
    }

    private fun show(context: Context, due: List<ScheduleNotice>) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return
        val lines = due.map {
            I18N.getString(if (it.isEnd) R.string.notification_end else R.string.notification_start, it.schedule.title.trim())
        }.distinct()
        val id = due.last().time.toEpochSecond(GAME_ZONE).toInt()
        val single = due.first().schedule.takeIf { lines.size == 1 }
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(MainActivity.EXTRA_NAV_TARGET, single?.navTarget ?: R.id.nav_calendar)
            putExtra(MainActivity.EXTRA_FOCUS_ID, single?.listId ?: 0)
        }
        val text = single?.durationString ?: lines.joinToString()
        val builder = NotificationCompat.Builder(context, NOTIFICATION_CHANNEL_SCHEDULE)
            .setSmallIcon(R.drawable.mic_crepe_filled)
            .setContentTitle(if (single != null) lines.first() else I18N.getString(R.string.notification_count, lines.size))
            .setContentText(text)
            .setContentIntent(PendingIntent.getActivity(context, id, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT))
            .setAutoCancel(true)
        if (single == null) {
            builder.setStyle(NotificationCompat.InboxStyle().also { style ->
                lines.take(MAX_LINES).forEach { style.addLine(it) }
                if (lines.size > MAX_LINES) style.setSummaryText(I18N.getString(R.string.notification_more, lines.size - MAX_LINES))
            })
        }
        NotificationManagerCompat.from(context).notify(id, builder.build())
    }

    private fun lastShown(): LocalDateTime =
        LocalDateTime.ofEpochSecond(UserSettings.get().preference.getLong(LAST_SHOWN, 0), 0, GAME_ZONE)

    private fun setLastShown(time: LocalDateTime) =
        UserSettings.get().preference.edit { putLong(LAST_SHOWN, time.toEpochSecond(GAME_ZONE)) }
}

/** The alarm, a restart of the phone, an update of the app and a new time zone */
class ScheduleNotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val result = goAsync()
        thread {
            try {
                ScheduleNotifications.showDue(context.applicationContext)
            } finally {
                result.finish()
            }
        }
    }
}
