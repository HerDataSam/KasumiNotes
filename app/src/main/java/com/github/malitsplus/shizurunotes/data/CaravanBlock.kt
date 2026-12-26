package com.github.malitsplus.shizurunotes.data

import androidx.annotation.StringRes
import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.Statics

/***
 * Cells of the caravan board. The types were matched with the cells of the board of season 10 in the game
 * @param symbol shown as long as there is no picture
 */
enum class CaravanBlock(val type: Int, val symbol: String, val color: String, @StringRes val title: Int, @StringRes val description: Int? = null) {
    START(1, "🏠", "#1a78a7", R.string.content_block_start),
    MILE(2, "⭐", "#8a6d00", R.string.content_block_mile),
    SHOP(3, "🛒", "#2e7d4f", R.string.content_block_shop, R.string.caravan_shop_text),
    TREASURE(7, "🎁", "#1565c0", R.string.content_block_treasure),
    DISH(4, "🍳", "#b03a3a", R.string.content_dish, R.string.caravan_dish_text),
    CAPSULE(11, "🔮", "#6a3fa0", R.string.caravan_capsule, R.string.caravan_capsule_text),
    TICKET(12, "🎫", "#b8487c", R.string.caravan_ticket, R.string.caravan_ticket_text),
    GAME(5, "🎮", "#5d7f1a", R.string.caravan_game, R.string.caravan_game_text),
    EVENT(6, "🎉", "#5d7f1a", R.string.caravan_event),
    BOOTS(14, "👢", "#c25e00", R.string.caravan_boots),
    SHORTCUT(16, "🌀", "#6d3b2e", R.string.content_block_shortcut, R.string.caravan_shortcut_text),
    GOAL(13, "🚩", "#d9480f", R.string.caravan_checkpoint),
    UNKNOWN(15, "\uD83C\uDF7D\uFE0F", "#b8487c", R.string.caravan_unknown, R.string.caravan_unknown_text);

    /** 1 to 3, 0 = the cell has no rank */
    fun rank(referenceId: Int) = when (this) {
        MILE, SHOP, TREASURE -> referenceId % 10
        else -> 0
    }

    /** The checkpoint only has a base */
    fun iconUrl(referenceId: Int) = if (this == GOAL) "" else Statics.CARAVAN_CELL_ICON_URL.format(picture(referenceId))

    /** The first two boots have a plain base without a number */
    fun baseUrl(referenceId: Int) =
        Statics.CARAVAN_CELL_BASE_URL.format(if (this == BOOTS && referenceId < 3) "$type" else picture(referenceId))

    private fun picture(referenceId: Int) = "%02d".format(type) + when (this) {
        MILE, SHOP, TREASURE, BOOTS -> "_$referenceId"
        else -> ""
    }

    companion object {
        fun of(type: Int) = values().find { it.type == type } ?: UNKNOWN
    }
}
