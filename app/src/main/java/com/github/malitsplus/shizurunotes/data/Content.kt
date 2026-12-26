package com.github.malitsplus.shizurunotes.data

import com.github.malitsplus.shizurunotes.ui.base.ViewType
import java.util.Locale

/***
 * Pages of the new content. All except those in the menu need an id
 */
enum class ContentPage {
    TALENT_QUEST, TALENT_QUEST_AREA, TALENT_QUEST_DETAIL,
    ABYSS, ABYSS_SCHEDULE, ABYSS_BOSS, ABYSS_QUEST, ABYSS_SCORE,
    DOME, DOME_SCHEDULE, DOME_QUEST, DOME_MISSION,
    MEMORIAL, MEMORIAL_FLOOR, NEMESIS_AREA, NEMESIS_QUEST,
    TDF, TDF_SCHEDULE, TDF_QUEST, TDF_PHASE,
    TRAVEL, TRAVEL_QUEST, TRAVEL_COST,
    COLOSSEUM_SCHEDULE, COLOSSEUM_QUEST, COLOSSEUM_MISSION,
    PRINCESS_KNIGHT, KNIGHT_RANK, TALENT_LEVEL, TALENT_SKILL, TEAM_SKILL, ROLE_MASTERY,
    CARAVAN, CARAVAN_SEASON, CARAVAN_BOARD, CARAVAN_SHOP, CARAVAN_BONUS, CARAVAN_TREASURE, CARAVAN_DISH, CARAVAN_BUDDY
}

class ContentLink(
    val page: ContentPage,
    val id: Int,
    val title: String
)

/***
 * @param iconRes small bundled icon, 0 = none
 * @param iconLabel read aloud instead of iconRes
 * @param link null = not clickable
 */
class ContentRow(
    val title: String,
    val subtitle: String = "",
    val iconUrl: String? = null,
    val link: ContentLink? = null,
    val iconRes: Int = 0,
    val iconLabel: String = "",
    val state: ScheduleState? = null
)

/***
 * @param map shows the node map when not null, ignoring rows
 */
class Content(
    val rows: List<ViewType<*>> = emptyList(),
    val map: NodeMap? = null
)

/***
 * @param links ids of the connected nodes
 * @param description shown after tapping the node
 */
class MapNode(
    val id: Int,
    val x: Int,
    val y: Int,
    val label: String,
    val color: Int,
    val links: List<Int>,
    val title: String,
    val description: String
)

/***
 * @param nodes the first node is the start position
 */
class NodeMap(
    val nodes: List<MapNode>,
    val cellWidthDp: Int,
    val cellHeightDp: Int
)

object PrincessKnight {
    private const val TP_CHARGE = 14

    /***
     * Values of talent_skill_enhance_data and team_skill_enhance_data
     * 100–103 are whole percents in these two tables, but 1/10000 in role mastery, see [RoleMastery.format]
     */
    fun format(parameterType: Int, value: Int): String = when (parameterType) {
        TP_CHARGE -> "+$value"
        in 100..103 -> "+$value%"
        else -> "+%.2f".format(Locale.US, value / 100.0).trimEnd('0').removeSuffix(".") + "%"
    }
}

/***
 * Merges consecutive counts with the same value
 * @param values count to value, sorted by count
 */
fun mergeRanges(values: List<Pair<Int, Int>>): List<Pair<IntRange, Int>> =
    values.fold(emptyList()) { merged, (count, value) ->
        val last = merged.lastOrNull()
        if (last != null && last.second == value && last.first.last + 1 == count)
            merged.dropLast(1) + (last.first.first..count to value)
        else
            merged + (count..count to value)
    }
