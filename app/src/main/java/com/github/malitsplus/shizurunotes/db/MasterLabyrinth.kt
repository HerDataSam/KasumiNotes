package com.github.malitsplus.shizurunotes.db

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.Statics
import com.github.malitsplus.shizurunotes.data.AlphaEnhance
import com.github.malitsplus.shizurunotes.data.Content
import com.github.malitsplus.shizurunotes.data.ContentLink
import com.github.malitsplus.shizurunotes.data.ContentPage
import com.github.malitsplus.shizurunotes.data.LabyrinthQuest
import com.github.malitsplus.shizurunotes.data.MapNode
import com.github.malitsplus.shizurunotes.data.NodeMap
import com.github.malitsplus.shizurunotes.data.Picture
import com.github.malitsplus.shizurunotes.data.PictureGrid
import com.github.malitsplus.shizurunotes.data.PointReward
import com.github.malitsplus.shizurunotes.data.Relic
import com.github.malitsplus.shizurunotes.data.RelicSeries
import com.github.malitsplus.shizurunotes.data.RewardData
import com.github.malitsplus.shizurunotes.data.Section
import com.github.malitsplus.shizurunotes.data.SkillEffect
import com.github.malitsplus.shizurunotes.data.SkillNode
import com.github.malitsplus.shizurunotes.data.SkillStep
import com.github.malitsplus.shizurunotes.data.SkillTree
import com.github.malitsplus.shizurunotes.data.Tabs
import com.github.malitsplus.shizurunotes.data.roundNumber
import com.github.malitsplus.shizurunotes.data.shortNumber
import com.github.malitsplus.shizurunotes.ui.base.PictureGridVT
import com.github.malitsplus.shizurunotes.ui.base.SectionVT
import com.github.malitsplus.shizurunotes.ui.base.TabsVT
import com.github.malitsplus.shizurunotes.ui.base.ViewType

/***
 * 여명계 라비린스
 * @param page helpers shared with the other content
 */
class MasterLabyrinth(private val page: MasterContent = MasterContent()) {

    /************************* Relics **************************/

    fun relics(): List<Relic> = page.query(
        """
        SELECT r.*, s.relic_mark_title, g.guild_name FROM labyrinth_relic r
        LEFT JOIN labyrinth_relic_mark_series s ON s.relic_mark_id = r.relic_mark_id
        LEFT JOIN labyrinth_enter_reward e ON e.reward_type = $RELIC AND e.reward_id = r.relic_id
        LEFT JOIN labyrinth_enter_guild g ON g.reward_group_id = e.reward_group_id OR g.add_relic_id = r.relic_id
        GROUP BY r.relic_id ORDER BY r.relic_id
        """
    ).map {
        Relic(
            it.int("relic_id"), it.line("name"), it.int("rarity"), it.int("relic_mark_id"), it.line("relic_mark_title"), it.int("relic_mark_count"),
            it.long("price"), it.int("first_acquisition_jewel"), lines(it, "effect_description"), it.line("description"),
            guildName(it), Statics.LABYRINTH_RELIC_URL.format(it.int("relic_id"))
        )
    }

    fun series(): List<RelicSeries> {
        val effects = page.query("SELECT * FROM labyrinth_relic_mark_effect ORDER BY trigger_count").groupBy({ it.int("relic_mark_id") }) {
            // The number is on the chip
            it.int("trigger_count") to lines(it, "description").substringAfter("이상:").trim()
        }
        return page.query("SELECT * FROM labyrinth_relic_mark_series ORDER BY relic_mark_id").map {
            val id = it.int("relic_mark_id")
            RelicSeries(id, it.line("relic_mark_title"), lines(it, "series_description"), effects[id].orEmpty())
        }
    }

    /************************* Guide **************************/

    private val enemies by lazy {
        page.query("SELECT ${MasterContent.ENEMY_COLUMNS} FROM labyrinth_enemy_parameter e LEFT JOIN unit_enemy_data u ON u.unit_id = e.unit_id")
            .associateBy { it.int("first_enemy_id") }
    }

    /** One list for each difficulty */
    fun guide(): Content {
        val difficulties = page.query("SELECT * FROM labyrinth_difficulty_data ORDER BY difficulty")
        if (difficulties.isEmpty()) return Content()
        val waves = page.query("SELECT q.*, w.* FROM labyrinth_quest_data q JOIN labyrinth_wave_group_data w ON w.wave_group_id = q.wave_group_id ORDER BY q.quest_id")
            .associate { record -> record.int("quest_id") to (record to (1..5).mapNotNull { enemies[record.int("enemy_id_$it")] }) }
        val quests = waves.map { (id, wave) -> LabyrinthQuest(id, wave.first.int("quest_type"), wave.first.int("reward_id"), wave.second.maxOf { it.int("enemy_level") }) }
        // Most battles are the same for all difficulties
        val rows = mutableMapOf<Int, ViewType<*>>()
        fun row(quest: LabyrinthQuest) = rows.getOrPut(quest.id) { questRow(quest, waves.getValue(quest.id).second) }
        val guilds = PictureGridVT(PictureGrid(page.text(R.string.labyrinth_guild), page.query("SELECT * FROM labyrinth_enter_guild ORDER BY guild_id").map {
            val name = it.line("guild_name")
            Picture(page.unitIcon(it.int("guild_master_id")), name, name, ContentLink(ContentPage.LABYRINTH_GUILD, it.int("guild_id"), name))
        }))
        val hiddenEnemies = page.query("SELECT * FROM labyrinth_difficulty_enemy_data").associate { record ->
            record.int("difficulty") to (1..5).map { record.int("enemy_id_$it") }.filter { it != 0 }
        }
        return Content(filters = difficulties.map { record ->
            val difficulty = record.int("difficulty")
            val areas = LabyrinthQuest.ofDifficulty(quests, difficulty).groupBy { it.area }.toSortedMap()
            page.text(R.string.content_difficulty_d, difficulty) to listOf(guilds) +
                    page.link(page.text(R.string.labyrinth_events), "", ContentPage.LABYRINTH_EVENT, 0) +
                    page.link(page.text(R.string.labyrinth_signs), "", ContentPage.LABYRINTH_SIGN, 0) +
                    SectionVT(Section(page.text(R.string.labyrinth_difficulty_effects), isExpanded = false, rows = page.effects(
                        MasterBattleEffect().getEffects("labyrinth_difficulty_effect", difficulty, "labyrinth", 0, emptyList(), hiddenEnemies[difficulty].orEmpty())
                    ))) +
                    page.section(page.text(R.string.labyrinth_map), listOf(TabsVT(Tabs(
                        areas.map { (area, quests) ->
                            page.text(if (quests.any { it.type == LabyrinthQuest.BOSS }) R.string.labyrinth_area_boss_d else R.string.labyrinth_area_d, area)
                        },
                        areas.values.map { areaRows(it, ::row) }
                    ))))
        })
    }

    private fun areaRows(quests: List<LabyrinthQuest>, row: (LabyrinthQuest) -> ViewType<*>): List<ViewType<*>> {
        val byType = quests.groupBy({ it.type }, row)
        return listOf(3, 2, 1).filter { it in byType }.map { type ->
            SectionVT(Section(typeName(type), isExpanded = type != 1, rows = byType.getValue(type)))
        }
    }

    /** A single strong enemy with its values, or the icons of all enemies */
    private fun questRow(quest: LabyrinthQuest, enemies: List<ContentRecord>): ViewType<*> {
        val strongest = enemies.maxBy { it.long("enemy_hp") }
        val isBoss = enemies.all { it === strongest || it.long("enemy_hp") * 5 < strongest.long("enemy_hp") }
        if (isBoss) return page.enemyLink(strongest, "", ContentPage.LABYRINTH_QUEST, quest.id)
        return PictureGridVT(PictureGrid("", enemies.map {
            Picture(page.enemyIcon(it), it.line("enemy_name"), page.text(R.string.enemy_hp_s, roundNumber(it.long("enemy_hp"))))
        }, ContentLink(ContentPage.LABYRINTH_QUEST, quest.id, page.text(R.string.labyrinth_area_d, quest.area) + " · " + typeName(quest.type))))
    }

    private fun typeName(type: Int) = TYPE_NAMES.getOrElse(type - 1) { "$type" }

    fun quest(questId: Int): List<ViewType<*>> = page.query("SELECT * FROM labyrinth_quest_data WHERE quest_id = $questId").flatMap {
        page.header(
            page.text(R.string.labyrinth_area_d, LabyrinthQuest(questId, 0, 0, 0).area) + " · " + typeName(it.int("quest_type")),
            page.limitTime(it), page.text(R.string.labyrinth_values_note)
        ) + page.waves("labyrinth", listOf(it.int("wave_group_id")))
    }

    fun guild(guildId: Int): List<ViewType<*>> = page.query("SELECT * FROM labyrinth_enter_guild WHERE guild_id = $guildId").flatMap { guild ->
        val master = guild.int("guild_master_id") / 100
        val members = page.query("SELECT * FROM guild WHERE guild_master = $master").firstOrNull()
            ?.let { record -> (1..30).map { record.int("member$it") }.filter { it != 0 } }.orEmpty().distinct()
        val names = page.query("SELECT unit_id, unit_name FROM unit_data WHERE unit_id IN (${members.joinToString { "${it * 100 + 1}" }})")
            .associate { it.int("unit_id") to it.line("unit_name") }
        val relics = relics().associateBy { it.id }
        val rewards = page.query("SELECT * FROM labyrinth_enter_reward WHERE reward_group_id = ${guild.int("reward_group_id")} ORDER BY id")
        page.header(guildName(guild)) +
                PictureGridVT(PictureGrid(page.text(R.string.labyrinth_members), members.mapNotNull { member ->
                    val unitId = member * 100 + 1
                    names[unitId]?.let { Picture(page.unitIcon(unitId), it, it) }
                })) +
                page.section(page.text(R.string.labyrinth_start), rewards.mapNotNull { reward ->
                    val id = reward.int("reward_id")
                    when (reward.int("reward_type")) {
                        SIGN -> sign(id)
                        RELIC -> relics[id]?.let { relicRow(it) }
                        else -> page.row(page.text(R.string.labyrinth_rupees_s, page.number(reward.long("reward_num"))))
                    }
                }) +
                page.section(page.text(R.string.labyrinth_added_relic), listOfNotNull(relics[guild.int("add_relic_id")]?.let { relicRow(it) })) +
                page.section(page.text(R.string.content_mission), missionRows("m.condition_guild_id = $guildId"))
    }

    private fun relicRow(relic: Relic) = page.row(relic.stars + " " + relic.name + " " + relic.badge, relic.effect, relic.iconUrl)

    private fun sign(id: Int) = page.query("SELECT * FROM labyrinth_summon_unit WHERE item_id = $id").firstOrNull()
        ?.let { page.row(it.line("name"), it.line("description")) }

    fun signs(): List<ViewType<*>> = page.query("SELECT * FROM labyrinth_summon_unit WHERE price < $NOT_FOR_SALE ORDER BY item_id").map {
        page.row(it.line("name"), listOf(it.line("description"), page.text(R.string.labyrinth_rupees_s, page.number(it.long("price")))).joinToString("\n"))
    }

    fun events(): List<ViewType<*>> {
        val choices = page.query("SELECT * FROM labyrinth_event_choice").associateBy { it.int("choice_id") }
        // The guild office has the same text several times
        return page.query("SELECT * FROM labyrinth_event ORDER BY event_id").groupBy { it.line("event_text") }.map { (text, events) ->
            SectionVT(Section(text, isExpanded = false, rows = events.flatMap { event ->
                (1..3).mapNotNull { choices[event.int("choice_id_$it")] }.map { page.row("• " + it.line("description")) }
            }))
        }
    }

    /************************* Alpha enhancement **************************/

    /** Titles and descriptions of the nodes are in the map, the effects have no talents */
    fun enhanceTree(): SkillTree {
        val nodes = page.query(
            """
            SELECT n.*, d.effect_type, d.effect_value_1, d.effect_value_2, i.title, i.description FROM labyrinth_enhance_node n
            JOIN labyrinth_enhance_data d ON d.effect_id = n.effect_id
            JOIN labyrinth_enhance_information i ON i.information_id = n.information_id ORDER BY n.node_id
            """
        )
        if (nodes.isEmpty()) return SkillTree()
        val parameterNames = MasterKnight.effectNames()
        val effects = nodes.associate { it.int("node_id") to enhanceEffect(it) }
        val map = NodeMap(nodes.map { node ->
            val id = node.int("node_id")
            val effect = effects.getValue(id)
            val value = AlphaEnhance.format(effect.type, effect.value)
            val isRare = node.int("is_rare") == 1
            MapNode(
                id, node.int("pos_x"), (node.int("pos_y") - 2) / 3, enhanceName(node).replace(" ", "\n"), if (isRare) RARE_COLOR else NODE_COLOR,
                links(node), node.line("title"),
                lines(node, "description").replace(Regex("""\[[0-9A-F,]*]|\[-]"""), "")
                    .replace("{parameterName}", parameterNames[effect.type].orEmpty()).replace("{enhanceValue}{percentage}", value).trim(),
                iconUrl = enhanceIcon(node)
            )
        }, 112, 112, isRound = true, isHexagon = true)
        return SkillTree(
            listOf(map),
            nodes.map { SkillNode(it.int("node_id"), links(it), listOf(SkillStep(listOf(effects.getValue(it.int("node_id"))), 0, it.long("cost"), 0))) },
            // The first node with the effect, the last ones are the stronger rare ones
            nodes.reversed().associate { effects.getValue(it.int("node_id")).type to enhanceIcon(it) }
        )
    }

    private fun enhanceIcon(node: ContentRecord) = Statics.LABYRINTH_ENHANCE_URL.format(node.int("icon_id"))

    /** Effect type to its name, for the total */
    fun enhanceNames(): Map<Int, String> = page.query(
        "SELECT d.*, i.title FROM labyrinth_enhance_node n JOIN labyrinth_enhance_data d ON d.effect_id = n.effect_id " +
                "JOIN labyrinth_enhance_information i ON i.information_id = n.information_id"
    ).associate { enhanceEffect(it).type to enhanceName(it) }

    private fun enhanceName(record: ContentRecord) = record.line("title").removePrefix("모든 캐릭터").removePrefix("가 ").trim().removeSuffix(" 강화")

    private fun links(node: ContentRecord) = (1..3).map { node.int("pre_node_$it") }.filter { it != 0 }

    private fun enhanceEffect(record: ContentRecord): SkillEffect {
        val value = record.int("effect_value_1")
        return when (val type = record.int("effect_type")) {
            1 -> SkillEffect(emptyList(), value, record.int("effect_value_2"))
            2 -> SkillEffect(emptyList(), AlphaEnhance.TALENT_BONUS, value)
            else -> SkillEffect(emptyList(), AlphaEnhance.OTHER + type, value)
        }
    }

    /************************* Rewards **************************/

    fun pointRewards() = page.query("SELECT * FROM labyrinth_point_reward ORDER BY labyrinth_point").map {
        val type = it.int("reward_type")
        val id = it.int("reward_id")
        PointReward(
            it.long("labyrinth_point"),
            Picture(RewardData(type, id, 0, 0).rewardIcon, page.itemName(type, id), "×" + shortNumber(it.long("reward_num")))
        )
    }

    fun rewardTotal(): List<ViewType<*>> = page.total(MasterReward().labyrinth())

    /** The missions for all guilds first */
    fun missions(): List<ViewType<*>> = page.section(page.text(R.string.labyrinth_missions), missionRows("m.condition_guild_id = 0")) +
            page.query("SELECT * FROM labyrinth_enter_guild ORDER BY guild_id").flatMap {
                page.section(guildName(it), missionRows("m.condition_guild_id = ${it.int("guild_id")}"))
            }

    private fun missionRows(condition: String) = page.query(
        """
        SELECT m.description, r.reward_type, r.reward_id, r.reward_num FROM labyrinth_mission m
        JOIN labyrinth_mission_reward r ON r.mission_reward_id = m.mission_reward_id WHERE $condition ORDER BY m.disp_group, m.mission_id
        """
    ).map {
        val type = it.int("reward_type")
        val id = it.int("reward_id")
        page.row(it.line("description"), page.itemName(type, id) + " ×" + shortNumber(it.long("reward_num")), RewardData(type, id, 0, 0).rewardIcon)
    }

    /** The items were added in several steps */
    fun shop(): List<ViewType<*>> = page.query("SELECT * FROM labyrinth_coin_shop_lineup ORDER BY start_time DESC, lineup_index, lineup_id")
        .groupBy { it.text("start_time").substringBefore(" ").replace("/", ".") }.map { (date, items) ->
            PictureGridVT(PictureGrid(page.text(R.string.labyrinth_shop_from_s, date), items.map {
                val type = it.int("reward_type")
                val id = it.int("reward_id")
                val stock = it.int("stock")
                Picture(
                    RewardData(type, id, 0, 0).rewardIcon, page.itemName(type, id),
                    listOfNotNull(
                        "×" + shortNumber(it.long("reward_num")), page.text(R.string.labyrinth_coins_s, page.number(it.long("price"))),
                        if (stock == 0) null else page.text(R.string.labyrinth_stock_d, stock)
                    ).joinToString("\n")
                )
            }))
        }

    private fun guildName(record: ContentRecord) = record.text("guild_name").replace("\\n", "").orEmpty()

    private fun lines(record: ContentRecord, column: String) = record.text(column).replace("\\n", "\n").trim()

    private companion object {
        const val SIGN = 25
        const val RELIC = 26
        const val NOT_FOR_SALE = 99999999
        const val RARE_COLOR = 0xFFC9A227.toInt()
        const val NODE_COLOR = 0xFF3F5B8C.toInt()
        val TYPE_NAMES = listOf("NORMAL", "EXTREME", "BOSS")
    }
}
