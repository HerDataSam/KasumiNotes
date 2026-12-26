package com.github.malitsplus.shizurunotes.ui.menu

import com.github.malitsplus.shizurunotes.R

class MenuFragment : MenuGridFragment() {

    override val titleId = R.string.title_menu

    override val sections = listOf(
        R.string.section_my_data to listOf(
            MenuEntry(R.string.title_my_chara, R.drawable.mic_chara, R.id.action_nav_menu_to_nav_my_chara),
            MenuEntry(R.string.title_my_chara_target_setting, R.drawable.mic_chara_target, R.id.action_nav_menu_to_nav_my_chara_target),
            MenuEntry(R.string.title_rank_comparison, R.drawable.mic_swap_horiz, R.id.action_nav_menu_to_nav_rank_compare),
            MenuEntry(R.string.title_equipment_calculator, R.drawable.mic_sword, R.id.action_nav_menu_to_nav_equipment_all)
        ),
        R.string.section_schedule to listOf(
            MenuEntry(R.string.title_calendar, R.drawable.mic_calendar, R.id.action_nav_menu_to_nav_calendar),
            MenuEntry(R.string.title_gacha_list, R.drawable.mic_hiring, R.id.action_nav_menu_to_nav_gacha_list)
        ),
        R.string.section_dictionary to listOf(
            MenuEntry(R.string.title_srt_panel, R.drawable.mic_panels, R.id.action_nav_menu_to_nav_srt_list),
            MenuEntry(R.string.title_special_event, R.drawable.mic_battle, R.id.action_nav_menu_to_nav_special_event),
            MenuEntry(R.string.title_skill_search, R.drawable.mic_analyze, R.id.action_nav_menu_to_nav_skill_search_list)
        ),
        R.string.section_app to listOf(
            MenuEntry(R.string.title_setting, R.drawable.mic_setting, R.id.action_nav_menu_to_nav_setting_container)
        )
    )
}
