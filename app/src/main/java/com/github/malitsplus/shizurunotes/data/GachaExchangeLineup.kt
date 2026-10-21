package com.github.malitsplus.shizurunotes.data

import com.github.malitsplus.shizurunotes.common.Statics
import com.github.malitsplus.shizurunotes.db.Column
import java.util.Locale

class GachaExchangeLineup(
    val id: Int,
    @Column("exchange_id") val exchangeId: Int,
    @Column("unit_id") val unitId: Int,
    val rarity: Int = 0,
    @Column("gacha_bonus_id") val gachaBonusId: Int
) {
    val iconUrl = String.format(Locale.US, Statics.ICON_URL, unitId + 30)
}
