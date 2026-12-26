package com.github.malitsplus.shizurunotes.data

import android.text.format.DateFormat
import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.db.Column
import com.github.malitsplus.shizurunotes.user.UserSettings
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

class ClanBattlePeriod(
    @Column("clan_battle_id") val clanBattleId: Int,
    @Column("release_month") val releaseMonth: Int = 0,
    @Column("start_time") val startTimeString: String = "",
    @Column("end_time") val endTimeString: String = ""
) {

    val startTime: LocalDateTime by lazy {
        parseDateTime(startTimeString)
    }

    val endTime: LocalDateTime by lazy {
        parseDateTime(endTimeString)
    }

    var zodiacImage: Int

    init {
        zodiacImage = when (startTime.monthValue) {
            2 -> R.drawable.zodiac_aquarious
            3 -> R.drawable.zodiac_pisces
            4 -> R.drawable.zodiac_aries
            5 -> R.drawable.zodiac_taurus
            6 -> R.drawable.zodiac_gemini
            7 -> R.drawable.zodiac_cancer
            8 -> R.drawable.zodiac_leo
            9 -> R.drawable.zodiac_virgo
            10 -> R.drawable.zodiac_libra
            11 -> R.drawable.zodiac_scorpio
            12 -> R.drawable.zodiac_sagittarious
            1 -> R.drawable.zodiac_capricorn
            else -> R.drawable.mic_chara_icon_place_holder
        }
    }

    val periodText: String by lazy {
        val locale = Locale(UserSettings.get().getLanguage())
        val format = DateFormat.getBestDateTimePattern(locale, "MMM yyyy")
        startTime.format(DateTimeFormatter.ofPattern(format))
    }

    private fun parseDateTime(dateStr: String): LocalDateTime {
        if (dateStr.isBlank()) return LocalDateTime.now()
        val formatters = listOf(
            DateTimeFormatter.ofPattern("yyyy/M/d H:m:s"),
            DateTimeFormatter.ofPattern("yyyy/M/d HH:mm:ss"),
            DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss"),
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
        )
        for (formatter in formatters) {
            try {
                return LocalDateTime.parse(dateStr, formatter)
            } catch (_: Exception) {}
        }
        return LocalDateTime.now()
    }
}
