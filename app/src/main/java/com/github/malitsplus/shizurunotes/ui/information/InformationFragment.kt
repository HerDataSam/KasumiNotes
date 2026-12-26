package com.github.malitsplus.shizurunotes.ui.information

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.ui.menu.MenuEntry
import com.github.malitsplus.shizurunotes.ui.menu.MenuGridFragment

class InformationFragment : MenuGridFragment() {

    override val titleId = R.string.title_information

    override val sections = listOf(
        R.string.section_story_quest to listOf(
            MenuEntry(R.string.title_quest, R.drawable.mic_map, R.id.action_nav_information_to_nav_quest_area),
            MenuEntry(R.string.title_hatsune, R.drawable.mic_gift, R.id.action_nav_information_to_nav_hatsune_stage),
            MenuEntry(R.string.title_exploration, R.drawable.mic_star_filled, R.id.action_nav_information_to_nav_exploration),
            MenuEntry(R.string.title_dungeon, R.drawable.mic_dungeon, R.id.action_nav_information_to_nav_dungeon),
            MenuEntry(R.string.secret_dungeon, R.drawable.mic_sekai, R.id.action_nav_information_to_nav_secret_dungeon)
        ),
        R.string.section_battle to listOf(
            MenuEntry(R.string.title_clan_battle, R.drawable.mic_defend, R.id.action_nav_information_to_nav_clan_battle),
            MenuEntry(R.string.title_tower, R.drawable.mic_tower, R.id.action_nav_information_to_nav_tower_area),
            MenuEntry(R.string.title_special_event, R.drawable.mic_battle, R.id.action_nav_information_to_nav_special_event)
        ),
        R.string.section_dictionary to listOf(
            MenuEntry(R.string.title_srt_panel, R.drawable.mic_panels, R.id.action_nav_information_to_nav_srt_list),
            MenuEntry(R.string.title_skill_search, R.drawable.mic_analyze, R.id.action_nav_information_to_nav_skill_search_list)
        )
    )
}
