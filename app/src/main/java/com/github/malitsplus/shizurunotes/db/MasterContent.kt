package com.github.malitsplus.shizurunotes.db

import android.graphics.Color
import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.common.Statics
import com.github.malitsplus.shizurunotes.data.Content
import com.github.malitsplus.shizurunotes.data.ContentLink
import com.github.malitsplus.shizurunotes.data.ContentPage
import com.github.malitsplus.shizurunotes.data.ContentRow
import com.github.malitsplus.shizurunotes.data.MapNode
import com.github.malitsplus.shizurunotes.data.NodeMap
import com.github.malitsplus.shizurunotes.data.PrincessKnight
import com.github.malitsplus.shizurunotes.data.RewardData
import com.github.malitsplus.shizurunotes.data.RoleMastery
import com.github.malitsplus.shizurunotes.data.ScheduleState
import com.github.malitsplus.shizurunotes.data.WaveGroup
import com.github.malitsplus.shizurunotes.data.mergeRanges
import com.github.malitsplus.shizurunotes.ui.base.BattleEffectVT
import com.github.malitsplus.shizurunotes.ui.base.ContentRowVT
import com.github.malitsplus.shizurunotes.ui.base.HatsuneWaveVT
import com.github.malitsplus.shizurunotes.ui.base.HintTextVT
import com.github.malitsplus.shizurunotes.ui.base.PresetTeamVT
import com.github.malitsplus.shizurunotes.ui.base.RewardGroupVT
import com.github.malitsplus.shizurunotes.ui.base.ViewType
import java.time.LocalDateTime
import java.util.AbstractMap.SimpleEntry
import java.util.Locale

/***
 * Content of the pages. Empty when the table doesn't exist or has no data
 */
class MasterContent {
    private val db = DBHelper.get()

    fun getContent(page: ContentPage, id: Int): Content = when (page) {
        ContentPage.TALENT_SKILL -> talentSkill(id)
        ContentPage.TEAM_SKILL -> teamSkill()
        ContentPage.CARAVAN_BOARD -> caravanBoard(id)
        else -> Content(getRows(page, id))
    }

    private fun getRows(page: ContentPage, id: Int): List<ViewType<*>> = when (page) {
        ContentPage.TALENT_QUEST -> talentQuestAreas()
        ContentPage.TALENT_QUEST_AREA -> talentQuests(id)
        ContentPage.TALENT_QUEST_DETAIL -> talentQuest(id)
        ContentPage.ABYSS -> abyssSchedules()
        ContentPage.ABYSS_SCHEDULE -> abyssSchedule(id)
        ContentPage.ABYSS_BOSS -> abyssBoss(id)
        ContentPage.ABYSS_QUEST -> abyssQuest(id)
        ContentPage.ABYSS_SCORE -> abyssScore(id)
        ContentPage.DOME -> dome()
        ContentPage.DOME_SCHEDULE -> domeSchedule(id)
        ContentPage.DOME_QUEST -> domeQuest(id)
        ContentPage.DOME_MISSION -> missions("dome", id)
        ContentPage.MEMORIAL -> memorial()
        ContentPage.MEMORIAL_FLOOR -> memorialFloor(id)
        ContentPage.NEMESIS_AREA -> nemesisArea(id)
        ContentPage.NEMESIS_QUEST -> mirageQuest("mirage_nemesis_quest", id)
        ContentPage.TDF -> schedules("tdf_schedule", ContentPage.TDF_SCHEDULE)
        ContentPage.TDF_SCHEDULE -> tdfSchedule(id)
        ContentPage.TDF_QUEST -> tdfQuest(id)
        ContentPage.TDF_PHASE -> tdfPhases(id)
        ContentPage.TRAVEL -> travel()
        ContentPage.TRAVEL_QUEST -> travelQuest(id)
        ContentPage.TRAVEL_COST -> travelCost()
        ContentPage.COLOSSEUM_SCHEDULE -> colosseumSchedule(id)
        ContentPage.COLOSSEUM_QUEST -> colosseumQuest(id)
        ContentPage.COLOSSEUM_MISSION -> missions("colosseum", id)
        ContentPage.PRINCESS_KNIGHT -> princessKnight()
        ContentPage.KNIGHT_RANK -> knightRank()
        ContentPage.TALENT_LEVEL -> talentLevel()
        ContentPage.ROLE_MASTERY -> roleMastery(id)
        ContentPage.CARAVAN -> caravan()
        ContentPage.CARAVAN_SEASON -> caravanSeason(id)
        ContentPage.CARAVAN_SHOP -> caravanShop(id)
        ContentPage.CARAVAN_BONUS -> caravanBonus(id)
        ContentPage.CARAVAN_TREASURE -> caravanTreasures()
        ContentPage.CARAVAN_DISH -> caravanDishes()
        ContentPage.CARAVAN_BUDDY -> caravanBuddies()
        ContentPage.TALENT_SKILL, ContentPage.TEAM_SKILL, ContentPage.CARAVAN_BOARD -> emptyList()
    }

    /************************* 심역 퀘스트 **************************/

    private fun talentQuestAreas() = query("SELECT * FROM talent_quest_area_data ORDER BY area_id").map {
        link(it.line("area_name"), "", ContentPage.TALENT_QUEST_AREA, it.int("area_id"), talentId = it.int("talent_id"))
    }

    /** The latest quests first */
    private fun talentQuests(areaId: Int) = query(
        "SELECT q.*, $ENEMY_COLUMNS FROM talent_quest_data q ${enemyJoin("talent_quest", "q.wave_group_id_1")} WHERE q.area_id = $areaId ORDER BY q.quest_id DESC"
    ).groupBy { it.line("quest_name").substringBeforeLast("-") }.flatMap { (area, quests) ->
        section(area, quests.map {
            link(
                it.line("quest_name"), text(R.string.content_knight_rank_d, it.int("recommended_knight_rank")),
                ContentPage.TALENT_QUEST_DETAIL, it.int("quest_id"), enemyIcon(it)
            )
        })
    }

    private fun talentQuest(questId: Int) = query(
        "SELECT q.*, a.talent_id FROM talent_quest_data q LEFT JOIN talent_quest_area_data a ON a.area_id = q.area_id WHERE q.quest_id = $questId"
    ).flatMap {
        val rewardGroup = it.int("clear_reward_group")
        // 281xxxxxx–285xxxxxx are the rewards of each talent, in 5 separate tables
        val rewardTable = "talent_quest_clear_reward_0${rewardGroup / 1000000 % 10}"
        header(
            it.line("quest_name"),
            text(R.string.content_knight_rank_d, it.int("recommended_knight_rank")),
            text(R.string.content_stamina_d, it.int("stamina")),
            limitTime(it),
            text(R.string.content_drop_mana_s, number(it.long("drop_gold"))),
            talentId = it.int("talent_id")
        ) + effects("talent_quest_battle_effect", questId) +
                waves("talent_quest", (1..3).map { i -> it.int("wave_group_id_$i") }) +
                rewards(R.string.content_clear_reward, db.getRewardGroup(rewardTable, rewardGroup).rewards)
    }

    /************************* 심연토벌전 **************************/

    private fun abyssSchedules() = query("SELECT * FROM abyss_schedule ORDER BY start_time DESC").map {
        link(it.line("title"), period(it), ContentPage.ABYSS_SCHEDULE, it.int("abyss_id"), talentId = it.int("talent_id"), state = listState(it))
    }

    private fun abyssSchedule(abyssId: Int): List<ViewType<*>> {
        val schedule = query("SELECT * FROM abyss_schedule WHERE abyss_id = $abyssId").firstOrNull() ?: return emptyList()
        val quests = query(
            "SELECT q.*, $ENEMY_COLUMNS FROM abyss_quest_data q ${enemyJoin("abyss", "q.wave_group_id")} WHERE q.abyss_id = $abyssId ORDER BY q.quest_id"
        ).map {
            link(
                it.line("quest_name") + " " + it.int("difficulty"), text(R.string.content_stamina_d, it.int("stamina")),
                ContentPage.ABYSS_QUEST, it.int("quest_id"), enemyIcon(it)
            )
        }
        val bosses = query(
            "SELECT b.*, $ENEMY_COLUMNS FROM abyss_boss_data b ${enemyJoin("abyss", "b.wave_group_id")} WHERE b.abyss_id = $abyssId ORDER BY b.difficulty, b.boss_id"
        ).groupBy { it.int("difficulty") }.flatMap { (_, bosses) ->
            section(abyssDifficulty(bosses.first()), bosses.map {
                link(enemyName(it), text(R.string.content_score_rate_s, rate(it)), ContentPage.ABYSS_BOSS, it.int("boss_id"), enemyIcon(it))
            })
        }
        return header(schedule.line("title"), period(schedule), talentId = schedule.int("talent_id"), state = state(schedule)) +
                link(text(R.string.content_score_reward), "", ContentPage.ABYSS_SCORE, abyssId) +
                section(text(R.string.content_outpost_quest), quests) + bosses
    }

    private fun abyssBoss(bossId: Int) = query(
        """
        SELECT b.*, s.boss_ticket_id, s.talent_id, $ENEMY_COLUMNS FROM abyss_boss_data b
        LEFT JOIN abyss_schedule s ON s.abyss_id = b.abyss_id ${enemyJoin("abyss", "b.wave_group_id")} WHERE b.boss_id = $bossId
        """
    ).flatMap {
        header(
            enemyName(it), abyssDifficulty(it), limitTime(it),
            itemName(2, it.int("boss_ticket_id")) + " ×" + it.int("use_ticket_num"),
            text(R.string.content_score_rate_s, rate(it)),
            it.long("first_clear_score_bonus").takeIf { bonus -> bonus > 0 }
                ?.let { bonus -> text(R.string.content_first_clear_score_s, number(bonus)) },
            iconUrl = enemyIcon(it), talentId = it.int("talent_id")
        ) + effects("abyss_battle_effect", bossId) + waves("abyss", listOf(it.int("wave_group_id"))) +
                rewards(R.string.content_clear_reward, db.getRewardGroup("abyss_clear_reward", it.int("clear_reward_group")).rewards)
    }

    private fun abyssQuest(questId: Int) = query(
        "SELECT q.*, s.talent_id FROM abyss_quest_data q LEFT JOIN abyss_schedule s ON s.abyss_id = q.abyss_id WHERE q.quest_id = $questId"
    ).flatMap {
        header(
            it.line("quest_name") + " " + it.int("difficulty"), text(R.string.content_stamina_d, it.int("stamina")), limitTime(it),
            talentId = it.int("talent_id")
        ) +
                effects("abyss_battle_effect", questId) + waves("abyss", listOf(it.int("wave_group_id"))) +
                rewards(R.string.content_clear_reward, db.getRewardGroup("abyss_clear_reward", it.int("clear_reward_group")).rewards)
    }

    private fun abyssDifficulty(record: ContentRecord) = when (record.int("difficulty")) {
        1 -> "Normal"
        2 -> "Hard"
        3 -> "Very Hard"
        4 -> "Extreme"
        else -> difficulty(record)
    }

    private fun abyssScore(abyssId: Int) =
        query("SELECT * FROM abyss_score_reward WHERE abyss_id = $abyssId ORDER BY score").flatMap {
            section(number(it.long("score")), rewardRows(rewardData(it, "reward_num_")))
        }

    /************************* 배틀 스타디움 **************************/

    /** Until 2025.06 it had another format, stored in the colosseum tables */
    private fun dome() = schedules("dome_schedule_data", ContentPage.DOME_SCHEDULE) + section(
        text(R.string.content_past_format), schedules("colosseum_schedule_data", ContentPage.COLOSSEUM_SCHEDULE)
    )

    private fun domeSchedule(scheduleId: Int) = scheduleHeader(R.string.title_dome, "dome_schedule_data", scheduleId) +
            missionLink("dome", ContentPage.DOME_MISSION, scheduleId) +
            query("SELECT * FROM dome_quest_data WHERE schedule_id = $scheduleId ORDER BY difficulty, round_id")
                .groupBy { it.int("difficulty") }.flatMap { (_, quests) ->
                    section(difficulty(quests.first()), quests.map {
                        link(
                            text(R.string.content_round_d, it.int("round_id")), "",
                            ContentPage.DOME_QUEST, it.int("quest_id"), unitIcon(it.int("display_unit_id"))
                        )
                    })
                }

    private fun domeQuest(questId: Int) = query("SELECT * FROM dome_quest_data WHERE quest_id = $questId").flatMap { quest ->
        val units = (1..5).mapNotNull { i ->
            query("SELECT * FROM dome_unit_enhance_data WHERE unit_enhance_id = ${quest.int("unit_enhance_id_$i")}")
                .firstOrNull()?.let { presetUnit(quest.int("unit_id_$i"), it) }
        }
        val challenges = (1..3).map { quest.int("challenge_id_$it") }.filter { it != 0 }.flatMap {
            query("SELECT * FROM dome_quest_challenge_data WHERE challenge_id = $it")
        }
        header(
            text(R.string.content_round_d, quest.int("round_id")), difficulty(quest), limitTime(quest),
            iconUrl = unitIcon(quest.int("display_unit_id"))
        ) +
                section(text(R.string.content_enemy_team), listOf(PresetTeamVT(PresetTeam(units)))) +
                effects("dome_battle_effect", questId) +
                section(text(R.string.content_challenge), challenges.map { row(it.line("description")) }) +
                rewards(R.string.content_clear_reward, db.getRewardGroup("dome_quest_reward", questId).rewards)
    }

    private fun colosseumSchedule(scheduleId: Int) = scheduleHeader(R.string.title_dome, "colosseum_schedule_data", scheduleId) +
            missionLink("colosseum", ContentPage.COLOSSEUM_MISSION, scheduleId) +
            query("SELECT * FROM colosseum_quest_data WHERE schedule_id = $scheduleId ORDER BY difficulty, slot_id")
                .groupBy { it.int("difficulty") }.flatMap { (_, quests) ->
                    section(colosseumDifficulty(quests.first()), quests.map {
                        link(
                            text(R.string.content_quest_d, it.int("slot_id")), "",
                            ContentPage.COLOSSEUM_QUEST, it.int("quest_id"), unitIcon(it.int("display_unit_id"))
                        )
                    })
                }

    private fun colosseumQuest(questId: Int) = query(
        "SELECT * FROM colosseum_quest_data q LEFT JOIN colosseum_score s ON s.quest_id = q.quest_id WHERE q.quest_id = $questId"
    ).flatMap { quest ->
        // The enhance data is split into level bands, show the highest one
        val units = (1..5).mapNotNull { i ->
            query("SELECT * FROM colosseum_enhance_data WHERE enhance_id = ${quest.int("enhance_id_$i")} ORDER BY min_level DESC LIMIT 1")
                .firstOrNull()?.let { presetUnit(quest.int("unit_id_$i"), it) }
        }
        header(
            text(R.string.content_quest_d, quest.int("slot_id")), colosseumDifficulty(quest), limitTime(quest),
            text(R.string.content_win_point_s, number(quest.long("win_pt"))),
            text(R.string.content_threshold_s1_s2, number(quest.long("threshold_pt_1")), number(quest.long("threshold_pt_2"))),
            iconUrl = unitIcon(quest.int("display_unit_id"))
        ) + section(text(R.string.content_enemy_team_highest), listOf(PresetTeamVT(PresetTeam(units))))
    }

    /** Names used by the descriptions in colosseum_mission_data */
    private fun colosseumDifficulty(record: ContentRecord) = when (record.int("difficulty")) {
        1 -> "Normal"
        2 -> "Hard"
        3 -> "Extra"
        else -> difficulty(record)
    }

    private fun presetUnit(unitId: Int, enhance: ContentRecord) = PresetUnit(
        unitId, enhance.int("rarity"), enhance.int("unit_level"), enhance.int("promotion_level"),
        enhance.int("unique_equipment_level_1"), enhance.int("unique_equipment_level_2")
    )

    private fun missionLink(prefix: String, page: ContentPage, scheduleId: Int): List<ViewType<*>> =
        if (query("SELECT 1 FROM ${prefix}_mission_data WHERE schedule_id = $scheduleId LIMIT 1").isEmpty()) emptyList()
        else listOf(link(text(R.string.content_mission), "", page, scheduleId))

    private fun missions(prefix: String, scheduleId: Int) = query(
        """
        SELECT m.mission_id, m.description, r.* FROM ${prefix}_mission_data m
        LEFT JOIN ${prefix}_mission_reward_data r ON r.mission_reward_id = m.mission_reward_id
        WHERE m.schedule_id = $scheduleId ORDER BY m.mission_id, r.id
        """
    ).groupBy { it.int("mission_id") }.flatMap { (_, rewards) ->
        listOf(row(rewards.first().line("description"))) + rewardRows(
            rewards.filter { it.int("reward_id") != 0 }
                .map { RewardData(it.int("reward_type"), it.int("reward_id"), it.int("reward_num"), 0) }
        )
    }

    /************************* 기억의 전장 **************************/

    private fun memorial(): List<ViewType<*>> {
        val floors = query(
            """
            SELECT s.*, d.quest_name, $ENEMY_COLUMNS FROM mirage_floor_setting s
            LEFT JOIN mirage_floor_quest_display d ON d.quest_id = s.quest_id
            LEFT JOIN mirage_floor_quest q ON q.quest_id = s.quest_id ${enemyJoin("mirage", "q.wave_group_id")}
            ORDER BY s.floor_num
            """
        ).map {
            link(it.line("quest_name"), enemyName(it), ContentPage.MEMORIAL_FLOOR, it.int("floor_num"), enemyIcon(it))
        }
        val areas = query("SELECT * FROM mirage_nemesis_area ORDER BY nemesis_id").map {
            link(it.line("nemesis_area_name"), "", ContentPage.NEMESIS_AREA, it.int("nemesis_id"))
        }
        return section(text(R.string.content_memorial_floor), floors) +
                section(text(R.string.content_memorial_conquest), areas)
    }

    private fun memorialFloor(floor: Int): List<ViewType<*>> {
        val questId = query("SELECT quest_id FROM mirage_floor_setting WHERE floor_num = $floor").firstOrNull()?.int("quest_id")
            ?: return emptyList()
        val pool = query("SELECT * FROM mirage_pool_reward_display WHERE floor_num = $floor ORDER BY id").map {
            val min = it.int("reward_count_min")
            val max = it.int("reward_count_max")
            rewardRow(it, if (min == max) "×" + number(max.toLong()) else "×${number(min.toLong())} ~ ${number(max.toLong())}")
        }
        return mirageQuest("mirage_floor_quest", questId) + section(text(R.string.content_pool_reward), pool)
    }

    private fun nemesisArea(nemesisId: Int) = query(
        """
        SELECT q.*, d.quest_name, $ENEMY_COLUMNS FROM mirage_nemesis_quest q
        LEFT JOIN mirage_nemesis_quest_display d ON d.quest_id = q.quest_id ${enemyJoin("mirage", "q.wave_group_id")}
        WHERE q.nemesis_id = $nemesisId ORDER BY q.area_level
        """
    ).map {
        link(it.line("quest_name"), enemyName(it), ContentPage.NEMESIS_QUEST, it.int("quest_id"), enemyIcon(it))
    }

    private fun mirageQuest(table: String, questId: Int) = query(
        """
        SELECT q.*, d.quest_name, $ENEMY_COLUMNS FROM $table q
        LEFT JOIN ${table}_display d ON d.quest_id = q.quest_id ${enemyJoin("mirage", "q.wave_group_id")} WHERE q.quest_id = $questId
        """
    ).flatMap {
        header(it.line("quest_name"), enemyName(it), limitTime(it), iconUrl = enemyIcon(it)) + effects("mirage_battle_effect", questId) +
                waves("mirage", listOf(it.int("wave_group_id"))) +
                rewards(R.string.content_clear_reward, db.getRewardGroup("mirage_clear_reward", it.int("clear_reward_group_id")).rewards)
    }

    /************************* 루나의 탑 차원 단층 **************************/

    private fun tdfSchedule(scheduleId: Int): List<ViewType<*>> {
        // The quest table has no schedule_id, schedule 1001 matches 74001xxx
        val from = (scheduleId % 1000 + 74000) * 1000
        val quests = query(
            """
            SELECT q.*, $ENEMY_COLUMNS FROM tdf_quest_data q ${enemyJoin("tdf", "q.wave_group_id")}
            WHERE q.quest_id BETWEEN $from AND $from + 999 AND q.difficulty > 0
            OR q.quest_id = (SELECT ex_quest_id FROM tdf_schedule WHERE schedule_id = $scheduleId)
            ORDER BY q.difficulty < 0, q.difficulty, q.quest_id
            """
        ).groupBy { it.int("difficulty") }.flatMap { (difficulty, quests) ->
            section(if (difficulty < 0) "EX" else difficulty(quests.first()), quests.map {
                link(enemyName(it), "", ContentPage.TDF_QUEST, it.int("quest_id"), enemyIcon(it))
            })
        }
        return scheduleHeader(R.string.title_tdf, "tdf_schedule", scheduleId) +
                link(text(R.string.content_phase_reward), "", ContentPage.TDF_PHASE, scheduleId) + quests
    }

    private fun tdfQuest(questId: Int) = query(
        "SELECT q.*, $ENEMY_COLUMNS FROM tdf_quest_data q ${enemyJoin("tdf", "q.wave_group_id")} WHERE q.quest_id = $questId"
    ).flatMap {
        header(enemyName(it), if (it.int("difficulty") < 0) "EX" else difficulty(it), limitTime(it), iconUrl = enemyIcon(it)) +
                effects("tdf_battle_effect", questId) + waves("tdf", listOf(it.int("wave_group_id"))) +
                rewards(R.string.content_clear_reward, db.getRewardGroup("quest_reward_data", it.int("reward_group_id")).rewards)
    }

    private fun tdfPhases(scheduleId: Int) =
        query("SELECT * FROM tdf_phase_data WHERE schedule_id = $scheduleId ORDER BY phase_num").flatMap {
            section(
                text(R.string.content_phase_d, it.int("phase_num")),
                listOf(row(text(R.string.content_need_clear_d, it.int("need_clear_num")))) + rewardRows(rewardData(it, "reward_num_"))
            )
        }

    /************************* 여행 **************************/

    private fun travel(): List<ViewType<*>> {
        val quests = query(
            """
            SELECT q.*, a.travel_area_name FROM travel_quest_data q
            JOIN travel_area_data a ON a.travel_area_id = q.travel_area_id ORDER BY q.travel_quest_id
            """
        ).groupBy { it.line("travel_area_name") }.flatMap { (area, quests) ->
            section(area, quests.map {
                link(it.line("travel_quest_name"), travelCondition(it).joinToString("\n"), ContentPage.TRAVEL_QUEST, it.int("travel_quest_id"))
            })
        }
        if (quests.isEmpty()) return quests
        return listOf(link(text(R.string.content_travel_cost), "", ContentPage.TRAVEL_COST, 0)) + quests
    }

    private fun travelCondition(quest: ContentRecord) = listOf(
        text(R.string.content_travel_time_s, rate(quest.int("travel_time") / 3600.0)),
        text(R.string.content_need_power_s, number(quest.long("need_power"))),
        text(R.string.content_unit_limit_d, quest.int("limit_unit_num"))
    )

    private fun travelQuest(questId: Int) = query("SELECT * FROM travel_quest_data WHERE travel_quest_id = $questId").flatMap {
        val main = (1..5).map { i -> it.int("main_reward_$i") }.filter { id -> id != 0 }
            .map { id -> RewardData(EX_EQUIPMENT, id, 0, 0) }
        val sub = query("SELECT * FROM travel_quest_sub_reward WHERE travel_quest_id = $questId ORDER BY id")
            .map { reward -> RewardData(reward.int("reward_type"), reward.int("reward_id"), 0, 0) }
        header(it.line("travel_quest_name"), *travelCondition(it).toTypedArray()) +
                rewards(R.string.content_main_reward, main) + rewards(R.string.content_sub_reward, sub)
    }

    private fun travelCost() = mergeRanges(
        query("SELECT * FROM travel_decrease_time_cost ORDER BY count").map { it.int("count") to it.int("cost") }
    ).map { (counts, cost) -> row(text(R.string.content_count_d1_d2, counts.first, counts.last), number(cost.toLong())) }

    /************************* 프린세스 나이트 **************************/

    private fun princessKnight(): List<ViewType<*>> {
        val pages = query("SELECT DISTINCT page_num FROM talent_skill_node ORDER BY page_num").map {
            val page = it.int("page_num")
            link(text(R.string.content_talent_skill_d, page), "", ContentPage.TALENT_SKILL, page)
        }
        val team = if (query("SELECT 1 FROM team_skill_node LIMIT 1").isEmpty()) emptyList()
        else listOf(link(text(R.string.content_team_skill), "", ContentPage.TEAM_SKILL, 0))
        val levels = listOf(
            Triple("experience_knight_rank", R.string.content_knight_rank, ContentPage.KNIGHT_RANK),
            Triple("experience_talent_level", R.string.content_talent_level, ContentPage.TALENT_LEVEL)
        ).filter { (table) -> query("SELECT 1 FROM $table LIMIT 1").isNotEmpty() }
            .map { (_, title, page) -> link(text(title), "", page, 0) }
        val roles = query("SELECT * FROM unit_role_type ORDER BY unit_role_id").map {
            val roleId = it.int("unit_role_id")
            link(
                it.line("unit_role_name"), "", ContentPage.ROLE_MASTERY, roleId,
                iconRes = UnitBasic.ROLE_ICONS.getOrElse(roleId) { 0 }
            )
        }
        return section(text(R.string.content_level), levels) + section(text(R.string.content_skill_tree), pages + team) +
                section(text(R.string.content_role_mastery), roles)
    }

    private fun knightRank(): List<ViewType<*>> {
        val materials = query("SELECT * FROM knight_rank_material_setting ORDER BY item_id").map {
            row(itemName(2, it.int("item_id")), text(R.string.content_exp_s, number(it.long("point"))), itemIcon(it.int("item_id")))
        }
        val ranks = query("SELECT * FROM experience_knight_rank ORDER BY knight_rank")
        return section(text(R.string.content_material), materials) + section(text(R.string.content_total_exp), ranks.mapIndexed { index, it ->
            val total = it.long("total_exp")
            val difference = total - (ranks.getOrNull(index - 1)?.long("total_exp") ?: total)
            row("RANK ${it.int("knight_rank")}", "${number(total)} (+${number(difference)})")
        })
    }

    private fun talentLevel(): List<ViewType<*>> {
        val materials = query("SELECT * FROM talent_level_material ORDER BY talent_id, item_id").map {
            row(
                itemName(2, it.int("item_id")),
                text(R.string.content_point_s, number(it.long("point"))), itemIcon(it.int("item_id")), it.int("talent_id")
            )
        }
        val levels = query("SELECT * FROM experience_talent_level ORDER BY talent_level").map {
            row(
                "Lv ${it.int("talent_level")}",
                text(R.string.content_point_s1_atk_s2, number(it.long("total_point")), number(it.long("total_enhance_value")))
            )
        }
        return section(text(R.string.content_material), materials) + section(text(R.string.content_total_point), levels)
    }

    private fun roleMastery(roleId: Int) = query(
        """
        SELECT e.*, s.name FROM unit_role_mastery_id m
        JOIN unit_role_mastery_enhance_data e ON e.mastery_id = m.mastery_id
        LEFT JOIN unit_role_mastery_slot_data s ON s.mastery_id = e.mastery_id AND s.slot_level = e.slot_level
        WHERE m.unit_role_id = $roleId AND m.slot_id BETWEEN 1 AND 4
        ORDER BY m.slot_id, e.slot_level, e.enhance_level
        """
    ).groupBy { it.int("mastery_id") }.flatMap { (_, slot) ->
        slot.groupBy { it.int("slot_level") }.map { (_, steps) ->
            row(steps.first().line("name"), steps.joinToString(" → ") { step ->
                (1..2).filter { step.int("enhance_value_$it") != 0 }
                    .map { RoleMastery.format(step.int("role_param_type_$it"), step.int("enhance_value_$it")) }
                    .distinct().joinToString("/")
            })
        }.let { listOf<ViewType<*>>(HintTextVT(slot.first().line("name").substringBeforeLast(" Lv"))) + it }
    }

    private fun talentSkill(page: Int): Content {
        val nodes = query("SELECT n.*, t.title_text FROM talent_skill_node n LEFT JOIN talent_skill_title t ON t.title_id = n.title_id WHERE n.page_num = $page ORDER BY n.pos_y, n.node_id")
        // There are empty columns between the positions
        val columns = nodes.map { it.int("pos_x") }.distinct().sorted()
        return skillTree(nodes, "talent", "pre_node_1", "pre_node_2", "pre_node_3", "pre_node_4", "pre_node_5") {
            columns.indexOf(it.int("pos_x"))
        }
    }

    private fun teamSkill() = skillTree(
        query("SELECT n.*, t.title_text FROM team_skill_node n LEFT JOIN team_skill_title t ON t.title_id = n.title_id ORDER BY n.pos_y"),
        "team", "pre_node_id"
    ) { it.int("pos_x") }

    private fun skillTree(
        nodes: List<ContentRecord>, prefix: String, vararg linkColumns: String, column: (ContentRecord) -> Int
    ): Content {
        if (nodes.isEmpty()) return Content()
        val levels = query("SELECT * FROM ${prefix}_skill_enhance_level").associateBy { it.int("enhance_level_id") }
        val enhances = query("SELECT * FROM ${prefix}_skill_enhance_data").associateBy { it.int("enhance_id") }
        val colors = query("SELECT * FROM talent").associate { it.int("talent_id") to it.text("talent_color") }
        val itemNames = mutableMapOf<Int, String>()
        return Content(map = NodeMap(nodes.map { node ->
            val steps = (1..5).mapNotNull { levels[node.int("enhance_level_id_$it")] }
            val effects = steps.map { step -> (1..5).mapNotNull { enhances[step.int("enhance_id_$it")] } }
            val talents = effects.flatten().flatMap { effect -> (1..5).map { effect.int("talent_id_$it") } }.filter { it != 0 }.distinct()
            val title = node.line("title_text")
            MapNode(
                node.int("node_id"), column(node), node.int("pos_y"),
                title.removeSuffix(" 강화").replace(" ", "\n"),
                talents.singleOrNull()?.let { parseColor(colors[it]) } ?: Color.GRAY,
                linkColumns.map { node.int(it) }.filter { it != 0 },
                title,
                talents.joinToString("/") { talentName(it) } + "\n\n" + steps.indices.joinToString("\n") { index ->
                    val step = steps[index]
                    val itemId = step.int("item_id")
                    // The values of each step are the total of that step
                    text(
                        R.string.content_skill_step,
                        index + 1,
                        effects[index].joinToString("/") { PrincessKnight.format(it.int("parameter_type"), it.int("enhance_value")) },
                        itemNames.getOrPut(itemId) { itemName(2, itemId) },
                        number(step.long("consume_num")),
                        number(step.long("consume_gold"))
                    )
                }
            )
        }, 112, 72))
    }

    /************************* 캐러밴 **************************/

    private fun caravan(): List<ViewType<*>> {
        val seasons = query("SELECT * FROM caravan_schedule ORDER BY season_id DESC").map {
            link(text(R.string.content_season_d, it.int("season_id")), period(it), ContentPage.CARAVAN_SEASON, it.int("season_id"), state = listState(it))
        }
        if (seasons.isEmpty()) return seasons
        return section(text(R.string.content_common), listOf(
            link(text(R.string.content_treasure), "", ContentPage.CARAVAN_TREASURE, 0),
            link(text(R.string.content_dish), "", ContentPage.CARAVAN_DISH, 0),
            link(text(R.string.content_buddy), "", ContentPage.CARAVAN_BUDDY, 0)
        )) + section(text(R.string.content_season), seasons)
    }

    private fun caravanSeason(seasonId: Int) = query("SELECT * FROM caravan_schedule WHERE season_id = $seasonId").flatMap {
        header(
            text(R.string.content_season_d, seasonId), period(it), text(R.string.content_shop_close_s, date(it, "shop_close_time")),
            state = state(it)
        ) + listOf(
            link(text(R.string.content_board), "", ContentPage.CARAVAN_BOARD, seasonId),
            link(text(R.string.content_coin_shop), itemName(2, it.int("coin_id")), ContentPage.CARAVAN_SHOP, seasonId, itemIcon(it.int("coin_id"))),
            link(text(R.string.content_bonus), "", ContentPage.CARAVAN_BONUS, seasonId)
        )
    }

    private fun caravanBoard(seasonId: Int): Content {
        val miles = query("SELECT * FROM caravan_mile_block_reward").associate { it.int("id") to it.long("count") }
        val nodes = query(
            """
            SELECT m.*, l.position_x, l.position_y FROM caravan_map m
            JOIN caravan_map_layout l ON l.block_id = m.block_id
            WHERE m.season_id = $seasonId ORDER BY m.type <> 1, m.block_id
            """
        ).map { block ->
            // Only name the types that other tables confirm
            val reference = block.int("reference_id")
            val (name, color) = when (block.int("type")) {
                1 -> text(R.string.content_block_start) to "#1a78a7"
                2 -> text(R.string.content_block_mile) + "\n" + number(miles[reference] ?: 0) to "#628d2e"
                3 -> text(R.string.content_block_shop) + "\nR$reference" to "#b86ada"
                7 -> text(R.string.content_block_treasure) + "\nR${reference % 10}" to "#c7a004"
                13 -> text(R.string.content_block_goal) to "#e65d49"
                16 -> text(R.string.content_block_shortcut) to "#3a8f8f"
                else -> "" to "#5f6368"
            }
            MapNode(
                block.int("block_id"),
                // The y axis points up
                block.int("position_x"), -block.int("position_y"),
                name, Color.parseColor(color),
                (1..4).map { block.int("next_$it") }.filter { it != 0 },
                name.replace("\n", " ").ifEmpty { text(R.string.content_block_unknown_d, block.int("type")) },
                text(R.string.content_distance_d, block.int("distance_to_goal"))
            )
        }
        return if (nodes.isEmpty()) Content() else Content(map = NodeMap(nodes, 56, 56))
    }

    private fun caravanShop(seasonId: Int) =
        query("SELECT * FROM caravan_coin_shop_lineup WHERE season_id = $seasonId ORDER BY slot_id").map {
            row(
                itemName(it.int("reward_type"), it.int("reward_id")) + " ×" + number(it.long("reward_count")),
                text(R.string.content_price_s_stock_d, number(it.long("price")), it.int("stock")),
                RewardData(it.int("reward_type"), it.int("reward_id"), 0, 0).rewardIcon
            )
        }

    private fun caravanBonus(seasonId: Int) = section(
        text(R.string.content_goal_bonus),
        query("SELECT * FROM caravan_goal_bonus WHERE season_id = $seasonId ORDER BY id").map {
            row(caravanReward(it), text(R.string.content_early_s, range(it.int("early_from"), it.int("early_to"))))
        }
    ) + section(
        text(R.string.content_rival_bonus),
        query("SELECT * FROM caravan_rival_bonus WHERE season_id = $seasonId ORDER BY id").map {
            row(
                caravanReward(it),
                listOf(it.line("label_text"), text(R.string.content_rival_distance_s, range(it.int("distance_from"), it.int("distance_to"))))
                    .filter { text -> text.isNotEmpty() }.joinToString("\n")
            )
        }
    )

    /** 22 = treasure, 23 = dish */
    private fun caravanReward(reward: ContentRecord): String {
        val id = reward.int("reward_id")
        val name = when (reward.int("reward_type")) {
            22 -> query("SELECT name FROM caravan_treasure WHERE id = $id")
            23 -> query("SELECT name FROM caravan_dish WHERE dish_id = $id")
            else -> emptyList()
        }.firstOrNull()?.line("name") ?: id.toString()
        return name + " ×" + number(reward.long("reward_count"))
    }

    private fun caravanTreasures() = query("SELECT * FROM caravan_treasure ORDER BY id").map {
        row(it.line("name"), text(R.string.content_rarity_d, it.int("rarity")) + "\n" + it.text("description"))
    }

    private fun caravanDishes() = query("SELECT * FROM caravan_dish ORDER BY dish_id").map {
        row(it.line("name"), listOf(it.line("effect_description"), it.line("sub_effect_description")).filter { text -> text.isNotEmpty() }.joinToString("\n"))
    }

    private fun caravanBuddies() = query("SELECT * FROM caravan_buddy ORDER BY buddy_id").map {
        row(
            it.line("name"),
            it.line("description").replace("{0}", it.text("effect_value_1")).replace("{1}", it.text("effect_value_2")),
            unitIcon(it.int("unit_id"))
        )
    }

    /*** ********************** Shared **************************/

    private fun query(sql: String) = db.getContentRecords(sql)

    private fun text(id: Int, vararg args: Any): String = if (args.isEmpty()) I18N.getString(id) else I18N.getString(id, *args)

    private fun number(value: Long) = "%,d".format(Locale.US, value)

    private fun row(title: String, subtitle: String = "", iconUrl: String? = null, talentId: Int = 0) =
        ContentRowVT(ContentRow(title, subtitle, iconUrl, null, talentIcon(talentId), talentName(talentId)))

    private fun link(
        title: String, subtitle: String, page: ContentPage, id: Int, iconUrl: String? = null, iconRes: Int = 0,
        talentId: Int = 0, state: ScheduleState? = null
    ) = ContentRowVT(
        ContentRow(
            title, subtitle, iconUrl, ContentLink(page, id, title),
            if (iconRes == 0) talentIcon(talentId) else iconRes, talentName(talentId), state
        )
    )

    /** Title block of a page */
    private fun header(
        title: String, vararg lines: String?, iconUrl: String? = null, talentId: Int = 0, state: ScheduleState? = null
    ): List<ViewType<*>> = listOf(
        ContentRowVT(
            ContentRow(
                title, lines.filterNot { it.isNullOrEmpty() }.joinToString("\n"), iconUrl, null,
                talentIcon(talentId), talentName(talentId), state
            ), R.layout.item_content_card
        )
    )

    private fun scheduleHeader(title: Int, table: String, scheduleId: Int): List<ViewType<*>> =
        query("SELECT * FROM $table WHERE schedule_id = $scheduleId").flatMap { header(text(title), period(it), state = state(it)) }

    /** No title when rows is empty */
    private fun section(title: String, rows: List<ViewType<*>>): List<ViewType<*>> =
        if (rows.isEmpty()) rows else listOf(HintTextVT(title)) + rows

    private fun schedules(table: String, page: ContentPage) = query("SELECT * FROM $table ORDER BY start_time DESC").map {
        link(period(it), "", page, it.int("schedule_id"), state = listState(it))
    }

    private fun date(record: ContentRecord, column: String) = record.text(column).substringBefore(" ").replace("/", ".")

    private fun period(record: ContentRecord) = date(record, "start_time") + " ~ " + date(record, "end_time")

    private fun state(record: ContentRecord): ScheduleState? {
        val start = record.time("start_time") ?: return null
        val end = record.time("end_time") ?: return null
        return ScheduleState.of(start, end, LocalDateTime.now())
    }

    /** Most schedules in a list have ended, these get no chip */
    private fun listState(record: ContentRecord) = state(record).takeIf { it != ScheduleState.ENDED }

    private fun difficulty(record: ContentRecord) = text(R.string.content_difficulty_d, record.int("difficulty"))

    private fun limitTime(record: ContentRecord) = text(R.string.content_limit_time_d, record.int("limit_time"))

    private fun rate(record: ContentRecord) = rate(record.text("score_rate").toDoubleOrNull() ?: 0.0)

    private fun rate(value: Double) = "%.1f".format(Locale.US, value).removeSuffix(".0")

    /** No upper limit when to is -1 */
    private fun range(from: Int, to: Int) = when (to) {
        from -> from.toString()
        -1 -> text(R.string.content_or_more_d, from)
        else -> "$from ~ $to"
    }

    private fun effects(table: String, questId: Int) =
        section(text(R.string.content_battle_effect), db.getBattleEffects(table, questId).map { BattleEffectVT(it) })

    private fun waves(prefix: String, waveGroupIds: List<Int>): List<ViewType<*>> =
        section(text(R.string.content_enemy), waveGroupIds.filter { it != 0 }.mapNotNull { db.getWaveGroup(prefix, it) }.map {
            HatsuneWaveVT(SimpleEntry(it.enemyList.joinToString(", ") { enemy -> "${enemy.name} Lv${enemy.level}" }, it) as Map.Entry<String, WaveGroup>)
        })

    private fun rewards(title: Int, rewards: List<RewardData>) = section(text(title), rewardRows(rewards))

    private fun rewardRows(rewards: List<RewardData>): List<ViewType<*>> = rewards.chunked(5).map { RewardGroupVT(RewardGroup(it)) }

    private fun rewardData(record: ContentRecord, countPrefix: String) = (1..5).filter { record.int("reward_id_$it") != 0 }
        .map { RewardData(record.int("reward_type_$it"), record.int("reward_id_$it"), record.int(countPrefix + it), 0) }

    private fun rewardRow(record: ContentRecord, subtitle: String): ViewType<*> {
        val type = record.int("reward_type")
        val id = record.int("reward_id")
        return row(itemName(type, id), subtitle, RewardData(type, id, 0, 0).rewardIcon)
    }

    private fun itemName(rewardType: Int, id: Int): String = when (rewardType) {
        2, 8, 12 -> query("SELECT item_name 'name' FROM item_data WHERE item_id = $id")
        EX_EQUIPMENT -> query("SELECT name FROM ex_equipment_data WHERE ex_equipment_id = $id")
        else -> query("SELECT equipment_name 'name' FROM equipment_data WHERE equipment_id = $id")
    }.firstOrNull()?.line("name") ?: id.toString()

    private fun itemIcon(itemId: Int) = Statics.ITEM_ICON_URL.format(itemId)

    private fun unitIcon(unitId: Int) = Statics.ICON_URL.format(unitId + 30)

    private fun talentIcon(talentId: Int) = if (talentId in 1..5) UnitBasic.TALENT_ICONS[talentId] else 0

    private fun talentName(talentId: Int): String = when (talentId) {
        1 -> text(R.string.talent_1)
        2 -> text(R.string.talent_2)
        3 -> text(R.string.talent_3)
        4 -> text(R.string.talent_4)
        5 -> text(R.string.talent_5)
        else -> ""
    }

    private fun parseColor(color: String?): Int? = try {
        Color.parseColor(color)
    } catch (e: RuntimeException) {
        null
    }

    /** Only the first enemy is shown in lists */
    private fun enemyJoin(prefix: String, waveColumn: String) = """
        LEFT JOIN ${prefix}_wave_group_data w ON w.wave_group_id = $waveColumn
        LEFT JOIN ${ContentTables.enemyTables[prefix]} e ON e.enemy_id = w.enemy_id_1
        LEFT JOIN unit_enemy_data u ON u.unit_id = e.unit_id
    """

    private fun enemyName(record: ContentRecord) = "${record.line("enemy_name")} Lv${record.int("enemy_level")}"

    private fun enemyIcon(record: ContentRecord): String? = when (val prefabId = record.int("enemy_prefab_id")) {
        0 -> null
        in 100000..199999 -> Statics.SHADOW_ICON_URL.format(prefabId + 30)
        else -> Statics.ICON_URL.format(prefabId)
    }

    private companion object {
        const val EX_EQUIPMENT = 18
        const val ENEMY_COLUMNS = "e.name 'enemy_name', e.level 'enemy_level', u.prefab_id 'enemy_prefab_id'"
    }
}
