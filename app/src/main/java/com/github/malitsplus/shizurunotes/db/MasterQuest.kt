package com.github.malitsplus.shizurunotes.db

import com.github.malitsplus.shizurunotes.data.Quest
import com.github.malitsplus.shizurunotes.data.QuestArea

class MasterQuest {
    val quest: MutableList<Quest>
        get() {
            return DBHelper.get().getQuests()?.toMutableList() ?: mutableListOf()
        }

    val questArea: MutableList<QuestArea>
        get() {
            return DBHelper.get().getQuestAreas()?.toMutableList() ?: mutableListOf()
        }
}
