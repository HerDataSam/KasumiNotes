package com.github.malitsplus.shizurunotes.db

import com.github.malitsplus.shizurunotes.data.Format
import com.github.malitsplus.shizurunotes.utils.withoutNoise
import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.common.Statics
import com.github.malitsplus.shizurunotes.data.Chara
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

class UnitBasic(
    @Column("unit_id") val unitId: Int,
    @Column("unit_conversion_id") val unitConversionId: Int = 0,
    @Column("unit_name") val unitName: String = "",
    @Column("prefab_id") val prefabId: Int = 0,
    @Column("move_speed") val moveSpeed: Int = 0,
    @Column("search_area_width") val searchAreaWidth: Int = 0,
    @Column("atk_type") val atkType: Int = 0,
    @Column("normal_atk_cast_time") val normalAtkCastTime: Double = 0.0,
    @Column("guild_id") val guildId: Int = 0,
    @Column("talent_id") val talentId: Int = 0,
    @Column("role_id") val roleId: Int = 0,
    @Column("role_name") val roleName: String = "",
    val comment: String = "",
    @Column("start_time") val startTime: String = "",
    val age: String = "",
    val guild: String = "",
    val race: String = "",
    val height: String = "",
    val weight: String = "",
    @Column("birth_month") val birthMonth: String = "",
    @Column("birth_day") val birthDay: String = "",
    @Column("blood_type") val bloodType: String = "",
    val favorite: String = "",
    val voice: String = "",
    @Column("catch_copy") val catchCopy: String = "",
    @Column("self_text") val selfText: String = "",
    @Column("actual_name") val actualName: String = "",
    val kana: String = ""
) {
    companion object {
        // The index is talent_id
        val TALENT_ICONS = intArrayOf(
            R.drawable.mic_chara_icon_error,
            R.drawable.unit_talent_001,
            R.drawable.unit_talent_002,
            R.drawable.unit_talent_003,
            R.drawable.unit_talent_004,
            R.drawable.unit_talent_005
        )

        // The index is unit_role_id
        val ROLE_ICONS = intArrayOf(
            0,
            R.drawable.unit_role_001,
            R.drawable.unit_role_002,
            R.drawable.unit_role_003,
            R.drawable.unit_role_004,
            R.drawable.unit_role_005,
            R.drawable.unit_role_006,
            R.drawable.unit_role_007,
            R.drawable.unit_role_008
        )

        fun talentName(talentId: Int): String = when (talentId) {
            1 -> I18N.getString(R.string.talent_1)
            2 -> I18N.getString(R.string.talent_2)
            3 -> I18N.getString(R.string.talent_3)
            4 -> I18N.getString(R.string.talent_4)
            5 -> I18N.getString(R.string.talent_5)
            else -> ""
        }
    }

    fun setCharaBasic(chara: Chara) {
        chara.charaId = unitId / 100
        chara.unitId = unitId
        chara.unitConversionId = unitConversionId
        chara.unitName = unitName
        chara.prefabId = prefabId
        chara.searchAreaWidth = searchAreaWidth
        chara.atkType = atkType
        chara.talent = talentId
        chara.role = roleId
        chara.roleName = roleName
        chara.roleIcon = ROLE_ICONS.getOrElse(roleId) { 0 }

        chara.moveSpeed = moveSpeed
        chara.normalAtkCastTime = normalAtkCastTime.withoutNoise()
        chara.actualName = actualName
        chara.age = age
        chara.guildId = guildId

        chara.guild = guild
        chara.race = race
        chara.height = height
        chara.weight = weight
        chara.birthMonth = birthMonth

        chara.birthDay = birthDay
        chara.bloodType = bloodType
        chara.favorite = favorite
        chara.voice = voice
        chara.catchCopy = catchCopy

        chara.comment = comment
        chara.kana = kana
        chara.selfText = selfText.replace("\\n", "\n")

        val formatter = DateTimeFormatter.ofPattern("yyyy/MM/dd H:mm:ss")
        try {
            chara.startTime = LocalDateTime.parse(startTime, formatter)
        } catch (_: Exception) {
            chara.startTime = LocalDateTime.now()
        }

        if (LocalDateTime.now().isBefore(chara.startTime))
            chara.startTimeStr = I18N.getString(R.string.text_update_date, Format.date(chara.startTime))
        else
            chara.startTimeStr = ""
        chara.iconUrl = String.format(Locale.US, Statics.ICON_URL, prefabId + 30)
        chara.imageUrl = String.format(Locale.US, Statics.FULL_IMAGE_URL, prefabId + 30)

        var talent = talentId
        if (talent > 5) talent = 0
        chara.talentIcon = TALENT_ICONS[talent]

        if (searchAreaWidth < 300) {
            chara.position = "1"
            chara.positionString = I18N.getString(R.string.ui_chip_position_forward)
            chara.positionIcon = R.drawable.position_forward
        } else if (searchAreaWidth < 600) {
            chara.position = "2"
            chara.positionString = I18N.getString(R.string.ui_chip_position_middle)
            chara.positionIcon = R.drawable.position_middle
        } else {
            chara.position = "3"
            chara.positionString = I18N.getString(R.string.ui_chip_position_rear)
            chara.positionIcon = R.drawable.position_rear
        }
    }
}
