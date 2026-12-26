package com.github.malitsplus.shizurunotes.db

import android.graphics.Color
import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.common.Statics
import com.github.malitsplus.shizurunotes.data.KnightLevel
import com.github.malitsplus.shizurunotes.data.KnightRank
import com.github.malitsplus.shizurunotes.data.LevelCosts
import com.github.malitsplus.shizurunotes.data.MapNode
import com.github.malitsplus.shizurunotes.data.MasteryRole
import com.github.malitsplus.shizurunotes.data.MasterySlot
import com.github.malitsplus.shizurunotes.data.MasteryStep
import com.github.malitsplus.shizurunotes.data.NodeMap
import com.github.malitsplus.shizurunotes.data.PrincessKnight
import com.github.malitsplus.shizurunotes.data.RoleMastery
import com.github.malitsplus.shizurunotes.data.SkillEffect
import com.github.malitsplus.shizurunotes.data.SkillNode
import com.github.malitsplus.shizurunotes.data.SkillStep
import com.github.malitsplus.shizurunotes.data.SkillTree
import com.github.malitsplus.shizurunotes.data.Stepper
import java.util.Locale

/***
 * Princess Knight enhancement. Lists are empty when the tables don't exist
 */
class MasterKnight {
    private val db = DBHelper.get()

    fun getLevels(): List<KnightLevel> {
        val levels = query("SELECT * FROM experience_talent_level ORDER BY talent_level")
        val costs = LevelCosts(levels.associate { it.int("talent_level") to it.long("total_point") })
        val values = levels.associate { it.int("talent_level") to it.long("total_enhance_value") }
        return if (levels.isEmpty()) emptyList() else query(
            "SELECT m.talent_id, m.item_id, i.item_name FROM talent_level_material m LEFT JOIN item_data i ON i.item_id = m.item_id GROUP BY m.talent_id"
        ).map {
            val talentId = it.int("talent_id")
            KnightLevel("knightTalent$talentId", UnitBasic.talentName(talentId), talentId, costs, values, it.int("item_id"), it.line("item_name"))
        }
    }

    fun getRank() = KnightRank(
        query("SELECT * FROM knight_rank_material_setting WHERE reward_type = 2").associate { it.int("item_id") to it.long("point") },
        query("SELECT * FROM experience_knight_rank ORDER BY knight_rank").map { it.long("total_exp") }
    )

    /************************* Skill trees **************************/

    fun getTalentSkills(): SkillTree {
        val nodes = query(
            "SELECT n.*, t.title_text FROM talent_skill_node n LEFT JOIN talent_skill_title t ON t.title_id = n.title_id ORDER BY n.page_num, n.pos_y, n.node_id"
        )
        // There are empty columns between the positions
        val columns = nodes.map { it.int("pos_x") }.distinct().sorted()
        return skillTree(nodes, "talent", Statics.TALENT_SKILL_ICON_URL, (1..5).map { "pre_node_$it" }) { columns.indexOf(it.int("pos_x")) }
    }

    fun getMasterSkills(): SkillTree = skillTree(
        query("SELECT n.*, 1 'page_num', t.title_text FROM team_skill_node n LEFT JOIN team_skill_title t ON t.title_id = n.title_id ORDER BY n.pos_y"),
        "team", Statics.TEAM_SKILL_ICON_URL, listOf("pre_node_id")
    ) { it.int("pos_x") }

    private fun skillTree(
        nodes: List<ContentRecord>, prefix: String, iconUrl: String, linkColumns: List<String>, column: (ContentRecord) -> Int
    ): SkillTree {
        if (nodes.isEmpty()) return SkillTree()
        val enhances = query("SELECT * FROM ${prefix}_skill_enhance_data").associate { row ->
            row.int("enhance_id") to SkillEffect(
                (1..5).map { row.int("talent_id_$it") }.filter { it != 0 }.sorted(), row.int("parameter_type"), row.int("enhance_value")
            )
        }
        val levels = query("SELECT * FROM ${prefix}_skill_enhance_level").associate { row ->
            row.int("enhance_level_id") to SkillStep(
                (1..5).mapNotNull { enhances[row.int("enhance_id_$it")] }, row.int("item_id"), row.long("consume_num"), row.long("consume_gold")
            )
        }
        val colors = query("SELECT * FROM talent").associate { it.int("talent_id") to it.text("talent_color") }
        val itemNames = query("SELECT DISTINCT i.item_id, i.item_name FROM item_data i JOIN ${prefix}_skill_enhance_level l ON l.item_id = i.item_id")
            .associate { it.int("item_id") to it.line("item_name") }
        val iconUrls = mutableMapOf<Int, String>()
        var lastOfPage = emptyList<Int>()
        val skillNodes = mutableListOf<SkillNode>()

        val pages = nodes.groupBy { it.int("page_num") }.values.map { page ->
            val map = NodeMap(page.map { node ->
                val id = node.int("node_id")
                val steps = (1..5).mapNotNull { levels[node.int("enhance_level_id_$it")] }
                val links = linkColumns.map { node.int(it) }.filter { it != 0 }.distinct()
                // ponytail: the database has no condition for the pages, so a page is assumed to need the page before
                skillNodes += SkillNode(id, links.ifEmpty { lastOfPage }, steps)
                val effects = steps.flatMap { it.effects }
                val talents = effects.flatMap { it.talentIds }.distinct()
                val url = iconUrl.format(node.int("icon_id"))
                // The icons for all talents have a neutral color
                val type = effects.map { it.type }.distinct().singleOrNull()
                if (type != null && (talents.size >= ALL_TALENTS || type !in iconUrls)) iconUrls[type] = url
                val title = node.line("title_text")
                MapNode(
                    // The y axis points up
                    id, column(node), -node.int("pos_y"), title.removeSuffix(ENHANCE).replace(" ", "\n"),
                    talents.singleOrNull()?.let { parseColor(colors[it]) } ?: Color.GRAY, links, title, iconUrl = url
                )
            }, 112, 104, isRound = true)
            lastOfPage = listOf(page.last().int("node_id"))
            map
        }
        return SkillTree(pages, skillNodes, iconUrls, itemNames)
    }

    /************************* Role mastery **************************/

    fun getRoles(): List<MasteryRole> {
        val effects = I18N.getStringArray(R.array.role_mastery_effects)
        val slots = query(
            """
            SELECT m.unit_role_id, m.slot_id, e.*, l.num, s.name, s.icon_id, i.item_id_1 FROM unit_role_mastery_id m
            JOIN unit_role_mastery_enhance_data e ON e.mastery_id = m.mastery_id
            LEFT JOIN unit_role_mastery_level l
            ON l.mastery_id = e.mastery_id AND l.slot_level = e.slot_level AND l.enhance_level = e.enhance_level
            LEFT JOIN unit_role_mastery_slot_data s ON s.mastery_id = e.mastery_id AND s.slot_level = e.slot_level
            LEFT JOIN unit_role_mastery_item_data i ON i.mastery_id = e.mastery_id AND i.slot_level = e.slot_level
            WHERE m.slot_id BETWEEN 1 AND 4
            ORDER BY m.unit_role_id, m.slot_id, e.slot_level, e.enhance_level
            """
        ).groupBy { it.int("unit_role_id") }
        return query("SELECT * FROM unit_role_type ORDER BY unit_role_id").mapNotNull { role ->
            val roleId = role.int("unit_role_id")
            val rows = slots[roleId] ?: return@mapNotNull null
            MasteryRole(roleId, role.line("unit_role_name"), UnitBasic.ROLE_ICONS.getOrElse(roleId) { 0 }, rows.groupBy { it.int("mastery_id") }.map { (id, steps) ->
                // The names of the other effects are known to be wrong in the database
                val name = effects.getOrNull(steps.first().int("role_param_type_1") - 6)
                    ?: steps.first().line("name").substringAfter("】").substringBeforeLast(" Lv")
                MasterySlot(id, name, steps.map {
                    MasteryStep(
                        it.int("slot_level"), it.int("enhance_level"),
                        RoleMastery.format(it.int("role_param_type_1"), it.int("enhance_value_1")),
                        Statics.itemIconUrl(it.int("icon_id")), it.int("item_id_1"), it.int("num")
                    )
                })
            })
        }
    }

    private fun query(sql: String) = db.getContentRecords(sql)

    private fun parseColor(color: String?): Int? = try {
        Color.parseColor(color)
    } catch (e: RuntimeException) {
        null
    }

    companion object {
        private const val ENHANCE = " 강화"
        private const val ALL_TALENTS = 5

        fun talentText(talentIds: List<Int>): String =
            if (talentIds.size >= ALL_TALENTS) I18N.getString(R.string.content_all_talents) else talentIds.joinToString("/") { UnitBasic.talentName(it) }

        fun costText(tree: SkillTree, steps: List<SkillStep>): String {
            val items = steps.groupBy { it.itemId }.filterKeys { it != 0 }
                .map { (itemId, same) -> "${tree.itemNames[itemId] ?: itemId} ×" + number(same.sumOf { it.itemCount }) }
            return (items + I18N.getString(R.string.level_cost_mana, number(steps.sumOf { it.mana }))).joinToString("\n")
        }

        private fun number(value: Long) = "%,d".format(Locale.US, value)

        /** The two trees use the same ids for the names */
        fun effectNames(): Map<Int, String> = listOf("team", "talent").flatMap {
            DBHelper.get().getContentRecords("SELECT * FROM ${it}_skill_title")
        }.associate { it.int("title_id") to it.line("title_text").removeSuffix(ENHANCE) }
    }
}
