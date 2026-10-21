package com.github.malitsplus.shizurunotes.db

import com.github.malitsplus.shizurunotes.data.AttackPattern

class UnitAttackPattern(
    @Column("pattern_id") val patternId: Int,
    @Column("unit_id") val unitId: Int = 0,
    @Column("loop_start") val loopStart: Int = 0,
    @Column("loop_end") val loopEnd: Int = 0,
    @Column("atk_pattern_1") val atkPattern1: Int = 0,
    @Column("atk_pattern_2") val atkPattern2: Int = 0,
    @Column("atk_pattern_3") val atkPattern3: Int = 0,
    @Column("atk_pattern_4") val atkPattern4: Int = 0,
    @Column("atk_pattern_5") val atkPattern5: Int = 0,
    @Column("atk_pattern_6") val atkPattern6: Int = 0,
    @Column("atk_pattern_7") val atkPattern7: Int = 0,
    @Column("atk_pattern_8") val atkPattern8: Int = 0,
    @Column("atk_pattern_9") val atkPattern9: Int = 0,
    @Column("atk_pattern_10") val atkPattern10: Int = 0,
    @Column("atk_pattern_11") val atkPattern11: Int = 0,
    @Column("atk_pattern_12") val atkPattern12: Int = 0,
    @Column("atk_pattern_13") val atkPattern13: Int = 0,
    @Column("atk_pattern_14") val atkPattern14: Int = 0,
    @Column("atk_pattern_15") val atkPattern15: Int = 0,
    @Column("atk_pattern_16") val atkPattern16: Int = 0,
    @Column("atk_pattern_17") val atkPattern17: Int = 0,
    @Column("atk_pattern_18") val atkPattern18: Int = 0,
    @Column("atk_pattern_19") val atkPattern19: Int = 0,
    @Column("atk_pattern_20") val atkPattern20: Int = 0
) {
    val attackPattern: AttackPattern
        get() {
            val patterns = listOf(
                atkPattern1, atkPattern2, atkPattern3, atkPattern4, atkPattern5,
                atkPattern6, atkPattern7, atkPattern8, atkPattern9, atkPattern10,
                atkPattern11, atkPattern12, atkPattern13, atkPattern14, atkPattern15,
                atkPattern16, atkPattern17, atkPattern18, atkPattern19, atkPattern20
            )
            val attackPatternList = mutableListOf<Int>()
            for (i in patterns.indices) {
                if (i == 13) continue // index 13 corresponds to atk_pattern_14
                if (patterns[i] != 0) {
                    attackPatternList.add(patterns[i])
                } else {
                    break
                }
            }
            val realEnd = if (loopEnd >= 14) loopEnd - 1 else loopEnd
            return AttackPattern(patternId, unitId, loopStart, realEnd, attackPatternList)
        }
}
