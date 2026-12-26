package com.github.malitsplus.shizurunotes.data

import androidx.annotation.ColorRes
import androidx.annotation.IdRes
import androidx.annotation.StringRes
import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N

/***
 * Schedule groups, declared in display order
 * @param navTarget the matching detail screen, or the information tab when there is none yet (TODO P4)
 */
enum class ScheduleGroup(
    @StringRes val labelId: Int,
    @ColorRes val color: Int,
    @IdRes val navTarget: Int
) {
    Gacha(R.string.schedule_group_gacha, R.color.Flamingo, R.id.nav_gacha_list),
    PickUp(R.string.schedule_group_pick_up, R.color.Cornflower, R.id.nav_gacha_list),
    ClanBattle(R.string.schedule_group_clan_battle, R.color.Peacock, R.id.nav_clan_battle),
    QuestDrop(R.string.schedule_group_quest_drop, R.color.LightSkyBlue, R.id.nav_information),
    MasterCoin(R.string.schedule_group_master_coin, R.color.SweetPink, R.id.nav_information),
    Event(R.string.schedule_group_event, R.color.Tangerine, R.id.nav_hatsune_stage),
    TowerTdf(R.string.schedule_group_tower_tdf, R.color.Grape, R.id.nav_tower_area),
    Mana(R.string.schedule_group_mana, R.color.ModerateGreen, R.id.nav_information),
    ShrineTemple(R.string.schedule_group_shrine_temple, R.color.CottonCandy, R.id.nav_exploration),
    DomeAbyssSecret(R.string.schedule_group_dome_abyss_secret, R.color.Reef, R.id.nav_information),
    Others(R.string.schedule_group_others, R.color.Sage, R.id.nav_information);

    val label: String
        get() = I18N.getString(labelId)

    val order: Int
        get() = ordinal
}
