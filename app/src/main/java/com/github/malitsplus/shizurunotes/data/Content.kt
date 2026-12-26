package com.github.malitsplus.shizurunotes.data

import androidx.annotation.StringRes
import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.ui.base.ViewType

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
    CARAVAN, CARAVAN_SEASON, CARAVAN_BOARD, CARAVAN_SHOP, CARAVAN_BONUS, CARAVAN_TREASURE, CARAVAN_DISH, CARAVAN_BUDDY,
    CLAN_BATTLE, CLAN_BATTLE_PERIOD,
    TOWER, TOWER_AREA,
    QUEST, EXPLORATION, QUEST_AREA,
    SPECIAL_EVENT,
    DUNGEON, SECRET_DUNGEON, SECRET_DUNGEON_SCHEDULE,
    LABYRINTH_GUIDE, LABYRINTH_GUILD, LABYRINTH_QUEST, LABYRINTH_EVENT, LABYRINTH_SIGN
}

class ContentLink(
    val page: ContentPage,
    val id: Int,
    val title: String
)

/***
 * Several lists in the same place, one is shown at a time
 */
class Tabs(
    val labels: List<String>,
    val rows: List<List<ViewType<*>>>
) {
    var selected = 0
}

/***
 * @param title shown above the enemies, can be empty
 */
class EnemyWave(
    val title: String,
    val waveGroup: WaveGroup
)

/***
 * @param iconRes small bundled icon, 0 = none
 * @param iconLabel read aloud instead of iconRes
 * @param link null = not clickable
 * @param badge short text on the icon, such as the level
 */
class ContentRow(
    val title: CharSequence,
    val subtitle: CharSequence = "",
    val iconUrl: String? = null,
    val link: ContentLink? = null,
    val iconRes: Int = 0,
    val iconLabel: String = "",
    val state: ScheduleState? = null,
    val badge: String = ""
)

/***
 * Rows below a title that can be folded
 */
class Section(
    val title: String,
    var isExpanded: Boolean,
    val rows: List<ViewType<*>>
)

/***
 * @param map shows the node map when not null, ignoring rows
 * @param filters names and rows to choose from instead of rows
 */
class Content(
    val rows: List<ViewType<*>> = emptyList(),
    val map: NodeMap? = null,
    val filters: List<Pair<String, List<ViewType<*>>>> = emptyList()
)

/***
 * @param links ids of the connected nodes
 * @param description shown after tapping the node
 * @param iconUrl the label is shown as long as there is no icon
 * @param baseUrl background of the icon of square nodes, which can also be used without an icon
 * @param caption small text at the bottom edge, can change together with state
 * @param rank 1 to 3 for the border of square nodes, 0 = no rank
 * @param shortcut id of the node a shortcut leads to, 0 = none
 * @param stepper values to compare, shown after tapping the node
 */
class MapNode(
    val id: Int,
    val x: Int,
    val y: Int,
    val label: String,
    val color: Int,
    val links: List<Int>,
    val title: String,
    val description: String = "",
    var caption: String = "",
    val iconUrl: String = "",
    val baseUrl: String = "",
    var state: NodeState = NodeState.DONE,
    val rank: Int = 0,
    val shortcut: Int = 0,
    val stepper: Stepper? = null
)

/** Progress in a skill tree */
enum class NodeState(@StringRes val text: Int) {
    DONE(R.string.node_done), IN_PROGRESS(R.string.node_in_progress), OPEN(R.string.node_open), LOCKED(R.string.node_locked)
}

/***
 * @param nodes the first node is the start position
 * @param legend meaning of the nodes in named groups
 * @param isRound round nodes with the icon or the label inside and the caption at the bottom edge
 * @param isHexagon hexagons instead of circles for round nodes
 */
class NodeMap(
    val nodes: List<MapNode>,
    val cellWidthDp: Int,
    val cellHeightDp: Int,
    val isRound: Boolean = false,
    val isHexagon: Boolean = false,
    val legend: List<Pair<String, List<MapNode>>> = emptyList()
)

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
