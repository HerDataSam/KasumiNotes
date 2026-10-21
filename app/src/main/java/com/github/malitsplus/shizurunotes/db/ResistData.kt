package com.github.malitsplus.shizurunotes.db

class ResistData(
    @Column("resist_status_id") val resistStatusId: Int,
    @Column("ailment_1") val ailment1: Int = 0,
    @Column("ailment_2") val ailment2: Int = 0,
    @Column("ailment_3") val ailment3: Int = 0,
    @Column("ailment_4") val ailment4: Int = 0,
    @Column("ailment_5") val ailment5: Int = 0,
    @Column("ailment_6") val ailment6: Int = 0,
    @Column("ailment_7") val ailment7: Int = 0,
    @Column("ailment_8") val ailment8: Int = 0,
    @Column("ailment_9") val ailment9: Int = 0,
    @Column("ailment_10") val ailment10: Int = 0,
    @Column("ailment_11") val ailment11: Int = 0,
    @Column("ailment_12") val ailment12: Int = 0,
    @Column("ailment_13") val ailment13: Int = 0,
    @Column("ailment_14") val ailment14: Int = 0,
    @Column("ailment_15") val ailment15: Int = 0,
    @Column("ailment_16") val ailment16: Int = 0,
    @Column("ailment_17") val ailment17: Int = 0,
    @Column("ailment_18") val ailment18: Int = 0,
    @Column("ailment_19") val ailment19: Int = 0,
    @Column("ailment_20") val ailment20: Int = 0,
    @Column("ailment_21") val ailment21: Int = 0,
    @Column("ailment_22") val ailment22: Int = 0,
    @Column("ailment_23") val ailment23: Int = 0,
    @Column("ailment_24") val ailment24: Int = 0,
    @Column("ailment_25") val ailment25: Int = 0,
    @Column("ailment_26") val ailment26: Int = 0,
    @Column("ailment_27") val ailment27: Int = 0,
    @Column("ailment_28") val ailment28: Int = 0,
    @Column("ailment_29") val ailment29: Int = 0,
    @Column("ailment_30") val ailment30: Int = 0,
    @Column("ailment_31") val ailment31: Int = 0,
    @Column("ailment_32") val ailment32: Int = 0,
    @Column("ailment_33") val ailment33: Int = 0,
    @Column("ailment_34") val ailment34: Int = 0,
    @Column("ailment_35") val ailment35: Int = 0,
    @Column("ailment_36") val ailment36: Int = 0,
    @Column("ailment_37") val ailment37: Int = 0,
    @Column("ailment_38") val ailment38: Int = 0,
    @Column("ailment_39") val ailment39: Int = 0,
    @Column("ailment_40") val ailment40: Int = 0,
    @Column("ailment_41") val ailment41: Int = 0,
    @Column("ailment_42") val ailment42: Int = 0,
    @Column("ailment_43") val ailment43: Int = 0,
    @Column("ailment_44") val ailment44: Int = 0,
    @Column("ailment_45") val ailment45: Int = 0,
    @Column("ailment_46") val ailment46: Int = 0,
    @Column("ailment_47") val ailment47: Int = 0,
    @Column("ailment_48") val ailment48: Int = 0,
    @Column("ailment_49") val ailment49: Int = 0,
    @Column("ailment_50") val ailment50: Int = 0,
    @Column("ailment_51") val ailment51: Int = 0,
    @Column("ailment_52") val ailment52: Int = 0,
    @Column("ailment_53") val ailment53: Int = 0,
    @Column("ailment_54") val ailment54: Int = 0,
    @Column("ailment_55") val ailment55: Int = 0,
) {
    val resistData: Map<String, Int>
        get() {
            if (ailmentMap == null) {
                ailmentMap = DBHelper.get().ailmentMap
            }
            val map = ailmentMap ?: return emptyMap()
            val ailmentList = listOf(
                ailment1, ailment2, ailment3, ailment4, ailment5,
                ailment6, ailment7, ailment8, ailment9, ailment10,
                ailment11, ailment12, ailment13, ailment14, ailment15,
                ailment16, ailment17, ailment18, ailment19, ailment20,
                ailment21, ailment22, ailment23, ailment24, ailment25,
                ailment26, ailment27, ailment28, ailment29, ailment30,
                ailment31, ailment32, ailment33, ailment34, ailment35,
                ailment36, ailment37, ailment38, ailment39, ailment40,
                ailment41, ailment42, ailment43, ailment44, ailment45,
                ailment46, ailment47, ailment48, ailment49, ailment50,
                ailment51, ailment52, ailment53, ailment54, ailment55
            )
            val resultMap = HashMap<String, Int>()
            for ((key, value) in map) {
                if (key in 1..ailmentList.size) {
                    resultMap[value] = ailmentList[key - 1]
                }
            }
            return resultMap
        }

    companion object {
        var ailmentMap: Map<Int, String>? = null
    }
}
