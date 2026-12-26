package com.github.malitsplus.shizurunotes.db

import com.github.malitsplus.shizurunotes.data.Format
import android.graphics.Color
import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.common.Statics
import com.github.malitsplus.shizurunotes.data.CaravanBlock
import com.github.malitsplus.shizurunotes.data.Content
import com.github.malitsplus.shizurunotes.data.ContentLink
import com.github.malitsplus.shizurunotes.data.ContentPage
import com.github.malitsplus.shizurunotes.data.ContentRow
import com.github.malitsplus.shizurunotes.data.MapNode
import com.github.malitsplus.shizurunotes.data.NodeMap
import com.github.malitsplus.shizurunotes.data.Picture
import com.github.malitsplus.shizurunotes.data.PictureGrid
import com.github.malitsplus.shizurunotes.data.QuestArea
import com.github.malitsplus.shizurunotes.ui.base.PictureGridVT
import com.github.malitsplus.shizurunotes.data.RewardData
import com.github.malitsplus.shizurunotes.data.ScheduleState
import com.github.malitsplus.shizurunotes.data.SecretDungeonPeriod
import com.github.malitsplus.shizurunotes.data.WaveGroup
import com.github.malitsplus.shizurunotes.data.Enemy
import com.github.malitsplus.shizurunotes.data.Stepper
import com.github.malitsplus.shizurunotes.data.Section
import com.github.malitsplus.shizurunotes.data.mergeRanges
import com.github.malitsplus.shizurunotes.ui.base.BattleEffectVT
import com.github.malitsplus.shizurunotes.ui.base.ContentRowVT
import com.github.malitsplus.shizurunotes.ui.base.EnemyWaveVT
import com.github.malitsplus.shizurunotes.ui.base.HintTextVT
import com.github.malitsplus.shizurunotes.ui.base.PresetTeamVT
import com.github.malitsplus.shizurunotes.ui.base.RewardGroupVT
import com.github.malitsplus.shizurunotes.ui.base.SectionVT
import com.github.malitsplus.shizurunotes.ui.base.ViewType
import com.github.malitsplus.shizurunotes.data.EnemyWave
import com.github.malitsplus.shizurunotes.data.RewardTotal
import com.github.malitsplus.shizurunotes.data.Tabs
import com.github.malitsplus.shizurunotes.ui.base.RewardTotalVT
import com.github.malitsplus.shizurunotes.ui.base.TabsVT
import com.github.malitsplus.shizurunotes.data.roundNumber
import com.github.malitsplus.shizurunotes.ui.base.enemyStats
import com.github.malitsplus.shizurunotes.ui.base.withStars
import com.github.malitsplus.shizurunotes.ui.base.withTalents
import java.time.LocalDateTime
import java.util.Locale

/***
 * Content of the pages. Empty when the table doesn't exist or has no data
 */
class MasterContent {
    private val db = DBHelper.get()
    private val reward = MasterReward()

    fun getContent(page: ContentPage, id: Int): Content = when (page) {
        ContentPage.CARAVAN_BOARD -> caravanBoard(id)
        ContentPage.CARAVAN_DISH -> caravanDishes()
        ContentPage.LABYRINTH_GUIDE -> MasterLabyrinth(this).guide()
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
        ContentPage.CARAVAN -> caravan()
        ContentPage.CARAVAN_SEASON -> caravanSeason(id)
        ContentPage.CARAVAN_SHOP -> caravanShop(id)
        ContentPage.CARAVAN_BONUS -> caravanBonus(id)
        ContentPage.CARAVAN_TREASURE -> caravanTreasures()
        ContentPage.CARAVAN_BUDDY -> caravanBuddies()
        ContentPage.CLAN_BATTLE -> clanBattles()
        ContentPage.CLAN_BATTLE_PERIOD -> clanBattle(id)
        ContentPage.TOWER -> towerAreas()
        ContentPage.TOWER_AREA -> towerArea(id)
        ContentPage.QUEST -> quests()
        ContentPage.EXPLORATION -> MasterQuest().areas(true).map { questArea(it) }
        ContentPage.QUEST_AREA -> MasterQuest().run { quest.filter { it.areaId == id }.map { drops(it) } }
        ContentPage.SPECIAL_EVENT -> specialEvents()
        ContentPage.DUNGEON -> dungeons()
        ContentPage.SECRET_DUNGEON -> secretDungeons()
        ContentPage.SECRET_DUNGEON_SCHEDULE -> secretDungeon(id)
        ContentPage.LABYRINTH_GUILD -> MasterLabyrinth(this).guild(id)
        ContentPage.LABYRINTH_QUEST -> MasterLabyrinth(this).quest(id)
        ContentPage.LABYRINTH_EVENT -> MasterLabyrinth(this).events()
        ContentPage.LABYRINTH_SIGN -> MasterLabyrinth(this).signs()
        ContentPage.CARAVAN_BOARD, ContentPage.CARAVAN_DISH, ContentPage.LABYRINTH_GUIDE -> emptyList()
    }

    /************************* 심역 퀘스트 **************************/

    private fun talentQuestAreas() = query("SELECT * FROM talent_quest_area_data ORDER BY area_id").map {
        link(it.line("area_name"), "", ContentPage.TALENT_QUEST_AREA, it.int("area_id"), talentId = it.int("talent_id"))
    }

    /** The latest quests first */
    private fun talentQuests(areaId: Int) = query(
        "SELECT q.*, $ENEMY_COLUMNS FROM talent_quest_data q ${enemyJoin("talent_quest", "q.wave_group_id_1")} WHERE q.area_id = $areaId ORDER BY q.quest_id DESC"
    ).groupBy { it.line("quest_name").substringBeforeLast("-") }.entries.mapIndexed { index, (area, quests) ->
        SectionVT(Section(area, isExpanded = index == 0, rows = quests.map {
            link(
                it.line("quest_name"), text(R.string.content_knight_rank_d, it.int("recommended_knight_rank")),
                ContentPage.TALENT_QUEST_DETAIL, it.int("quest_id"), enemyIcon(it)
            )
        }))
    }.let { sections -> total(reward.talentQuest(areaId)) + sections }

    private fun talentQuest(questId: Int) = query(
        "SELECT q.*, a.talent_id FROM talent_quest_data q LEFT JOIN talent_quest_area_data a ON a.area_id = q.area_id WHERE q.quest_id = $questId"
    ).flatMap {
        val rewardGroup = it.int("clear_reward_group")
        header(
            it.line("quest_name"),
            text(R.string.content_knight_rank_d, it.int("recommended_knight_rank")),
            text(R.string.content_stamina_d, it.int("stamina")),
            limitTime(it),
            text(R.string.content_drop_mana_s, number(it.long("drop_gold"))),
            talentId = it.int("talent_id")
        ) + effects("talent_quest_battle_effect", questId, "talent_quest", 43, *IntArray(3) { i -> it.int("wave_group_id_${i + 1}") }) +
                waves("talent_quest", (1..3).map { i -> it.int("wave_group_id_$i") }) +
                rewards(R.string.content_clear_reward, db.getRewardGroup(MasterReward.talentQuestTable(rewardGroup), rewardGroup).rewards)
    }

    /************************* 심연 토벌전 **************************/

    private fun abyssSchedules() = query("SELECT * FROM abyss_schedule ORDER BY start_time DESC").map {
        link(it.line("title"), dates(it), ContentPage.ABYSS_SCHEDULE, it.int("abyss_id"), talentId = it.int("talent_id"), state = listState(it))
    }

    private fun abyssSchedule(abyssId: Int): List<ViewType<*>> {
        val schedule = query("SELECT * FROM abyss_schedule WHERE abyss_id = $abyssId").firstOrNull() ?: return emptyList()
        val quests = query(
            "SELECT q.*, $ENEMY_COLUMNS FROM abyss_quest_data q ${enemyJoin("abyss", "q.wave_group_id")} WHERE q.abyss_id = $abyssId ORDER BY q.difficulty DESC, q.quest_id"
        ).map {
            link(
                it.line("quest_name") + " " + it.int("difficulty"), text(R.string.content_stamina_d, it.int("stamina")),
                ContentPage.ABYSS_QUEST, it.int("quest_id"), enemyIcon(it)
            )
        }
        val bosses = query(
            "SELECT b.*, $ENEMY_COLUMNS FROM abyss_boss_data b ${enemyJoin("abyss", "b.wave_group_id")} WHERE b.abyss_id = $abyssId ORDER BY b.difficulty DESC, b.boss_id"
        ).groupBy { it.int("difficulty") }.flatMap { (_, bosses) ->
            section(text(R.string.content_boss_s, abyssDifficulty(bosses.first())), bosses.map {
                enemyLink(it, text(R.string.content_score_rate_s, rate(it)), ContentPage.ABYSS_BOSS, it.int("boss_id"))
            })
        }
        return header(schedule.line("title"), period(schedule), talentId = schedule.int("talent_id"), state = state(schedule)) + total(reward.abyss(abyssId)) +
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
            enemyName(it), abyssDifficulty(it), limitTime(it), enemyStats(it),
            itemName(2, it.int("boss_ticket_id")) + " ×" + it.int("use_ticket_num"),
            text(R.string.content_score_rate_s, rate(it)),
            it.long("first_clear_score_bonus").takeIf { bonus -> bonus > 0 }
                ?.let { bonus -> text(R.string.content_first_clear_score_s, number(bonus)) },
            iconUrl = enemyIcon(it), talentId = it.int("talent_id"), badge = enemyLevel(it)
        ) + effects("abyss_battle_effect", bossId, "abyss", 47, it.int("wave_group_id")) +
                waves("abyss", listOf(it.int("wave_group_id"))) +
                rewards(R.string.content_clear_reward, db.getRewardGroup("abyss_clear_reward", it.int("clear_reward_group")).rewards)
    }

    private fun abyssQuest(questId: Int) = query(
        "SELECT q.*, s.talent_id FROM abyss_quest_data q LEFT JOIN abyss_schedule s ON s.abyss_id = q.abyss_id WHERE q.quest_id = $questId"
    ).flatMap {
        header(
            it.line("quest_name") + " " + it.int("difficulty"), text(R.string.content_stamina_d, it.int("stamina")), limitTime(it),
            talentId = it.int("talent_id")
        ) +
                effects("abyss_battle_effect", questId, "abyss", 46, it.int("wave_group_id")) +
                waves("abyss", listOf(it.int("wave_group_id"))) +
                rewards(R.string.content_clear_reward, db.getRewardGroup("abyss_clear_reward", it.int("clear_reward_group")).rewards)
    }

    private fun abyssDifficulty(record: ContentRecord) = when (record.int("difficulty")) {
        1 -> "NORMAL"
        2 -> "HARD"
        3 -> "VERY HARD"
        4 -> "EXTREME"
        else -> difficulty(record)
    }

    private fun abyssScore(abyssId: Int) =
        query("SELECT * FROM abyss_score_reward WHERE abyss_id = $abyssId ORDER BY score").flatMap {
            listOf(row(number(it.long("score")))) + rewardRows(rewardData(it, "reward_num_"))
        }

    /************************* 배틀 스타디움 **************************/

    /** Until 2025.06 it had another format, stored in the colosseum tables */
    private fun dome() = schedules("dome_schedule_data", ContentPage.DOME_SCHEDULE) + section(
        text(R.string.content_past_format), schedules("colosseum_schedule_data", ContentPage.COLOSSEUM_SCHEDULE)
    )

    private fun domeSchedule(scheduleId: Int) = scheduleHeader(R.string.title_dome, "dome_schedule_data", scheduleId) + total(reward.dome(scheduleId)) +
            missionLink("dome", ContentPage.DOME_MISSION, scheduleId) +
            query("SELECT * FROM dome_quest_data WHERE schedule_id = $scheduleId ORDER BY difficulty DESC, round_id DESC")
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
                effects("dome_battle_effect", questId, "dome", 44, questId) +
                section(text(R.string.content_challenge), challenges.map { row(withStars("★ " + it.line("description"))) }) +
                rewards(R.string.content_first_clear_reward, db.getRewardGroup("dome_quest_reward", questId).rewards)
    }

    private fun colosseumSchedule(scheduleId: Int) = scheduleHeader(R.string.title_dome, "colosseum_schedule_data", scheduleId) + total(reward.colosseum(scheduleId)) +
            missionLink("colosseum", ContentPage.COLOSSEUM_MISSION, scheduleId) +
            query("SELECT * FROM colosseum_quest_data WHERE schedule_id = $scheduleId ORDER BY difficulty DESC, slot_id DESC")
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
        listOf(row(withStars(rewards.first().line("description")))) + rewardRows(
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
            ORDER BY s.floor_num DESC
            """
        ).map {
            link(it.line("quest_name"), enemyLine(it), ContentPage.MEMORIAL_FLOOR, it.int("floor_num"), enemyIcon(it), badge = enemyLevel(it))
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
        WHERE q.nemesis_id = $nemesisId ORDER BY q.area_level DESC
        """
    ).map {
        link(it.line("quest_name"), enemyLine(it), ContentPage.NEMESIS_QUEST, it.int("quest_id"), enemyIcon(it), badge = enemyLevel(it))
    }.let { quests -> total(reward.nemesis(nemesisId)) + quests }

    private fun mirageQuest(table: String, questId: Int) = query(
        """
        SELECT q.*, d.quest_name, $ENEMY_COLUMNS FROM $table q
        LEFT JOIN ${table}_display d ON d.quest_id = q.quest_id ${enemyJoin("mirage", "q.wave_group_id")} WHERE q.quest_id = $questId
        """
    ).flatMap {
        header(it.line("quest_name"), enemyLine(it), limitTime(it), iconUrl = enemyIcon(it), badge = enemyLevel(it)) +
                effects(
                    "mirage_battle_effect", questId, "mirage", if (table == "mirage_floor_quest") 54 else 55, it.int("wave_group_id")
                ) +
                waves("mirage", listOf(it.int("wave_group_id"))) +
                rewards(R.string.content_clear_reward, db.getRewardGroup("mirage_clear_reward", it.int("clear_reward_group_id")).rewards)
    }

    /************************* 루나의 탑 차원 단층 **************************/

    private fun tdfSchedule(scheduleId: Int): List<ViewType<*>> {
        // The quest table has no schedule_id, schedule 1001 matches 74001xxx
        val from = (scheduleId % 1000 + 74000) * 1000
        val condition = "(q.quest_id BETWEEN $from AND $from + 999 AND q.difficulty > 0 " +
                "OR q.quest_id = (SELECT ex_quest_id FROM tdf_schedule WHERE schedule_id = $scheduleId))"
        val phases = query(
            """
            SELECT q.*, $ENEMY_COLUMNS FROM tdf_quest_data q ${enemyJoin("tdf", "q.wave_group_id")}
            WHERE $condition ORDER BY q.difficulty < 0, q.quest_id / 100, q.quest_id DESC
            """
        ).groupBy { tdfPhase(it) }
        val quests = if (phases.isEmpty()) emptyList() else listOf(TabsVT(Tabs(phases.keys.toList(), phases.values.map { quests ->
            quests.map { enemyLink(it, tdfRisk(it), ContentPage.TDF_QUEST, it.int("quest_id")) }
        })))
        return scheduleHeader(R.string.title_tdf, "tdf_schedule", scheduleId) + total(reward.tdf(scheduleId, condition)) +
                link(text(R.string.content_phase_reward), "", ContentPage.TDF_PHASE, scheduleId) + quests
    }

    private fun tdfQuest(questId: Int) = query(
        "SELECT q.*, $ENEMY_COLUMNS FROM tdf_quest_data q ${enemyJoin("tdf", "q.wave_group_id")} WHERE q.quest_id = $questId"
    ).flatMap {
        header(enemyName(it), tdfPhase(it), tdfRisk(it), limitTime(it), enemyStats(it), iconUrl = enemyIcon(it), badge = enemyLevel(it)) +
                effects("tdf_battle_effect", questId, "tdf", 36, questId) +
                waves("tdf", listOf(it.int("wave_group_id"))) +
                rewards(R.string.content_clear_reward, db.getRewardGroup("quest_reward_data", it.int("reward_group_id")).rewards)
    }

    /** The quest id ends with the phase, 0 and the risk level. The extra phase has a negative difficulty */
    private fun tdfPhase(quest: ContentRecord) = if (quest.int("difficulty") < 0) text(R.string.content_phase_extra)
    else text(R.string.content_phase_d, quest.int("quest_id") / 100 % 10)

    private fun tdfRisk(quest: ContentRecord) =
        if (quest.int("difficulty") < 0) "" else text(R.string.content_risk_s, "★".repeat(quest.int("difficulty")))

    private fun tdfPhases(scheduleId: Int) =
        query("SELECT * FROM tdf_phase_data WHERE schedule_id = $scheduleId ORDER BY phase_num").flatMap {
            section(
                text(R.string.content_phase_d, it.int("phase_num")),
                listOf(row(text(R.string.content_need_clear_d, it.int("need_clear_num")))) + rewardRows(rewardData(it, "reward_num_"))
            )
        }

    /************************* 어드벤처 **************************/

    private fun travel(): List<ViewType<*>> {
        val quests = query(
            """
            SELECT q.*, a.travel_area_name FROM travel_quest_data q
            JOIN travel_area_data a ON a.travel_area_id = q.travel_area_id ORDER BY q.travel_area_id DESC, q.travel_quest_id
            """
        ).groupBy { it.line("travel_area_name") }.flatMap { (area, quests) ->
            section(area, quests.map {
                link(it.line("travel_quest_name"), travelCondition(it).joinToString(" · "), ContentPage.TRAVEL_QUEST, it.int("travel_quest_id"))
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
            .map { id -> RewardData(MasterReward.EX_EQUIPMENT, id, 0, 0) }
        val sub = query("SELECT * FROM travel_quest_sub_reward WHERE travel_quest_id = $questId ORDER BY id")
            .map { reward -> RewardData(reward.int("reward_type"), reward.int("reward_id"), 0, 0) }
        header(it.line("travel_quest_name"), *travelCondition(it).toTypedArray()) +
                rewards(R.string.content_main_reward, main) + rewards(R.string.content_sub_reward, sub)
    }

    private fun travelCost() = mergeRanges(
        query("SELECT * FROM travel_decrease_time_cost ORDER BY count").map { it.int("count") to it.int("cost") }
    ).map { (counts, cost) -> row(text(R.string.content_count_d1_d2, counts.first, counts.last), number(cost.toLong())) }

    /************************* 캐러밴 **************************/

    private fun caravan(): List<ViewType<*>> {
        val seasons = query("SELECT * FROM caravan_schedule ORDER BY season_id DESC").map {
            link(text(R.string.content_season_d, it.int("season_id")), dates(it), ContentPage.CARAVAN_SEASON, it.int("season_id"), state = listState(it))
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
        val season = query("SELECT * FROM caravan_schedule WHERE season_id = $seasonId").firstOrNull() ?: return Content()
        val shortcuts = query("SELECT * FROM caravan_shortcut").associateBy { it.int("shortcut_id") }
        val shortcutCost = shortcuts.values.firstOrNull()?.long("cost") ?: 0
        val miles = query("SELECT * FROM caravan_mile_block_reward").associate { it.int("id") to it.long("count") }
        val steppers = caravanSteppers(season, miles)

        fun node(block: CaravanBlock, reference: Int, row: ContentRecord?, name: String = ""): MapNode {
            val rank = block.rank(reference)
            val shortcut = shortcuts[row?.int("block_id")]
            return MapNode(
                row?.int("block_id") ?: 0,
                // The y axis points up
                row?.int("position_x") ?: 0, -(row?.int("position_y") ?: 0),
                block.symbol, Color.parseColor(block.color),
                (1..4).map { row?.int("next_$it") ?: 0 }.filter { it != 0 },
                name.ifEmpty { text(block.title) + if (rank > 0) " RANK $rank" else "" },
                listOf(
                    when (block) {
                        CaravanBlock.DISH -> text(R.string.caravan_dish_text_d, season.int("limit_caravan_dish_by_type"))
                        CaravanBlock.BOOTS -> if (row == null) text(R.string.caravan_boots_text) else text(R.string.caravan_boots_d, reference)
                        else -> block.description?.let { text(it) }.orEmpty()
                    },
                    if (row == null || block == CaravanBlock.GOAL) "" else text(R.string.content_distance_d, row.int("distance_to_goal"))
                ).filter { it.isNotEmpty() }.joinToString("\n"),
                caption = when {
                    block == CaravanBlock.BOOTS -> "+$reference"
                    block == CaravanBlock.MILE -> number(miles[rank] ?: 0)
                    rank > 0 -> "★".repeat(rank)
                    else -> ""
                },
                iconUrl = block.iconUrl(reference),
                baseUrl = block.baseUrl(reference),
                rank = rank,
                shortcut = shortcut?.int("end_point_block_id") ?: 0,
                stepper = if (block == CaravanBlock.SHORTCUT) mileStepper(listOf("")) { shortcut?.long("cost") ?: shortcutCost }
                else steppers[block]?.invoke()?.also { if (rank > 0) it.selected = rank - 1 }
            )
        }

        val nodes = query(
            """
            SELECT m.*, l.position_x, l.position_y FROM caravan_map m
            JOIN caravan_map_layout l ON l.block_id = m.block_id
            WHERE m.season_id = $seasonId ORDER BY m.type <> 1, m.block_id
            """
        ).map { node(CaravanBlock.of(it.int("type")), it.int("reference_id"), it) }
        val legend = CaravanBlock.values().filter { it != CaravanBlock.UNKNOWN }.groupBy { it.isBasic }.map { (isBasic, blocks) ->
            text(if (isBasic) R.string.caravan_basic_blocks else R.string.caravan_special_blocks) to blocks.map {
                node(it, if (it == CaravanBlock.TREASURE) TREASURE_REFERENCE else 1, null, text(it.title))
            }
        }
        return if (nodes.isEmpty()) Content() else Content(map = NodeMap(nodes, 64, 64, legend = legend))
    }

    /** Values of the cells. New steppers each time, as they remember the selection */
    private fun caravanSteppers(season: ContentRecord, miles: Map<Int, Long>): Map<CaravanBlock, () -> Stepper> {
        val treasures = query(
            """
            SELECT r.odds_id % 10 AS rank, t.id, t.name, r.reward_count FROM caravan_treasure_block_real r
            JOIN caravan_treasure t ON t.id = r.reward_id ORDER BY t.rarity DESC, t.id, r.reward_count
            """
        ).groupBy { it.int("rank") }
        val capsule = query("SELECT * FROM caravan_gacha_block_lineup").firstOrNull()
        val events = query("SELECT * FROM caravan_event_effect WHERE event_id < $SPECIAL_EVENTS ORDER BY event_id")
            .mapNotNull { caravanEvent(it) }.distinct().joinToString("\n") { "• $it" }
        val rankNames = (1..3).map { "RANK $it" }
        return mapOf(
            CaravanBlock.MILE to { mileStepper(rankNames) { miles[it + 1] ?: 0 } },
            CaravanBlock.TREASURE to {
                Stepper("", rankNames, { text(R.string.caravan_treasure_pool) }, pictures = { index ->
                    treasures[index + 1].orEmpty().groupBy { it.int("id") }.map { (id, same) ->
                        Picture(
                            Statics.CARAVAN_TREASURE_URL.format(id), same.first().line("name"),
                            "×" + range(same.minOf { it.int("reward_count") }, same.maxOf { it.int("reward_count") })
                        )
                    }
                })
            },
            CaravanBlock.EVENT to { Stepper("", listOf(""), { "" }, { events }) },
            CaravanBlock.CAPSULE to {
                val costs = listOf("normal", "rare", "premium").map { capsule?.long("${it}_gacha_cost") ?: 0 }
                val names = listOf(R.string.caravan_capsule_normal, R.string.caravan_capsule_rare, R.string.caravan_capsule_premium)
                mileStepper(names.map { text(it) }) { costs[it] }.apply { selected = 0 }
            },
            CaravanBlock.GAME to {
                Stepper(
                    FRUIT_GAME, listOf(text(R.string.caravan_game_normal), text(R.string.caravan_game_rival)),
                    { FRUIT_GAME_MAX[it].let { (miles, boxes) -> text(R.string.caravan_game_max_s_d, number(miles), boxes) } },
                    { text(R.string.caravan_game_skip_s, number(season.long("minigame_retire_reward_count"))) }, itemIcon(MILE_ITEM)
                ).apply { selected = 0 }
            }
        )
    }

    /** The descriptions in the table are only names, null = unknown effect */
    private fun caravanEvent(event: ContentRecord): String? {
        val value = event.int("effect_value")
        return when (event.int("effect_type")) {
            1 -> text(R.string.caravan_event_dish_d, value)
            2 -> text(R.string.caravan_event_dice_d, value)
            3 -> text(R.string.caravan_event_turn)
            4 -> text(R.string.caravan_event_miles_d, value)
            5 -> text(R.string.caravan_event_game_d, value)
            6 -> text(R.string.caravan_event_shop)
            else -> null
        }
    }

    /** All costs in the caravan are miles, which only exist there */
    private fun mileStepper(labels: List<String>, miles: (Int) -> Long) = Stepper(
        "", labels, { if (miles(it) == 0L) text(R.string.caravan_free) else text(R.string.caravan_miles_s, number(miles(it))) }, iconUrl = itemIcon(MILE_ITEM)
    )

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
            row(caravanReward(it), text(R.string.content_early_s, range(it.int("early_from"), it.int("early_to"))), caravanIcon(it))
        }
    ) + section(
        text(R.string.content_rival_bonus),
        query("SELECT * FROM caravan_rival_bonus WHERE season_id = $seasonId ORDER BY id").map {
            row(
                caravanReward(it),
                listOf(it.line("label_text"), text(R.string.content_rival_distance_s, range(it.int("distance_from"), it.int("distance_to"))))
                    .filter { text -> text.isNotEmpty() }.joinToString("\n"),
                caravanIcon(it)
            )
        }
    )

    private fun caravanIcon(reward: ContentRecord) = when (reward.int("reward_type")) {
        22 -> Statics.CARAVAN_TREASURE_URL.format(reward.int("reward_id"))
        23 -> Statics.CARAVAN_DISH_URL.format(reward.int("reward_id"))
        else -> null
    }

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

    private fun caravanTreasures(): List<ViewType<*>> {
        val coin = query("SELECT coin_id FROM caravan_schedule ORDER BY season_id DESC").firstOrNull()?.int("coin_id") ?: 0
        return query("SELECT * FROM caravan_treasure ORDER BY rarity DESC, id")
            .groupBy { it.int("rarity") }.values.mapIndexed { index, treasures ->
                // The names of a rarity start with the same word, and all have the same value
                val first = treasures.first()
                val value = row(
                    text(R.string.caravan_coins_s, number(first.long("value"))),
                    text(R.string.caravan_reset_coins_s, number(first.long("reset_value"))), itemIcon(coin)
                )
                SectionVT(Section(first.line("name").substringBefore(' '), isExpanded = index == 0, rows = listOf(value) + treasures.map {
                    row(it.line("name"), it.text("description"), Statics.CARAVAN_TREASURE_URL.format(it.int("id")))
                }))
            }
    }

    private fun caravanDishes(): Content {
        val dishes = query("SELECT * FROM caravan_dish ORDER BY dish_id").groupBy({ it.int("category") }) {
            row(
                it.line("name"),
                listOf(it.line("effect_description"), it.line("sub_effect_description")).filter { text -> text != NO_EFFECT }
                    // Color tags of the game
                    .joinToString("\n").replace(Regex("""\[[0-9A-F,]*]|\[-]"""), "").trim(),
                Statics.CARAVAN_DISH_URL.format(it.int("dish_id"))
            )
        }.toSortedMap()
        if (dishes.isEmpty()) return Content()
        val names = listOf(R.string.caravan_dish_move, R.string.caravan_dish_support, R.string.caravan_dish_special)
        return Content(filters = listOf(text(R.string.content_all) to dishes.values.flatten()) +
                dishes.map { (category, rows) -> (names.getOrNull(category - 1)?.let { text(it) } ?: "$category") to rows })
    }

    private fun caravanBuddies() = query("SELECT * FROM caravan_buddy ORDER BY buddy_id").map {
        row(
            it.line("name"),
            it.line("description").replace("{0}", it.text("effect_value_1")).replace("{1}", it.text("effect_value_2")),
            unitIcon(it.int("unit_id"))
        )
    }

    /************************* 클랜전 **************************/

    private fun clanBattles(): List<ViewType<*>> {
        val waves = query("SELECT * FROM clan_battle_2_map_data ORDER BY phase").groupBy { it.int("clan_battle_id") }.mapValues { (_, phases) -> phases.first().waves() }
        val bosses = query(
            """
            SELECT w.wave_group_id, e.name 'enemy_name', u.prefab_id 'enemy_prefab_id' FROM wave_group_data w
            JOIN ${db.enemyParameter} e ON e.enemy_id = w.enemy_id_1
            JOIN unit_enemy_data u ON u.unit_id = e.unit_id
            WHERE w.wave_group_id IN (${waves.values.flatten().joinToString()})
            """
        ).associateBy { it.int("wave_group_id") }
        return db.getClanBattlePeriod().orEmpty().map { period ->
            PictureGridVT(PictureGrid(
                period.periodText, waves[period.clanBattleId].orEmpty().mapNotNull { bosses[it] }.map { Picture(enemyIcon(it), it.line("enemy_name"), "") },
                ContentLink(ContentPage.CLAN_BATTLE_PERIOD, period.clanBattleId, period.periodText),
                listState(period.startTime, period.endTime), period.zodiacImage
            ))
        }
    }

    private fun clanBattle(clanBattleId: Int): List<ViewType<*>> {
        val period = db.getClanBattlePeriod()?.find { it.clanBattleId == clanBattleId } ?: return emptyList()
        // Several laps can have the same bosses
        val phases = query("SELECT * FROM clan_battle_2_map_data WHERE clan_battle_id = $clanBattleId ORDER BY phase")
            .map { it.int("phase") to it.waves() }.distinct()
        return header(
            period.periodText, Format.period(period.startTime, period.endTime),
            state = ScheduleState.of(period.startTime, period.endTime, LocalDateTime.now())
        ) + hardestTab(phases.map { (phase, waves) ->
            text(R.string.tab_phase) + phase to waves.mapNotNull { db.getWaveGroupData(it) }.map { EnemyWaveVT(EnemyWave("", it.getWaveGroup(true))) }
        })
    }

    private fun ContentRecord.waves() = (1..5).map { int("wave_group_id_$it") }.filter { it != 0 }

    /************************* 루나의 탑 **************************/

    private fun towerAreas(): List<ViewType<*>> {
        val schedules = query("SELECT * FROM tower_schedule").associateBy { it.int("max_tower_area_id") }
        // The boss has the most HP
        return query(
            """
            SELECT a.*, u.prefab_id 'enemy_prefab_id', MAX(e.hp) FROM (
                SELECT tower_area_id, max_floor_num,
                1 + IFNULL((SELECT MAX(max_floor_num) FROM tower_area_data b WHERE b.tower_area_id < t.tower_area_id), 0) 'min_floor_num' FROM tower_area_data t
            ) a
            LEFT JOIN tower_enemy_parameter e ON e.enemy_id BETWEEN $TOWER_ENEMY + a.min_floor_num * 100 AND $TOWER_ENEMY + a.max_floor_num * 100 + 99
            LEFT JOIN unit_enemy_data u ON u.unit_id = e.unit_id
            GROUP BY a.tower_area_id ORDER BY a.tower_area_id DESC
            """
        ).map { area ->
            val schedule = schedules[area.int("tower_area_id")]
            link(
                text(R.string.tower_floor_from_d1_to_d2, area.int("min_floor_num"), area.int("max_floor_num")),
                schedule?.let { text(R.string.text_open, date(it, "start_time")) }.orEmpty(),
                ContentPage.TOWER_AREA, area.int("tower_area_id"), enemyIcon(area), state = schedule?.let { listState(it) }
            )
        }
    }

    private fun towerArea(areaId: Int): List<ViewType<*>> {
        val floors = query("SELECT floor_num, wave_group_id FROM tower_quest_data WHERE tower_area_id = $areaId ORDER BY floor_num DESC")
            .map { text(R.string.tower_d_floor, it.int("floor_num")) to it.int("wave_group_id") }
        val ex = query("SELECT floor_num, wave_group_id FROM tower_ex_quest_data WHERE tower_area_id = $areaId")
            .map { text(R.string.tower_d_floor_ex, it.int("floor_num")) to it.int("wave_group_id") }
        val cloister = query(
            "SELECT c.* FROM tower_cloister_quest_data c JOIN tower_area_data a ON a.cloister_quest_id = c.tower_cloister_quest_id WHERE a.tower_area_id = $areaId"
        ).flatMap { record -> (1..3).map { text(R.string.content_wave_d, it) to record.int("wave_group_id_$it") } }.filter { it.second != 0 }

        val enemyIds = query("SELECT * FROM tower_wave_group_data WHERE wave_group_id IN (${(ex + floors + cloister).joinToString { it.second.toString() }})")
            .associate { wave -> wave.int("wave_group_id") to (1..5).map { wave.int("enemy_id_$it") }.filter { it != 0 } }
        val enemies = db.getTowerEnemy(enemyIds.values.flatten()).orEmpty().associate { it.enemy.enemyId to it.enemy }
        fun waves(waves: List<Pair<String, Int>>) = waves.map { (title, id) -> wave(title, id, enemyIds[id].orEmpty().mapNotNull { enemies[it] }) }
        return waves(ex + floors) + section(text(R.string.tower_cloister), waves(cloister))
    }

    /************************* 퀘스트 **************************/

    private fun quests() = listOf(TabsVT(MasterQuest().areas(false).groupBy { it.questType }.toSortedMap().let { types ->
        Tabs(types.keys.map { it.description().trim() }, types.values.map { areas -> areas.map { questArea(it) } })
    }))

    private fun questArea(area: QuestArea) = link(
        area.areaName, area.startTimeStr, ContentPage.QUEST_AREA, area.areaId,
        state = ScheduleState.UPCOMING.takeIf { area.startTime.isAfter(LocalDateTime.now()) }
    )

    /************************* 특별 이벤트 **************************/

    private fun specialEvents(): List<ViewType<*>> {
        // Some servers have neither or only the first event
        val count = db.getSpecialEventCount()
        val kaiser = if (count < 1) emptyList() else
            db.getKaiserEvent().orEmpty().mapNotNull { it.getKaiserBattle() } + db.getKaiserSpecial().orEmpty().mapNotNull { it.getKaiserBattle() }
        val legion = if (count < 2) emptyList() else
            db.getLegionEvent().orEmpty().mapNotNull { it.getLegionBattle() } + db.getLegionSpecial().orEmpty().mapNotNull { it.getLegionBattle() }
        return (kaiser + legion).flatMap { battle ->
            listOfNotNull(
                wave(battle.name, 0, battle.enemy),
                PictureGridVT(PictureGrid(
                    text(R.string.special_event_members), battle.charaList.map { Picture(Statics.ICON_URL.format(it + 30), reward.itemName(1, it), "") }
                )).takeIf { battle.charaList.isNotEmpty() }
            )
        }
    }

    /************************* 던전 **************************/

    private fun dungeons() = db.getDungeons().orEmpty().groupBy { it.dungeonAreaId }.values.flatMap { bosses ->
        header(bosses.first().dungeonName, bosses.first().description) + bosses.map { wave(it.modeText, it.waveGroupId, it.dungeonBoss) }
    }

    private fun secretDungeons() = db.getSecretDungeonPeriods().orEmpty().map {
        link(it.title, secretDungeonTimes(it), ContentPage.SECRET_DUNGEON_SCHEDULE, it.dungeonAreaId, state = listState(it.startTime, it.endTime))
    }

    private fun secretDungeonTimes(period: SecretDungeonPeriod) =
        listOfNotNull(period.teaserTimeStringStr.takeIf { period.isBeforeTeaser }, period.startTimeStringStr, period.endTimeStringStr).joinToString("\n")

    private fun secretDungeon(areaId: Int): List<ViewType<*>> {
        val period = db.getSecretDungeonPeriods()?.find { it.dungeonAreaId == areaId } ?: return emptyList()
        val floors = db.getSecretDungeons(areaId).orEmpty().groupBy({ it.difficulty }) {
            wave(text(R.string.secret_dungeon_floor, it.floor), it.waveGroupId, it.dungeonBoss)
        }.toSortedMap()
        return header(
            period.title, secretDungeonTimes(period), state = ScheduleState.of(period.startTime, period.endTime, LocalDateTime.now())
        ) + hardestTab(floors.map { (difficulty, waves) -> text(R.string.content_difficulty_d, difficulty) to waves })
    }

    /** Tabs from easy to hard, the last one is shown first */
    private fun hardestTab(tabs: List<Pair<String, List<ViewType<*>>>>): List<ViewType<*>> =
        if (tabs.isEmpty()) emptyList()
        else listOf(TabsVT(Tabs(tabs.map { it.first }, tabs.map { it.second }).apply { selected = tabs.lastIndex }))

    private fun wave(title: String, waveGroupId: Int, enemies: List<Enemy>) =
        EnemyWaveVT(EnemyWave(title, WaveGroup(waveGroupId = waveGroupId).apply { enemyList = enemies }))

    /************************* Shared **************************/

    internal fun query(sql: String) = db.getContentRecords(sql)

    internal fun text(id: Int, vararg args: Any): String = if (args.isEmpty()) I18N.getString(id) else I18N.getString(id, *args)

    internal fun number(value: Long) = Format.number(value)

    internal fun row(title: CharSequence, subtitle: String = "", iconUrl: String? = null, talentId: Int = 0) =
        ContentRowVT(ContentRow(withStars(title), withStars(subtitle, R.dimen.star_inline_small), iconUrl, null, talentIcon(talentId), UnitBasic.talentName(talentId)))

    internal fun total(total: RewardTotal?): List<ViewType<*>> = listOfNotNull(total?.let { RewardTotalVT(it) })

    internal fun enemyLink(record: ContentRecord, subtitle: String, page: ContentPage, id: Int) = link(
        enemyName(record), listOf(subtitle, enemyStats(record)).filter { it.isNotEmpty() }.joinToString("\n"), page, id, enemyIcon(record),
        badge = enemyLevel(record), linkTitle = record.line("enemy_name")
    )

    internal fun link(
        title: CharSequence, subtitle: String, page: ContentPage, id: Int, iconUrl: String? = null, iconRes: Int = 0,
        talentId: Int = 0, state: ScheduleState? = null, badge: String = "", linkTitle: String = title.toString()
    ) = ContentRowVT(
        ContentRow(
            withStars(title), withStars(subtitle, R.dimen.star_inline_small), iconUrl, ContentLink(page, id, linkTitle),
            if (iconRes == 0) talentIcon(talentId) else iconRes, UnitBasic.talentName(talentId), state, badge
        )
    )

    /** Title block of a page */
    internal fun header(
        title: CharSequence, vararg lines: String?, iconUrl: String? = null, talentId: Int = 0, state: ScheduleState? = null, badge: String = ""
    ): List<ViewType<*>> = listOf(
        ContentRowVT(
            ContentRow(
                withStars(title), withStars(lines.filterNot { it.isNullOrEmpty() }.joinToString("\n"), R.dimen.star_inline_small), iconUrl, null,
                talentIcon(talentId), UnitBasic.talentName(talentId), state, badge
            ), R.layout.item_content_card
        )
    )

    private fun scheduleHeader(title: Int, table: String, scheduleId: Int): List<ViewType<*>> =
        query("SELECT * FROM $table WHERE schedule_id = $scheduleId").flatMap { header(text(title), period(it), state = state(it)) }

    /** No title when rows is empty */
    internal fun section(title: String, rows: List<ViewType<*>>): List<ViewType<*>> =
        if (rows.isEmpty()) rows else listOf(HintTextVT(title)) + rows

    private fun schedules(table: String, page: ContentPage) = query("SELECT * FROM $table ORDER BY start_time DESC").map {
        link(dates(it), "", page, it.int("schedule_id"), state = listState(it))
    }

    private fun date(record: ContentRecord, column: String) = record.time(column)?.let { Format.date(it) }.orEmpty()

    private fun period(record: ContentRecord, format: (LocalDateTime, LocalDateTime) -> String): String {
        return format(record.time("start_time") ?: return "", record.time("end_time") ?: return "")
    }

    /** In lists */
    private fun dates(record: ContentRecord) = period(record) { start, end -> Format.dates(start, end) }

    /** At the top of a page */
    private fun period(record: ContentRecord) = period(record) { start, end -> Format.period(start, end) }

    private fun state(record: ContentRecord): ScheduleState? {
        val start = record.time("start_time") ?: return null
        val end = record.time("end_time") ?: return null
        return ScheduleState.of(start, end, LocalDateTime.now())
    }

    /** Most schedules in a list have ended, these get no chip */
    private fun listState(record: ContentRecord) = state(record).takeIf { it != ScheduleState.ENDED }

    private fun listState(start: LocalDateTime, end: LocalDateTime) =
        ScheduleState.of(start, end, LocalDateTime.now()).takeIf { it != ScheduleState.ENDED }

    private fun difficulty(record: ContentRecord) = text(R.string.content_difficulty_d, record.int("difficulty"))

    internal fun limitTime(record: ContentRecord) = text(R.string.content_limit_time_d, record.int("limit_time"))

    private fun rate(record: ContentRecord) = rate(record.text("score_rate").toDoubleOrNull() ?: 0.0)

    private fun rate(value: Double) = "%.1f".format(Locale.US, value).removeSuffix(".0")

    /** No upper limit when to is -1 */
    private fun range(from: Int, to: Int) = when (to) {
        from -> from.toString()
        -1 -> text(R.string.content_or_more_d, from)
        else -> "$from ~ $to"
    }

    /** For the parameters see [MasterBattleEffect.getEffects] */
    private fun effects(table: String, questId: Int, prefix: String, contentType: Int, vararg targets: Int): List<ViewType<*>> =
        effects(MasterBattleEffect().getEffects(table, questId, prefix, contentType, targets.toList()))

    internal fun effects(result: MasterBattleEffect.Result): List<ViewType<*>> {
        return section(text(R.string.content_battle_effect), result.effects.map { BattleEffectVT(it) }) +
                section(text(R.string.content_effect_values), result.others.map { row(it) })
    }

    internal fun waves(prefix: String, waveGroupIds: List<Int>): List<ViewType<*>> =
        section(text(R.string.content_enemy), waveGroupIds.filter { it != 0 }.mapNotNull { db.getWaveGroup(prefix, it) }.let { waves ->
            waves.mapIndexed { index, wave ->
                EnemyWaveVT(EnemyWave(if (waves.size > 1) text(R.string.content_wave_d, index + 1) else "", wave))
            }
        })

    private fun rewards(title: Int, rewards: List<RewardData>) = section(text(title), rewardRows(rewards))

    private fun rewardRows(rewards: List<RewardData>): List<ViewType<*>> = rewards.chunked(5).map { RewardGroupVT(RewardGroup(it)) }

    private fun rewardData(record: ContentRecord, countPrefix: String) = reward.wide(record, countPrefix)

    internal fun rewardRow(record: ContentRecord, subtitle: String): ViewType<*> {
        val type = record.int("reward_type")
        val id = record.int("reward_id")
        return row(itemName(type, id), subtitle, RewardData(type, id, 0, 0).rewardIcon)
    }

    internal fun itemName(rewardType: Int, id: Int) = reward.itemName(rewardType, id)

    private fun itemIcon(itemId: Int) = Statics.itemIconUrl(itemId)

    internal fun unitIcon(unitId: Int) = Statics.ICON_URL.format(unitId + 30)

    private fun talentIcon(talentId: Int) = if (talentId in 1..5) UnitBasic.TALENT_ICONS[talentId] else 0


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

    private fun enemyName(record: ContentRecord) = withTalents(record.line("enemy_name"), db.getWeakTalents(record.int("first_enemy_id")))

    private fun enemyLevel(record: ContentRecord) = record.int("enemy_level").takeIf { it > 0 }?.let { text(R.string.enemy_level_badge_d, it) }.orEmpty()

    internal fun enemyStats(record: ContentRecord): String {
        val hp = record.long("enemy_hp")
        val defences = listOf("enemy_def", "enemy_magic_def").map { record.int(it) }
        return when {
            hp == 0L -> ""
            // The parts of the enemy have the defence
            defences.all { it == 0 } -> text(R.string.enemy_hp_s, roundNumber(hp))
            else -> enemyStats(hp, defences.take(1), defences.drop(1))
        }
    }

    /** For titles that are not the name of the enemy */
    private fun enemyLine(record: ContentRecord) = record.line("enemy_name") + "\n" + enemyStats(record)

    internal fun enemyIcon(record: ContentRecord): String? = when (val prefabId = record.int("enemy_prefab_id")) {
        0 -> null
        in 100000..199999 -> Statics.SHADOW_ICON_URL.format(prefabId + 30)
        else -> Statics.ICON_URL.format(prefabId)
    }

    internal companion object {
        /** Floor 1 of the tower has the enemies from 710000101 on */
        const val TOWER_ENEMY = 710000000

        /** Events from this id on only happen in special cells */
        const val SPECIAL_EVENTS = 100
        const val TREASURE_REFERENCE = 10003
        const val NO_EFFECT = "없음"
        const val FRUIT_GAME = "후르츠 캐치"

        /** Miles and boxes when everything is caught, added up from ccc_scenario. With a rival the drops of dodged attacks are included */
        val FRUIT_GAME_MAX = listOf(1850L to 3, 2965L to 5)
        const val MILE_ITEM = 99007
        const val ENEMY_COLUMNS = "e.name 'enemy_name', e.level 'enemy_level', u.prefab_id 'enemy_prefab_id', " +
                "e.enemy_id 'first_enemy_id', e.hp 'enemy_hp', e.def 'enemy_def', e.magic_def 'enemy_magic_def'"
    }
}
