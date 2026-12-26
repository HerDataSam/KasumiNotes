package com.github.malitsplus.shizurunotes.data

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.common.ResourceManager
import com.github.malitsplus.shizurunotes.common.Statics
import com.github.malitsplus.shizurunotes.db.GachaPickup
import com.github.malitsplus.shizurunotes.utils.Utils
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

open class EventSchedule(
    val id: Int,
    val name: String,
    val type: EventType,
    val startTime: LocalDateTime,
    val endTime: LocalDateTime,
    private val bannerUnitId: Int = 0,
    /** Id in the list of [navTarget] */
    val listId: Int = id
) {
    open val title: String = when (type) {
        EventType.Hatsune, EventType.Shiori, EventType.Seven -> type.description + ": " + name.replace("\\n", " ")
        EventType.Abyss -> type.description + ": " + name
        else -> type.description
    }

    val durationString: String
        get() {
            val pattern = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
            return startTime.format(pattern) + "  ~  " + endTime.format(pattern)
        }
    val durationStringForToday: String
        get() {
            val pattern = DateTimeFormatter.ofPattern(I18N.getString(R.string.simple_date_format))
            var string = ""
            if (endTime.isBefore(LocalDateTime.now()))
                return I18N.getString(R.string.today_ended)
            if (!startTime.isBefore(LocalDateTime.now()))
                string += startTime.format(pattern)
            string += " ~ "
            return string + endTime.format(pattern)
        }

    val colorResource: Int
        get() {
            return ResourceManager.get().getColor(color)
        }

    open val color: Int
        get() {
            return type.color
        }

    open val importance: Int
        get() {
            return type.value
        }

    open val group: ScheduleGroup
        get() {
            return type.group
        }

    /** The screen opened on click */
    val navTarget: Int
        get() = when (type) {
            EventType.SecretDungeon -> R.id.nav_secret_dungeon
            EventType.TDF -> R.id.nav_tdf
            EventType.Dome -> R.id.nav_dome
            else -> group.navTarget
        }

    /** Icons of the related characters */
    open val unitIconUrls: List<String>
        get() = if (bannerUnitId != 0) listOf(Statics.ICON_URL.format(Locale.US, bannerUnitId + 30)) else emptyList()

    val isAlwaysOpen: Boolean
        get() = endTime.year >= ALWAYS_OPEN_YEAR

    companion object {
        /** Always-open content ends in 2030 or later */
        const val ALWAYS_OPEN_YEAR = 2030
    }
}

class CampaignSchedule(
    id: Int,
    name: String,
    type: EventType,
    startTime: LocalDateTime,
    endTime: LocalDateTime,
    val category: Int,
    val campaignType: CampaignType,
    val value: Double,
    val systemId: Int
) : EventSchedule(id, name, type, startTime, endTime) {
    override val title: String by lazy {
        campaignType.description().format(Utils.roundIfNeed(if (campaignType.isCount) value else value / 1000.0))
    }
    override val color: Int by lazy {
        campaignType.shortColor()
    }
    override val importance: Int by lazy {
        campaignType.value
    }
    override val group: ScheduleGroup
        get() = campaignType.group
    val shortTitle: String = campaignType.shortDescription().format(Utils.roundIfNeed(value / 1000.0))
}

class GachaSchedule(
    id: Int,
    name: String,
    type: EventType,
    startTime: LocalDateTime,
    endTime: LocalDateTime,
    val description: String,
    val exchangeLineup: List<GachaExchangeLineup>,
    val prizegachaId: Int,
    val gachaBonusId: Int,
    val pickupUnits: List<GachaPickup> = emptyList()
) : EventSchedule(id, name, type, startTime, endTime) {
    override val title: String by lazy {
        "$name: $description"
    }
    val iconUrl: String by lazy {
        if (exchangeLineup.isNullOrEmpty()) {
            Statics.itemIconUrl(31000)
        } else {
            exchangeLineup[0].iconUrl
        }
    }

    /** 7xxxx and 11xxxx are not pickup gachas (guaranteed ★3 and so on) */
    override val group: ScheduleGroup
        get() = when (id / 10000) {
            7, 11 -> ScheduleGroup.Gacha
            else -> ScheduleGroup.PickUp
        }

    /** Icons of the pickup characters: gacha_pickup > gacha_exchange_lineup > default icon */
    override val unitIconUrls: List<String> by lazy {
        pickupUnits.map { Statics.ICON_URL.format(Locale.US, it.unitId + 30) }
            .ifEmpty { exchangeLineup.map { it.iconUrl } }
            .ifEmpty { listOf(iconUrl) }
    }
}

enum class EventType(var value: Int) {
    TDF(11),
    Dome(10),
    Abyss(9),
    SecretDungeon(8),
    Campaign(7),
    Hatsune(6),
    Shiori(6),
    Seven(6),
    ClanBattleTraining(3),
    ClanBattle(4),
    Tower(5),
    Gacha(0),
    PickUp(1);

    val description: String
        get() = when (this) {
            Campaign -> I18N.getString(R.string.campaign)
            Hatsune, Shiori, Seven -> I18N.getString(R.string.hatsune)
            ClanBattleTraining -> I18N.getString(R.string.clanBattleTraining)
            ClanBattle -> I18N.getString(R.string.clanBattle)
            Tower -> I18N.getString(R.string.tower)
            Gacha -> I18N.getString(R.string.gacha)
            PickUp -> I18N.getString(R.string.pick_up)
            SecretDungeon -> I18N.getString(R.string.secret_dungeon)
            Abyss -> I18N.getString(R.string.abyss)
            Dome -> I18N.getString(R.string.dome)
            TDF -> I18N.getString(R.string.tdf)
//            else -> I18N.getString(R.string.unknown)
        }

    val color: Int
        get() = when (this) {
            Campaign -> R.color.Sage
            Hatsune, Shiori, Seven -> R.color.Tangerine
            ClanBattleTraining -> R.color.Tiffany
            ClanBattle -> R.color.Peacock
            Tower -> R.color.Grape
            Gacha -> R.color.Flamingo
            PickUp -> R.color.Cornflower
            SecretDungeon -> R.color.Carolina
            Abyss -> R.color.Graphite
            Dome -> R.color.Reef
            TDF -> R.color.DarkGrape
//            else -> R.color.Graphite
        }

    val order: Int
        get() = when (this) {
            Campaign -> 1
            Hatsune, Shiori, Seven -> 0
            ClanBattleTraining -> 2
            ClanBattle -> 2
            Tower -> 2
            Gacha -> 6
            PickUp -> 6
            SecretDungeon -> 2
            Abyss -> 2
            Dome -> 3
            TDF -> 3
        }

    // The group of a campaign is decided by CampaignType
    val group: ScheduleGroup
        get() = when (this) {
            Campaign -> ScheduleGroup.Others
            Hatsune, Shiori, Seven -> ScheduleGroup.Event
            ClanBattleTraining, ClanBattle -> ScheduleGroup.ClanBattle
            Tower, TDF -> ScheduleGroup.TowerTdf
            Gacha -> ScheduleGroup.Gacha
            PickUp -> ScheduleGroup.PickUp
            SecretDungeon, Abyss, Dome -> ScheduleGroup.DomeAbyssSecret
        }

}