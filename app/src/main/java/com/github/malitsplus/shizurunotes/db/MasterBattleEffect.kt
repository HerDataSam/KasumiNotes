package com.github.malitsplus.shizurunotes.db

import android.graphics.Typeface
import android.text.SpannableString
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.text.style.RelativeSizeSpan
import android.text.style.StyleSpan
import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.common.ResourceManager
import com.github.malitsplus.shizurunotes.common.Statics
import com.github.malitsplus.shizurunotes.data.ContentRow
import com.github.malitsplus.shizurunotes.data.EffectAction
import com.github.malitsplus.shizurunotes.data.EffectText
import com.github.malitsplus.shizurunotes.data.Enemy
import com.github.malitsplus.shizurunotes.data.Skill
import com.github.malitsplus.shizurunotes.data.Format
import com.github.malitsplus.shizurunotes.data.taggedText

/***
 * Battle effects with their values. The effect tables only have words like (대), but extra_effect_data names the
 * hidden enemies that cast the effects, and their skills have the values
 */
class MasterBattleEffect {
    private val db = DBHelper.get()

    /***
     * @param effects effects with the values in the text
     * @param others descriptions of the values that are not in the text of the effects
     */
    class Result(val effects: List<BattleEffect>, val others: List<CharSequence>)

    /***
     * @param prefix table prefix of the hidden enemies
     * @param contentType content_type of extra_effect_data
     * @param targets wave group ids or quest ids, depending on the content
     * @param enemyIds hidden enemies when they are not in extra_effect_data
     */
    fun getEffects(
        table: String, questId: Int, prefix: String, contentType: Int, targets: List<Int>, enemyIds: List<Int> = emptyList()
    ): Result {
        val enemies = if (enemyIds.isNotEmpty()) db.getEnemies(prefix, enemyIds).map { it.enemy } else getEnemies(
            prefix, "content_type = $contentType AND target_value_1 IN (${targets.filter { it != 0 }.joinToString()})"
        )
        val skills = enemies.let { it + getSummons(prefix, it) }.flatMap { enemy -> enemy.usedSkills().flatMap { skill -> skill.actions.map { Triple(enemy, skill, it) } } }
        val actions = skills.associateBy { (_, skill, action) -> action.toEffect(skill) }
        val used = mutableSetOf<EffectAction>()
        val removed = REMOVED_DEFENCES[questId]?.let { value -> listOf(1020, 1040).map { detail ->
            EffectAction(EffectAction.BUFF, detail, 0, listOf(1.0, value) + List(5) { 0.0 }, 0, true)
        } }.orEmpty()
        val talentBonus = getTalentBonus(contentType, targets)
        val effects = db.getBattleEffects(table, questId).onEach {
            val text = EffectText(it.description.toString(), actions.keys.toList() + removed)
            used += text.usedActions
            val note = when {
                text.usedActions.any { action -> action in removed } -> R.string.effect_note_not_triggered
                text.usedActions.any { action -> action.isCurrentPercent } -> R.string.effect_note_stacking
                questId == UNUSED_TP_QUEST && it.name == UNUSED_TP_EFFECT -> R.string.effect_note_not_applied
                else -> null
            }
            it.description = SpannableStringBuilder(text.spannable()).apply {
                if (it.name.contains(TALENT_BONUS) && talentBonus != null)
                    append("\n").append(talentBonus, valueColor(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                if (note != null) append("\n").append(I18N.getString(note), RelativeSizeSpan(0.85f), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            }
        }
        val others = actions.filterKeys {
            it.type in DESCRIBED_TYPES && it !in used && effects.none { effect -> it.isWrittenIn(effect.description.toString()) }
        }.values
            .map { (enemy, skill, action) -> action.parameter.localizedDetail(skill.enemySkillLevel, enemy.property, null) }
        return Result(effects, others.distinct().map { taggedText(Format.grouped(it)) })
    }

    /** Enemies that the hidden enemies summon to cast effects later in the battle */
    private fun getSummons(prefix: String, enemies: List<Enemy>): List<Enemy> {
        val ids = enemies.flatMap { it.usedSkills() }.flatMap { it.actions }
            .filter { it.actionType == SUMMON }.map { it.actionDetail2 }.filter { it != 0 }.distinct()
        return if (ids.isEmpty()) emptyList() else db.getEnemies(prefix, ids).map { it.enemy }
    }

    /** Bonus for 4 and 5 characters of the talent, null = not replaced or not the same for all talents that have one */
    private fun getTalentBonus(contentType: Int, targets: List<Int>): String? {
        val columns = (1..5).joinToString { "o.formation_bonus_id_$it" }
        return db.getContentRecords(
            """
            SELECT DISTINCT b.talent_bonus_4, b.talent_bonus_5 FROM talent_formation_overwrite o
            JOIN talent_formation_bonus b ON b.formation_bonus_id IN ($columns)
            WHERE o.content_type = $contentType AND o.target_value_1 IN (${targets.filter { it != 0 }.joinToString()}) AND b.talent_bonus_5 > 0
            """
        ).singleOrNull()?.let {
            I18N.getString(R.string.effect_talent_bonus_s1_s2, it.int("talent_bonus_4") / 100, it.int("talent_bonus_5") / 100)
        }
    }

    /***
     * Bonuses of the featured characters in the boss battles of an event
     * @param table effect table with the unit_id and detail columns
     * @param battleColumn column of [table] with the battle id
     * @param battleDigits number of digits in the battle id after the event id
     */
    private fun getBonuses(table: String, battleColumn: String, battleDigits: Int, prefix: String, eventId: Int): List<ContentRow> {
        val divisor = "1" + "0".repeat(battleDigits)
        val records = db.getContentRecords(
            "SELECT e.unit_id, e.detail, u.unit_name FROM $table e JOIN unit_data u ON u.unit_id = e.unit_id " +
                    "WHERE e.$battleColumn / $divisor = $eventId ORDER BY e.id"
        )
        if (records.isEmpty()) return emptyList()
        // The wave group ids are 6xxxxx000 + n, where xxxxx is the event id
        val skills = getEnemies(prefix, "content_type IN (16, 57, 58) AND target_value_1 / 1000 = ${600000 + eventId}")
            .flatMap { it.usedSkills() }
        val groups = db.getContentRecords("SELECT unit_id, group_id FROM extra_effect_unit_group")
            .groupBy({ it.int("unit_id") }, { it.int("group_id") })
        return records.groupBy { it.int("unit_id") }.map { (unitId, effects) ->
            val actions = skills.flatMap { getUnitActions(it, unitId, groups[unitId].orEmpty()) }
            val lines = effects.map { it.text("detail").replace("\\n", "") }.distinct().map { EffectText(it, actions, true) }
            ContentRow(
                effects.first().text("unit_name"), lines.joinSpannable(), Statics.ICON_URL.format(unitId + 30)
            )
        }
    }

    fun getHatsuneBonuses(eventId: Int) = getBonuses("hatsune_boss_extra_effect", "boss_id", 2, "hatsune", eventId)

    fun getSevenBonuses(eventId: Int) = getBonuses("seven_boss_extra_effect", "quest_id", 3, "seven", eventId)

    /** A condition applies to the actions after it, up to the next condition */
    private fun getUnitActions(skill: Skill, unitId: Int, groups: List<Int>): List<EffectAction> {
        var isActive = false
        return skill.actions.mapNotNull { action ->
            when (action.actionType) {
                UNIT_CONDITION -> isActive = action.actionValue3.toInt() == unitId
                GROUP_CONDITION -> isActive = listOf(action.actionDetail1, action.actionDetail2, action.actionDetail3).any { it in groups }
                else -> if (isActive) return@mapNotNull action.toEffect(skill)
            }
            null
        }
    }

    private fun getEnemies(prefix: String, condition: String): List<Enemy> {
        val ids = db.getContentRecords("SELECT * FROM extra_effect_data WHERE $condition")
            .flatMap { record -> (1..5).map { record.int("enemy_id_$it") } }.filter { it != 0 }.distinct()
        return if (ids.isEmpty()) emptyList() else db.getEnemies(prefix, ids).map { it.enemy }
    }

    /** Skills with level 0 are not used in this battle */
    private fun Enemy.usedSkills() = skills.filter { it.enemySkillLevel > 0 }

    private fun Skill.Action.toEffect(skill: Skill) = EffectAction(
        actionType, actionDetail1, actionDetail2,
        listOf(actionValue1, actionValue2, actionValue3, actionValue4, actionValue5, actionValue6, actionValue7),
        skill.enemySkillLevel, targetAssignment == OWN_SIDE
    )

    private fun EffectText.spannable(): SpannableString = listOf(this).joinSpannable()

    private fun List<EffectText>.joinSpannable(): SpannableString {
        val result = SpannableString(joinToString("\n") { it.text })
        var start = 0
        forEach { line ->
            line.valueRanges.forEach {
                result.setSpan(valueColor(), start + it.first, start + it.last + 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                result.setSpan(StyleSpan(Typeface.BOLD), start + it.first, start + it.last + 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            }
            start += line.text.length + 1
        }
        return result
    }

    private fun valueColor() = ForegroundColorSpan(ResourceManager.get().getColor(R.color.red_200))

    private companion object {
        /** target_assignment of actions on the side of the hidden enemy */
        const val OWN_SIDE = 2
        const val UNIT_CONDITION = 28
        const val GROUP_CONDITION = 108
        const val SUMMON = 15
        const val TALENT_BONUS = "속성 보너스"

        /** The skills of these bosses that raise the defence are empty in the database, but the levels are the values */
        val REMOVED_DEFENCES = listOf(74003402, 74003403, 74003502).associateWith { 50.0 } +
                listOf(74003404, 74003405, 74003503, 74003504, 74003505).associateWith { 100.0 }

        /** Only in the text, no skill does it */
        const val UNUSED_TP_QUEST = 92407210
        const val UNUSED_TP_EFFECT = "TP 회복"

        // ponytail: the other types have a wrong description
        val DESCRIBED_TYPES = listOf(
            EffectAction.SPEED, EffectAction.BUFF, EffectAction.TP, EffectAction.REGENERATION, EffectAction.HEAL_DOWN,
            EffectAction.DAMAGE_CUT
        )
    }
}
