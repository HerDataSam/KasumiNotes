package com.github.malitsplus.shizurunotes.db

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.EventType
import com.github.malitsplus.shizurunotes.data.Picture
import com.github.malitsplus.shizurunotes.data.RewardData
import com.github.malitsplus.shizurunotes.data.RewardTotal
import com.github.malitsplus.shizurunotes.data.shortNumber
import java.time.LocalDateTime

/***
 * Adds up what everyone can get once: first clears, missions and scores. Drops, rankings and lotteries are not included
 */
class MasterReward {
    private val db = DBHelper.get()

    /** The points are the same for all difficulties, each step can be reached once */
    fun labyrinth() = total(
        R.string.reward_total_note_labyrinth,
        R.string.reward_source_score to query("SELECT reward_type, reward_id, reward_num FROM labyrinth_point_reward").map(::single),
        R.string.reward_source_mission to missions("labyrinth_mission", "labyrinth_mission_reward", "1")
    )

    /** The outpost quests have no clear reward in the current data */
    fun abyss(abyssId: Int) = total(
        R.string.reward_total_note_score,
        R.string.reward_source_quest to
                wide("SELECT r.* FROM abyss_quest_data d JOIN abyss_clear_reward r ON r.clear_reward_group_id = d.clear_reward_group WHERE d.abyss_id = $abyssId") +
                wide("SELECT r.* FROM abyss_boss_data d JOIN abyss_clear_reward r ON r.clear_reward_group_id = d.clear_reward_group WHERE d.abyss_id = $abyssId"),
        R.string.reward_source_score to wide("SELECT * FROM abyss_score_reward WHERE abyss_id = $abyssId")
    )

    fun dome(scheduleId: Int) = total(
        R.string.reward_total_note_mission,
        R.string.reward_source_quest to
                wide("SELECT r.* FROM dome_quest_data d JOIN dome_quest_reward r ON r.quest_id = d.quest_id WHERE d.schedule_id = $scheduleId"),
        R.string.reward_source_mission to missions("dome_mission_data", "dome_mission_reward_data", "m.schedule_id = $scheduleId")
    )

    /** The quests of the past format only give points for the missions */
    fun colosseum(scheduleId: Int) = total(
        R.string.reward_total_note_only_mission,
        R.string.reward_source_mission to missions("colosseum_mission_data", "colosseum_mission_reward_data", "m.schedule_id = $scheduleId")
    )

    /** @param questCondition selects the quests of the schedule */
    fun tdf(scheduleId: Int, questCondition: String) = total(
        R.string.reward_total_note_phase,
        R.string.reward_source_quest to
                query("SELECT r.*, q.difficulty FROM tdf_quest_data q JOIN quest_reward_data r ON r.reward_group_id = q.reward_group_id WHERE $questCondition")
                    .flatMap { quest -> List(if (quest.int("difficulty") < 0) TREASURE_QUESTS else 1) { quest } }
                    .flatMap { wide(it, "reward_num_") },
        R.string.content_phase_reward to wide("SELECT * FROM tdf_phase_data WHERE schedule_id = $scheduleId")
    )

    fun talentQuest(areaId: Int) = total(
        R.string.reward_total_note_quest,
        R.string.reward_source_quest to query("SELECT clear_reward_group FROM talent_quest_data WHERE area_id = $areaId").map { it.int("clear_reward_group") }
            .groupBy { talentQuestTable(it) }.flatMap { (table, groups) ->
                wide("SELECT * FROM $table WHERE reward_group_id IN (${groups.joinToString()})")
            }
    )

    fun nemesis(nemesisId: Int) = total(
        R.string.reward_total_note_quest,
        R.string.reward_source_quest to wide(
            "SELECT r.* FROM mirage_nemesis_quest q JOIN mirage_clear_reward r ON r.clear_reward_group_id = q.clear_reward_group_id WHERE q.nemesis_id = $nemesisId"
        )
    )

    /** @param isRerun titles can only be won once, so they are left out */
    fun event(type: EventType, eventId: Int, start: LocalDateTime, end: LocalDateTime, isRerun: Boolean): RewardTotal? = when (type) {
        EventType.Hatsune -> total(
            R.string.reward_total_note_mission,
            R.string.reward_source_quest to eventQuests("hatsune", eventId),
            R.string.reward_source_mission to
                    listOf("stationary", "special").flatMap {
                        missions("hatsune_${it}_mission_data", "hatsune_mission_reward_data", "m.event_id = $eventId")
                    } +
                    (if (isRerun) emptyList() else missions("hatsune_emblem_mission", "hatsune_emblem_mission_reward", "m.event_id = $eventId")) +
                    daily(missionRecords("hatsune_daily_mission_data", "hatsune_mission_reward_data", "m.event_id = $eventId"), start, end).map(::single)
        )

        EventType.Shiori -> total(
            R.string.reward_total_note_mission,
            R.string.reward_source_quest to eventQuests("shiori", eventId),
            R.string.reward_source_mission to missions("shiori_stationary_mission_data", "shiori_mission_reward_data", "m.event_id = $eventId")
        )

        EventType.Seven -> total(
            R.string.reward_total_note_mission,
            R.string.reward_source_quest to listOf(
                "seven_quest_data" to "first_clear_reward_group_id", "seven_quest_data" to "rank_clear_reward_group_id",
                "seven_boss_data" to "first_clear_reward_group_id"
            ).flatMap { (table, column) ->
                wide("SELECT r.* FROM $table q JOIN seven_clear_reward r ON r.clear_reward_group_id = q.$column WHERE q.event_id = $eventId", "reward_count_")
            },
            R.string.reward_source_mission to query(
                "SELECT m.* FROM seven_common_mission_data m JOIN seven_schedule s ON s.mission_group_id = m.mission_group_id WHERE s.event_id = $eventId"
            ).partition { it.int("mission_type") == SEVEN_DAILY }.let { (daily, once) ->
                daily(daily, start, end).flatMap { wide(it, "reward_num_") } + once.flatMap { wide(it, "reward_num_") }
            } + wide("SELECT * FROM seven_unique_mission_data WHERE event_id = $eventId")
        )

        else -> null
    }

    /** The EXHIBITION battle shares its group with SPECIAL and gives it only once */
    private fun eventQuests(prefix: String, eventId: Int) = wide(
        "SELECT r.* FROM ${prefix}_quest q JOIN quest_reward_data r ON r.reward_group_id = q.clear_reward_group WHERE q.event_id = $eventId"
    ) + wide(
        "SELECT * FROM quest_reward_data WHERE reward_group_id IN (SELECT clear_reward_group FROM ${prefix}_boss WHERE event_id = $eventId)"
    )

    /** Repeats each record for every day it can be done */
    private fun daily(records: List<ContentRecord>, start: LocalDateTime, end: LocalDateTime) = records.flatMap { record ->
        val from = maxOf(start, record.time("start_time") ?: start)
        val to = minOf(end, record.time("end_time") ?: end)
        List(RewardTotal.gameDays(from, to)) { record }
    }

    private fun missionRecords(missionTable: String, rewardTable: String, condition: String) = query(
        """
        SELECT m.start_time, m.end_time, r.reward_type, r.reward_id, r.reward_num FROM $missionTable m
        JOIN $rewardTable r ON r.mission_reward_id = m.mission_reward_id WHERE $condition
        """
    )

    private fun missions(missionTable: String, rewardTable: String, condition: String) = query(
        "SELECT r.reward_type, r.reward_id, r.reward_num FROM $missionTable m JOIN $rewardTable r ON r.mission_reward_id = m.mission_reward_id WHERE $condition"
    ).map(::single)

    private fun single(record: ContentRecord) = RewardData(record.int("reward_type"), record.int("reward_id"), record.int("reward_num"), 0)

    private fun wide(sql: String, countPrefix: String = "reward_num_") = query(sql).flatMap { wide(it, countPrefix) }

    fun wide(record: ContentRecord, countPrefix: String): List<RewardData> = (1..5).filter { record.int("reward_id_$it") != 0 }
        .map { RewardData(record.int("reward_type_$it"), record.int("reward_id_$it"), record.int(countPrefix + it), 0) }

    private fun total(note: Int, vararg sources: Pair<Int, List<RewardData>>): RewardTotal? {
        val shown = sources.map { (title, rewards) -> title to rewards.filter { it.rewardType in PICTURE_TYPES } }.filter { it.second.isNotEmpty() }
        if (shown.isEmpty()) return null
        val isComplete = sources.all { (_, rewards) -> rewards.all { it.rewardType in PICTURE_TYPES } }
        return RewardTotal(
            I18N.getString(note) + if (isComplete) "" else "\n" + I18N.getString(R.string.reward_total_no_picture),
            pictures(shown.flatMap { it.second }),
            shown.map { (title, rewards) -> I18N.getString(title) to pictures(rewards) }
        )
    }

    private fun pictures(rewards: List<RewardData>) = RewardTotal.merge(rewards).map {
        Picture(it.rewardIcon, itemName(it.rewardType, it.rewardId), "×" + shortNumber(it.rewardNum.toLong()))
    }

    fun itemName(rewardType: Int, id: Int): String {
        val sql = when (rewardType) {
            // Jewels and mana are not in item_data
            8 -> return I18N.getString(R.string.item_jewel)
            12 -> return I18N.getString(R.string.item_mana)
            UNIT -> "SELECT unit_name 'name' FROM unit_data WHERE unit_id = $id"
            2 -> "SELECT item_name 'name' FROM item_data WHERE item_id = $id"
            EX_EQUIPMENT -> "SELECT name FROM ex_equipment_data WHERE ex_equipment_id = $id"
            else -> "SELECT equipment_name 'name' FROM equipment_data WHERE equipment_id = $id"
        }
        return query(sql).firstOrNull()?.line("name") ?: id.toString()
    }

    private fun query(sql: String) = db.getContentRecords(sql)

    companion object {
        const val EX_EQUIPMENT = 18
        private const val UNIT = 1

        /** The treasure quest appears up to 3 times in a period according to the notice, the DB has no count */
        private const val TREASURE_QUESTS = 3
        private const val SEVEN_DAILY = 1

        /** Others are titles, furniture and other things without a picture on the server */
        private val PICTURE_TYPES = setOf(UNIT, 2, 4, 8, 11, 12, EX_EQUIPMENT)

        /** 281xxxxxx–285xxxxxx are the rewards of each talent, in 5 separate tables */
        fun talentQuestTable(rewardGroup: Int) = "talent_quest_clear_reward_0${rewardGroup / 1000000 % 10}"
    }
}
