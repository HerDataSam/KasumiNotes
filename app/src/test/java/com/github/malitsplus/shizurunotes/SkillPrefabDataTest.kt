package com.github.malitsplus.shizurunotes

import com.github.malitsplus.shizurunotes.db.SkillPrefabData
import com.github.malitsplus.shizurunotes.db.SkillPrefabData.ActionPlace
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Test

class SkillPrefabDataTest {

    private fun row(type: Int, id: Int, time: Double) =
        """{"data":{"Visible":1,"ActionType":$type,"Details":[{"data":{"Visible":1,"ActionId":$id,"ExecTimeForPrefab":[{"data":{"Time":$time}}]}}]}}"""

    private fun file(vararg skills: String) =
        Gson().fromJson("""{"MainSkillList":[${skills.joinToString { """{"data":{"ActionParametersOnPrefab":[$it]}}""" }}]}""", SkillPrefabData::class.java)

    private fun times(file: SkillPrefabData, vararg actions: ActionPlace) =
        file.timesOfCopiedUnit(actions.toList()).mapValues { (_, times) -> times.map { it.Time } }

    @Test
    fun oldIdsOfACopiedFileAreFound() {
        val file = file(row(1, 304808201, 2.3) + "," + row(8, 304808202, 2.4))
        assertEquals(
            mapOf(304809201 to listOf(2.3), 304809202 to listOf(2.4)),
            times(file, ActionPlace(1, 0, 1, 304809201), ActionPlace(1, 0, 8, 304809202))
        )
    }

    @Test
    fun otherSkillsAndTypesAreIgnored() {
        val file = file(row(1, 304808201, 2.3))
        assertEquals(emptyMap<Int, List<Double>>(), times(file, ActionPlace(1, 1, 1, 304809201), ActionPlace(1, 0, 8, 304809201), ActionPlace(0, 0, 1, 304809201)))
    }

    @Test
    fun differentTimesAreUnknown() {
        val file = file(row(1, 304808201, 2.3) + "," + row(1, 304800201, 2.4))
        assertEquals(emptyMap<Int, List<Double>>(), times(file, ActionPlace(1, 0, 1, 304809201)))
    }

    @Test
    fun foreignIdsBesideOwnOnesAreRemains() {
        val file = file(row(1, 304809201, 2.3) + "," + row(1, 304808202, 2.4))
        assertEquals(emptyMap<Int, List<Double>>(), times(file, ActionPlace(1, 0, 1, 304809201), ActionPlace(1, 0, 1, 304809202)))
    }
}
