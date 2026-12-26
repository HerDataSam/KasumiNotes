package com.github.malitsplus.shizurunotes

import com.github.malitsplus.shizurunotes.data.EffectAction
import com.github.malitsplus.shizurunotes.data.EffectText
import org.junit.Assert.assertEquals
import org.junit.Test

class EffectTextTest {
    private fun action(type: Int, detail1: Int, level: Int, onMonsters: Boolean, vararg values: Double, detail2: Int = 0) =
        EffectAction(type, detail1, detail2, values.toList() + List(7 - values.size) { 0.0 }, level, onMonsters)

    private fun buff(detail1: Int, level: Int, onMonsters: Boolean, percent: Boolean = false) =
        action(10, detail1, level, onMonsters, if (percent) 2.0 else 1.0, 0.0, if (percent) 0.01 else 1.0)

    // 심연 토벌전 92423140 and 심역 81001060
    private val actions = listOf(
        buff(1020, 350, true), buff(1040, 400, true), buff(91, 5000, false, true),
        buff(61, 5000, false, true), buff(71, 5000, false, true),
        action(48, 1, 25, true, 0.0, 1.0, detail2 = 4), action(8, 2, 100, true, 1.0, 0.01)
    )

    private fun text(text: String, actions: List<EffectAction> = this.actions, isBonus: Boolean = false) =
        EffectText(text, actions, isBonus).text

    @Test
    fun valuesFollowTheSizeWord() {
        assertEquals(
            "모든 몬스터의 물리 방어력이 (중) 350 증가한다. 이 효과는 물리 방어력 감소의 영향을 받지 않는다.",
            text("모든 몬스터의 물리 방어력이 (중) 증가한다. 이 효과는 물리 방어력 감소의 영향을 받지 않는다.")
        )
        assertEquals("모든 캐릭터의 HP 흡수가 (대) 50% 감소한다.", text("모든 캐릭터의 HP 흡수가 (대) 감소한다."))
        assertEquals("모든 캐릭터의 물리와 마법 크리티컬을 (대) 50% 감소시킨다.", text("모든 캐릭터의 물리와 마법 크리티컬을 (대) 감소시킨다."))
        assertEquals("모든 몬스터에게 지속 TP (소) 25/s 회복 상태를", text("모든 몬스터에게 지속 TP (소) 회복 상태를"))
        assertEquals("모든 몬스터의 행동 속도가 (대) ×2 증가한다.", text("모든 몬스터의 행동 속도가 (대) 증가한다."))
        val effect = EffectText("모든 캐릭터의 HP 흡수가 (대) 감소", actions)
        assertEquals("50%", effect.text.substring(effect.valueRanges.single()))
    }

    @Test
    fun noValueWhenUnclear() {
        // no such action, other direction, other side, and stats with different values
        listOf(
            "빛 속성 보너스(특대) 증가", "모든 몬스터의 물리 방어력을 (특대) 감소", "모든 캐릭터의 물리 방어력이 (중) 증가(감소 불가)",
            "모든 몬스터의 물리/마법 방어력을 (중) 증가(감소 불가)", "모든 몬스터의 물리 방어력을 (중) 증가시킨다.",
            "보스 몬스터가 적 전원의 물리 방어력을 (특대) 증가(감소 불가)"
        ).forEach { assertEquals(it, text(it)) }
        assertEquals("물리 공격력 (대) 증가", text("물리 공격력 (대) 증가", listOf(buff(10, 1, false), buff(10, 2, false))))
    }

    @Test
    fun percentageOfTheCurrentValue() {
        val action = action(10, 10, 30, true, 3.0, 0.0, 1.0, 180.0)
        assertEquals("모든 몬스터의 물리 공격력을 (중) 현재값의 30% 증가시킨다.", text("모든 몬스터의 물리 공격력을 (중) 증가시킨다.", listOf(action)))
        assertEquals(listOf(true, false), listOf(action, buff(10, 30, true, true)).map { it.isCurrentPercent })
    }

    @Test
    fun writtenValues() {
        val text = "모든 몬스터가 마법 데미지 50％ 컷 상태가 된다."
        assertEquals(listOf("50％"), EffectText(text, actions).valueRanges.map { text.substring(it) })
        val cuts = listOf(1, 2, 3).map { action(72, it, 0, true, 50.0) }
        assertEquals(listOf(false, true, false), cuts.map { it.isWrittenIn(text) })
        assertEquals(listOf(true, true, true), cuts.map { it.isWrittenIn("모든 몬스터가 데미지 50％ 컷 상태가 된다.") })
        assertEquals(false, cuts[1].isWrittenIn("모든 몬스터가 TP 감소 50％ 컷 상태가 된다. 데미지 10％ 컷"))
        assertEquals(true, action(10, 1, 0, false, 2.0, 30.0).isWrittenIn("모든 캐릭터의 최대 HP가 30％ 감소한다."))
    }

    @Test
    fun bonusesUseTheSideOfTheCharacters() {
        val bonus = listOf(
            action(10, 10, 400, false, 1.0, 250000.0), action(10, 21, 400, true, 1.0, 1000.0), action(16, 4, 400, false, 500.0)
        )
        assertEquals("아군 전체의 물리공격력 (특대) 250,000 증가", text("아군 전체의 물리공격력 (특대) 증가", bonus, true))
        assertEquals("적 전체의 물리 방\n어력 (특대) 1,000 감소", text("적 전체의 물리 방\n어력 (특대) 감소", bonus, true))
        assertEquals("아군 전체의 TP (대) 500 회복", text("아군 전체의 TP (대) 회복", bonus, true))
    }
}
