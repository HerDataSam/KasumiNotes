package com.github.malitsplus.shizurunotes.ui.quest

import com.github.malitsplus.shizurunotes.R

/** Exploration (mana, experience), shrine and temple */
class ExplorationFragment : QuestAreaFragment() {
    override val titleId = R.string.title_exploration
    override val isExploration = true
    override val dropQuestAction = R.id.action_nav_exploration_to_nav_drop_quest
}
