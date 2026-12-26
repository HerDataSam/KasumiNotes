package com.github.malitsplus.shizurunotes.data

import androidx.annotation.StringRes
import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.Statics

/***
 * Cells of the caravan board. The types were matched with the cells of the board of season 10 in the game
 * @param symbol shown as long as there is no picture
 * @param isBasic group in the legend, which has the order of the cells here
 */
enum class CaravanBlock(
    val type: Int, val symbol: String, val color: String, @StringRes val title: Int,
    @StringRes val description: Int? = null, val isBasic: Boolean = false
) {
    MILE(2, "⭐", "#8a6d00", R.string.content_block_mile, isBasic = true),
    TREASURE(7, "🎁", "#1565c0", R.string.content_block_treasure, isBasic = true),
    DISH(4, "🍳", "#b03a3a", R.string.caravan_dish_block, isBasic = true),
    SHOP(3, "🛒", "#2e7d4f", R.string.content_block_shop, R.string.caravan_shop_text, true),
    EVENT(6, "🎉", "#5d7f1a", R.string.caravan_event, R.string.caravan_event_text, true),
    BOOTS(14, "👢", "#c25e00", R.string.caravan_boots, R.string.caravan_boots_text, true),
    CAPSULE(11, "🔮", "#6a3fa0", R.string.caravan_capsule),
    GAME(5, "🎮", "#5d7f1a", R.string.caravan_game),
    TICKET(12, "🎫", "#b8487c", R.string.caravan_ticket, R.string.caravan_ticket_text),
    SHORTCUT(16, "🌀", "#6d3b2e", R.string.content_block_shortcut, R.string.caravan_shortcut_text),
    PARTY(15, "\uD83C\uDF7D\uFE0F", "#b8487c", R.string.caravan_party, R.string.caravan_party_text),
    START(1, "🏠", "#1a78a7", R.string.content_block_start),
    GOAL(13, "🚩", "#d9480f", R.string.caravan_checkpoint),
    UNKNOWN(0, "?", "#616161", R.string.caravan_unknown);

    /** 1 to 3, 0 = the cell has no rank */
    fun rank(referenceId: Int) = when (this) {
        MILE, SHOP, TREASURE -> referenceId % 10
        else -> 0
    }

    /** The checkpoint only has a base */
    fun iconUrl(referenceId: Int) = if (this == GOAL || this == UNKNOWN) "" else Statics.CARAVAN_CELL_ICON_URL.format(picture(referenceId))

    /** The first two boots have a plain base without a number */
    fun baseUrl(referenceId: Int) = if (this == UNKNOWN) "" else
        Statics.CARAVAN_CELL_BASE_URL.format(if (this == BOOTS && referenceId < 3) "$type" else picture(referenceId))

    private fun picture(referenceId: Int) = "%02d".format(type) + when (this) {
        MILE, SHOP, TREASURE, BOOTS -> "_$referenceId"
        else -> ""
    }

    companion object {
        fun of(type: Int) = values().find { it.type == type } ?: UNKNOWN
    }
}
