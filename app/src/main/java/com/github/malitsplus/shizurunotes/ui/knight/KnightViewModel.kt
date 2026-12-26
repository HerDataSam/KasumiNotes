package com.github.malitsplus.shizurunotes.ui.knight

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.data.KnightLevel
import com.github.malitsplus.shizurunotes.data.MasteryRole
import com.github.malitsplus.shizurunotes.data.SkillTree
import com.github.malitsplus.shizurunotes.db.MasterKnight
import com.github.malitsplus.shizurunotes.user.UserSettings
import kotlin.concurrent.thread

enum class KnightPage(val title: Int) {
    TALENT_LEVEL(R.string.content_talent_level),
    TALENT_SKILL(R.string.content_talent_skill),
    MASTER_SKILL(R.string.content_master_skill),
    ROLE_MASTERY(R.string.content_role_mastery)
}

/***
 * Shared by the four tabs
 */
class KnightViewModel : ViewModel() {
    val levels = MutableLiveData<List<KnightLevel>>()
    val talentSkills = MutableLiveData<SkillTree>()
    val masterSkills = MutableLiveData<SkillTree>()
    val roles = MutableLiveData<List<MasteryRole>>()
    var effectNames = emptyMap<Int, String>()
        private set

    init {
        thread {
            val master = MasterKnight()
            effectNames = MasterKnight.effectNames()
            levels.postValue(master.getLevels())
            roles.postValue(master.getRoles())
            masterSkills.postValue(master.getMasterSkills())
            talentSkills.postValue(master.getTalentSkills())
        }
    }

    companion object {
        /*** The chosen levels are only remembered for this screen and are not part of the character data */
        fun getSelected(key: String, default: Int) = UserSettings.get().preference.getInt(key, default)

        fun setSelected(key: String, value: Int) = UserSettings.get().preference.edit().putInt(key, value).apply()
    }
}
