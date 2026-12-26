package com.github.malitsplus.shizurunotes.ui.knight

import com.github.malitsplus.shizurunotes.data.Format
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.data.KnightLevel
import com.github.malitsplus.shizurunotes.data.KnightRank
import com.github.malitsplus.shizurunotes.data.MasteryRole
import com.github.malitsplus.shizurunotes.data.MasterySlot
import com.github.malitsplus.shizurunotes.data.PrincessKnight
import com.github.malitsplus.shizurunotes.data.SkillEffect
import com.github.malitsplus.shizurunotes.data.SkillTree
import com.github.malitsplus.shizurunotes.db.MasterKnight
import com.github.malitsplus.shizurunotes.ui.base.StatRow
import com.github.malitsplus.shizurunotes.user.UserSettings
import kotlin.concurrent.thread

enum class KnightPage(val title: Int) {
    DETAIL(R.string.knight_detail),
    TALENT_LEVEL(R.string.content_talent_level),
    TALENT_SKILL(R.string.content_talent_skill),
    MASTER_SKILL(R.string.content_master_skill),
    ROLE_MASTERY(R.string.content_role_mastery)
}

/***
 * Shared by the tabs. The progress is kept in the preferences, apart from the data of the characters
 */
class KnightViewModel : ViewModel() {
    val levels = MutableLiveData<List<KnightLevel>>()
    val talentSkills = MutableLiveData<SkillTree>()
    val masterSkills = MutableLiveData<SkillTree>()
    val roles = MutableLiveData<List<MasteryRole>>()
    var rank = KnightRank(emptyMap(), emptyList())
        private set
    val isLoaded = MutableLiveData<Boolean>()

    /** Called after each change of the saved progress */
    val progressChange = MutableLiveData<Unit>()

    /** Levels by key that are not saved yet, null = not editing */
    var editedLevels: MutableMap<String, Int>? = null
    private val skillLevels = mutableMapOf<Boolean, Map<Int, Int>>()
    var effectNames = emptyMap<Int, String>()
        private set

    init {
        thread {
            val master = MasterKnight()
            effectNames = MasterKnight.effectNames()
            rank = master.getRank()
            levels.postValue(master.getLevels())
            roles.postValue(master.getRoles())
            masterSkills.postValue(master.getMasterSkills())
            talentSkills.postValue(master.getTalentSkills())
            isLoaded.postValue(true)
        }
    }

    /***
     * Points from role mastery, which only the server knows. They follow from the rank in the game, null = not entered
     */
    val masteryPoints: Long?
        get() = UserSettings.get().preference.run { if (contains(MASTERY_POINTS)) getLong(MASTERY_POINTS, 0) else null }

    /** The role mastery was changed after entering the rank */
    val isMasteryChanged: Boolean
        get() = masteryPoints != null && UserSettings.get().preference.getString(MASTERY_STATE, null) != masteryState()

    /** @return false when the rank is lower than the saved progress alone gives */
    fun saveGameRank(gameRank: Int, progress: Double): Boolean {
        val points = rank.points(gameRank, progress) - rankSources(false).sumOf { it.second }
        if (points < 0) return false
        UserSettings.get().preference.edit().putLong(MASTERY_POINTS, points).putString(MASTERY_STATE, masteryState()).apply()
        progressChange.value = Unit
        return true
    }

    fun clearGameRank() {
        UserSettings.get().preference.edit().remove(MASTERY_POINTS).remove(MASTERY_STATE).apply()
        progressChange.value = Unit
    }

    private fun masteryState() = roles.value.orEmpty().flatMap { it.slots }.joinToString(",") { "${mastery(it)}" }

    /** Index of the chosen step, the highest one by default */
    fun mastery(slot: MasterySlot) = getSelected(MASTERY + slot.id, slot.steps.lastIndex).coerceIn(slot.steps.indices)

    fun saveMastery(slot: MasterySlot, index: Int) {
        setSelected(MASTERY + slot.id, index)
        progressChange.value = Unit
    }

    /***
     * Title, saved and maximum points for the knight rank
     * @param isEdited includes levels that are not saved yet
     */
    fun rankSources(isEdited: Boolean = true): List<Triple<Int, Long, Long>> {
        val levels = levels.value.orEmpty()
        val talents = Triple(
            R.string.content_talent_level,
            levels.sumOf { rank.points(it.itemId, it.costs.total(editedLevels?.get(it.key)?.takeIf { isEdited } ?: level(it))) },
            levels.sumOf { rank.points(it.itemId, it.costs.total(it.costs.max)) }
        )
        return listOf(talents) + listOf(false, true).mapNotNull { isMaster ->
            val tree = tree(isMaster).value ?: return@mapNotNull null
            Triple(
                if (isMaster) R.string.content_master_skill else R.string.content_talent_skill,
                rank.points(tree.reachedSteps(progress(isMaster))), rank.points(tree.reachedSteps(tree.maxLevels))
            )
        }
    }

    fun level(level: KnightLevel) = getSelected(level.key, level.costs.max).coerceIn(level.costs.min, level.costs.max)

    fun saveLevels() {
        editedLevels?.forEach { (key, value) -> setSelected(key, value) }
        editedLevels = null
        progressChange.value = Unit
    }

    fun tree(isMaster: Boolean) = if (isMaster) masterSkills else talentSkills

    /** Node id to level. Everything is at the maximum until the user saves something */
    fun progress(isMaster: Boolean): Map<Int, Int> = skillLevels.getOrPut(isMaster) {
        val tree = tree(isMaster).value ?: return emptyMap()
        UserSettings.get().preference.getString(progressKey(isMaster), null)?.let { tree.load(it) } ?: tree.maxLevels
    }

    fun saveProgress(isMaster: Boolean, levels: Map<Int, Int>) {
        val tree = tree(isMaster).value ?: return
        skillLevels[isMaster] = levels
        UserSettings.get().preference.edit().putString(progressKey(isMaster), tree.save(levels)).apply()
        progressChange.value = Unit
    }

    /** @param max shows the maximum next to the values when not null */
    fun statRows(effects: List<SkillEffect>, talentId: Int, max: List<SkillEffect>? = null): List<StatRow> {
        val values = PrincessKnight.forTalent(effects, talentId)
        val maxValues = max?.let { PrincessKnight.forTalent(it, talentId) }
        val icons = masterSkills.value?.iconUrls.orEmpty() + talentSkills.value?.iconUrls.orEmpty()
        return (maxValues ?: values).keys.map { type ->
            StatRow(
                effectNames[type].orEmpty(), format(type, values[type] ?: 0), maxValues?.get(type)?.let { "/ " + format(type, it) }.orEmpty(), icons[type]
            )
        }
    }

    private fun format(type: Int, value: Int) = PrincessKnight.format(type, value).removePrefix("+")

    private fun progressKey(isMaster: Boolean) = if (isMaster) "knightMasterSkills" else "knightTalentSkills"

    companion object {
        private const val MASTERY = "knightMastery"
        private const val MASTERY_POINTS = "knightRankMasteryPoints"
        private const val MASTERY_STATE = "knightRankMasteryState"

        fun getSelected(key: String, default: Int) = UserSettings.get().preference.getInt(key, default)

        fun setSelected(key: String, value: Int) = UserSettings.get().preference.edit().putInt(key, value).apply()
    }
}

fun number(value: Long): String = Format.number(value)
