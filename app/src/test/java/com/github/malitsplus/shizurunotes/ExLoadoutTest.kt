package com.github.malitsplus.shizurunotes

import com.github.malitsplus.shizurunotes.data.ExEquipment
import com.github.malitsplus.shizurunotes.data.ExLoadout
import com.github.malitsplus.shizurunotes.data.ExSubStatus
import com.github.malitsplus.shizurunotes.data.Property
import com.github.malitsplus.shizurunotes.data.PropertyKey
import com.github.malitsplus.shizurunotes.data.RoleMastery
import com.github.malitsplus.shizurunotes.db.RoleMasteryData
import com.github.malitsplus.shizurunotes.user.UserData
import com.github.malitsplus.shizurunotes.ui.equipment.ExOrder
import com.google.gson.Gson
import com.google.gson.JsonParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExLoadoutTest {
    private fun ex(id: Int, category: Int, rarity: Int, atk: Double, talent: Int = 0, clanBattle: Boolean = false) =
        ExEquipment(id, "", "", rarity, category, talent, clanBattle, Property(), Property().apply { this.atk = atk }, emptyList())

    private val all = listOf(
        ex(1, 101, 4, 900.0),
        ex(2, 101, 5, 468.0),
        ex(3, 101, 5, 468.0),
        ex(4, 101, 5, 700.0),
        ex(5, 201, 5, 100.0),
        ex(6, 201, 5, 100.0),
        ex(7, 301, 5, 800.0),
        ex(8, 301, 5, 300.0, talent = 1),
        ex(9, 301, 5, 900.0, talent = 2),
        ex(10, 101, 3, 200.0, clanBattle = true),
        ex(11, 101, 2, 300.0, clanBattle = true)
    )
    private val candidates = ExLoadout.candidates(all, listOf(101, 201, 301), 1)

    private fun ids(saved: List<Int>?) = ExLoadout.resolve(saved, candidates).map { it?.exEquipmentId }

    @Test
    fun defaultLoadoutPrefersRarityThenTalentThenMainStatThenId() {
        assertEquals(listOf(4, 5, 8, 10, null, null), ids(null))
        // items of another talent can be equipped, but are never the default
        assertEquals(listOf(8, 7, 9), candidates[2].map { it.exEquipmentId })
        assertEquals(listOf(9), ExLoadout.resolve(listOf(0, 0, 9), candidates).mapNotNull { it?.exEquipmentId })
    }

    @Test
    fun clearedAndUnknownItemsStayEmpty() {
        assertEquals(listOf(null, 6, null, null, null, null), ids(listOf(0, 6, 8000, 999, 0, 0)))
        assertEquals(List(6) { null }, ids(emptyList()))
    }

    @Test
    fun noDataMeansNoSlots() {
        assertTrue(ExLoadout.candidates(emptyList(), listOf(101, 201, 301), 1).isEmpty())
        assertTrue(ExLoadout.candidates(all, emptyList(), 1).isEmpty())
        assertTrue(ExLoadout.resolve(listOf(4, 5, 8, 0, 0, 0), emptyList()).isEmpty())
    }

    @Test
    fun equipmentTabOrders() {
        fun item(id: Int, rarity: Int, category: Int, talent: Int, clan: Boolean = false) =
            ExEquipment(id, "", "", rarity, category, talent, clan, Property(), Property(), emptyList())
        val items = listOf(
            item(1, 3, 201, 0), item(2, 5, 301, 2), item(3, 5, 101, 0), item(4, 3, 101, 0, true), item(5, 5, 301, 1)
        )
        fun sections(order: ExOrder, clan: Boolean = false) = order.sections(items, clan).map { it.key to it.value.map { e -> e.exEquipmentId } }
        assertEquals(listOf(101 to listOf(3, 4), 201 to listOf(1), 301 to listOf(2, 5)), sections(ExOrder.CATEGORY))
        assertEquals(listOf(5 to listOf(3, 2, 5), 3 to listOf(4, 1)), sections(ExOrder.RARITY))
        // items without a talent come last
        assertEquals(listOf(1 to listOf(5), 2 to listOf(2), 0 to listOf(3, 4, 1)), sections(ExOrder.TALENT))
        assertEquals(listOf(101 to listOf(4)), sections(ExOrder.CATEGORY, clan = true))
    }

    private fun atk(value: Int) = Property().apply { atk = value.toDouble() }
    private fun magic(value: Int) = Property().apply { magicStr = value.toDouble() }

    // examples checked against the game's code: every slot is rounded up on its own
    @Test
    fun bonusIsRoundedUpPerSlot() {
        assertEquals(listOf(2709, 404, 963), listOf(900, 134, 320).map { ExLoadout.bonus(atk(30093), listOf(atk(it))).atk.toInt() })
        assertEquals(4076.0, ExLoadout.bonus(atk(30093), listOf(atk(900), atk(134), atk(320))).atk, 0.0)
        assertEquals(listOf(7183, 4837, 2824), listOf(1188, 800, 467).map { ExLoadout.bonus(magic(60458), listOf(magic(it))).magicStr.toInt() })
        assertEquals(14844.0, ExLoadout.bonus(magic(60458), listOf(magic(1188), magic(800), magic(467))).magicStr, 0.0)
    }

    @Test
    fun otherStatsAreAddedAsTheyAre() {
        val total = Property().apply { dodge = 50.0; hp = 1000.0 }
        val bonus = ExLoadout.bonus(total, List(2) { Property().apply { dodge = 10.0 } })
        assertEquals(20.0, bonus.dodge, 0.0)
        assertEquals(0.0, bonus.hp, 0.0)
        assertEquals(50.0, total.dodge, 0.0)
    }

    @Test
    fun enhancementIsInterpolatedAndRoundedUp() {
        fun values(default: Int, max: Int) = ExEquipment(
            1, "", "", 3, 101, 0, false, atk(default), atk(max), emptyList(), maxLevel = 5
        ).let { item -> (0..5).map { item.getProperty(listOf(it)).atk.toInt() } }
        assertEquals(listOf(117, 234, 351, 467, 584, 700), values(117, 700))
        assertEquals(listOf(150, 300, 450, 600, 750, 900), values(150, 900))
        assertEquals(listOf(2, 4, 6, 7, 9, 10), values(2, 10))
        assertEquals(134, values(34, 200)[3])
        // not saved = max level, also when the DB has no enhancement data
        assertEquals(900.0, all[0].getProperty().atk, 0.0)
    }

    @Test
    fun subStatusesAreAddedToTheItemValue() {
        val item = ExEquipment(
            1, "", "", 5, 101, 0, false, magic(468), magic(468), emptyList(),
            subStatuses = listOf(ExSubStatus(4, listOf(80, 160, 240, 320, 400)), ExSubStatus(1, listOf(50, 100, 150, 200, 250)))
        )
        assertEquals(468.0, item.getProperty().magicStr, 0.0)
        val property = item.getProperty(listOf(45, 44, 11, 999))
        assertEquals(1188.0, property.magicStr, 0.0)
        assertEquals(50.0, property.hp, 0.0)
        // the same stat can fill all four
        assertEquals(2068.0, item.getProperty(List(ExLoadout.MAX_SUB_STATUS) { 45 }).magicStr, 0.0)
        assertEquals(1268.0, item.getProperty(listOf(45, 45)).magicStr, 0.0)
        assertEquals(468.0, item.defaultProperty.magicStr, 0.0)
    }

    @Test
    fun roleMasteryUsesTheTotalOfTheHighestStep() {
        val rows = listOf(
            RoleMasteryData(1, 10101, 1, 5, 2, 600), RoleMasteryData(1, 10101, 5, 5, 2, 3000), RoleMasteryData(1, 10101, 5, 0, 2, 2500),
            RoleMasteryData(1, 10102, 5, 5, 2, 100, 14, 5000)
        )
        assertEquals(mapOf(2 to 3100, 14 to 5000), RoleMastery.maxValues(rows))
        // compounds on the stats with EX equipment
        assertEquals(10251.0, ExLoadout.rate(34169, 3000.0), 0.0)
        assertEquals(PropertyKey.magicStr, RoleMastery.key(2, true))
        assertEquals(PropertyKey.physicalCritical, RoleMastery.key(5, false))
        assertNull(RoleMastery.key(7, false))
        assertEquals("+30%", RoleMastery.format(10, 3000))
        assertEquals("+1.5%", RoleMastery.format(7, 150))
        assertEquals("+500", RoleMastery.format(14, 5000))
    }

    // saved by 1.3.0 and older: neither EX fields nor, in the first entry, unique equipment 2
    private val oldJson = """{"isAsc":false,"myCharaData":{"kr":[
        {"charaId":1001,"rarity":6,"level":250,"rank":28,"equipment":[5,5,-1,5,3,5],"uniqueEquipment":370,
         "loveLevel":12,"skillLevels":[250,250,250,250],"isBookmarkLocked":true},
        {"charaId":1058,"rarity":5,"level":200,"rank":20,"equipment":[5,5,5,5,5,5],"uniqueEquipment":200,
         "uniqueEquipment2":3,"loveLevel":8,"skillLevels":[200,200,200,200],"isBookmarkLocked":false}],
        "krTarget":[{"charaId":1001,"rarity":6,"level":250,"rank":30,"equipment":[5,5,5,5,5,5],"uniqueEquipment":370,
         "loveLevel":12,"skillLevels":[250,250,250,250],"isBookmarkLocked":true}]}}"""

    @Test
    fun oldSavedCharactersKeepEverythingAndUseTheDefaultLoadout() {
        val data = Gson().fromJson(oldJson, UserData::class.java)
        val chara = data.myCharaData["kr"]!![0]
        assertNull(chara.exEquipment)
        assertNull(chara.exEnhance)
        assertEquals(0, chara.exActiveSet)
        assertEquals(0, chara.uniqueEquipment2)
        assertEquals(listOf(4, 5, 8, 10, null, null), ids(chara.exEquipment))

        val old = JsonParser.parseString(oldJson).asJsonObject["myCharaData"].asJsonObject
        val saved = JsonParser.parseString(Gson().toJson(data)).asJsonObject["myCharaData"].asJsonObject
        assertEquals(old.keySet(), saved.keySet())
        old.keySet().forEach { server ->
            old[server].asJsonArray.forEachIndexed { i, entry ->
                val savedEntry = saved[server].asJsonArray[i].asJsonObject
                entry.asJsonObject.entrySet().forEach { (key, value) -> assertEquals(key, value, savedEntry[key]) }
            }
        }
    }

    @Test
    fun changedLoadoutSurvivesSaving() {
        val data = Gson().fromJson(oldJson, UserData::class.java)
        data.myCharaData["kr"]!![0].apply {
            exEquipment = listOf(2, 0, 7, 11, 0, 0)
            exActiveSet = 1
            exEnhance = listOf(listOf(45, 44), emptyList(), listOf(3))
        }
        val chara = Gson().fromJson(Gson().toJson(data), UserData::class.java).myCharaData["kr"]!![0]
        assertEquals(listOf(2, null, 7, 11, null, null), ids(chara.exEquipment))
        assertEquals(1, chara.exActiveSet)
        assertEquals(listOf(listOf(45, 44), emptyList(), listOf(3)), chara.exEnhance)
    }
}
