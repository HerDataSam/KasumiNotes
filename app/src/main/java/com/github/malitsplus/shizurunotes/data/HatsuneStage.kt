package com.github.malitsplus.shizurunotes.data

import androidx.annotation.StringRes
import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.common.Statics
import com.github.malitsplus.shizurunotes.common.TextImage
import com.github.malitsplus.shizurunotes.user.UserSettings
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class HatsuneStage(
    val eventId: Int,
    val teaserTime: LocalDateTime,
    val startTime: LocalDateTime,
    val endTime: LocalDateTime,
    val title: String,
    val type: EventType = EventType.Hatsune,
    private val bannerUnitId: Int = 0,
    private val originalEventId: Int = 0,
    private val charaNames: List<String> = emptyList()
) {
    val battleWaveGroupMap = mutableMapOf<String, WaveGroup>()

    //    val spBattleWaveGroupMap = mutableMapOf<String, WaveGroup>()
    val hatsuneItem = mutableListOf<Item>()

    /** Bonuses of the featured characters in the boss battles */
    var bonuses: List<ContentRow> = emptyList()
    /** Everything to get from the quests and missions */
    var rewardTotal: RewardTotal? = null
    val isRerun get() = originalEventId != 0
    val pattern = DateTimeFormatter.ofPattern(I18N.getString(R.string.text_year_month_day_format))
    val durationString: String
        get() {
            return startTime.format(pattern) + "  ~  " + endTime.format(pattern)
        }
    val isBeforeTeaser: Boolean
        get() {
            return LocalDateTime.now().isBefore(teaserTime)
        }
    val teaserTimeString: String
        get() {
            return I18N.getString(R.string.hatsune_teaser_time, teaserTime.format(pattern))
        }
    val startTimeString: String
        get() {
            return I18N.getString(R.string.hatsune_start_time, startTime.format(pattern))
        }
    val endTimeString: String
        get() {
            return I18N.getString(R.string.hatsune_end_time, endTime.format(pattern))
        }
    // Reruns and newer side stories have no banner of their own, so use the original event's
    private val bannerUrl = Statics.EVENT_BANNER_URL.format(if (originalEventId != 0) originalEventId else eventId)

    // In the order to try. A Seven event ends with the character icon because its banner may not exist
    fun imageUrls(server: String): List<String> =
        TextImage.urls(bannerUrl, server) +
                if (type == EventType.Seven) listOf(Statics.ICON_URL.format(bannerUnitId + 30)) else emptyList()

    val imageUrls: List<String>
        get() = imageUrls(UserSettings.get().getUserServer())

    // Only Hatsune reruns have an original_event_id
    @get:StringRes
    val badge: Int
        get() = if (type == EventType.Hatsune && originalEventId != 0) R.string.event_badge_rerun else 0
    val badgeText: String
        get() = if (badge == 0) "" else I18N.getString(badge)

    /** Always-open runs have no real dates, side stories are always open but have a real start time */
    val hasDates: Boolean
        get() = startTime.year < EventSchedule.ALWAYS_OPEN_YEAR

    fun state(now: LocalDateTime) = ScheduleState.of(startTime, endTime, now)

    /** Most events have ended and all side stories are always open, so these get no chip */
    val stateChip: ScheduleState?
        get() = state(LocalDateTime.now()).takeIf { type != EventType.Shiori && it != ScheduleState.ENDED }

    val revisedTitle = title.replace("\\n", " ")

    /** Whether the bosses were read, an event can have none */
    var isLoaded = false

    /** Searches the title and the featured characters, ignoring spaces and case */
    fun matches(query: String): Boolean {
        val text = query.filterNot { it.isWhitespace() }
        return (charaNames + revisedTitle).any { name ->
            name.filterNot { it.isWhitespace() }.contains(text, ignoreCase = true)
        }
    }

    companion object {
        /** Newest first, runs without dates last */
        fun sort(stages: List<HatsuneStage>) =
            stages.sortedWith(compareByDescending<HatsuneStage> { it.hasDates }.thenByDescending { it.startTime })

        /** The ongoing event that started last, otherwise the next one to start */
        fun current(stages: List<HatsuneStage>, now: LocalDateTime): HatsuneStage? {
            val byState = stages.groupBy { it.state(now) }
            return byState[ScheduleState.ONGOING]?.maxByOrNull { it.startTime }
                ?: byState[ScheduleState.UPCOMING]?.minByOrNull { it.startTime }
        }
    }
}