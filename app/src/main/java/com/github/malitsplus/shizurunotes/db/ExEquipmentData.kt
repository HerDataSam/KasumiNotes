package com.github.malitsplus.shizurunotes.db

import com.github.malitsplus.shizurunotes.data.ExEquipment
import com.github.malitsplus.shizurunotes.data.ExSubStatus
import com.github.malitsplus.shizurunotes.data.Property

class ExEquipmentData(
    @Column("ex_equipment_id") val exEquipmentId: Int,
    val name: String = "",
    val description: String = "",
    val rarity: Int = 0,
    val category: Int = 0,
    @Column("restriction_id") val restrictionId: Int = 0,
    @Column("clan_battle_equip_flag") val clanBattleEquipFlag: Boolean = false,
    @Column("talent_id") val talentId: Int = 0,
    @Column("max_rank_flag") val maxRankFlag: Boolean = false,
    @Column("default_hp") val defaultHp: Double = 0.0,
    @Column("max_hp") val maxHp: Double = 0.0,
    @Column("default_atk") val defaultAtk: Double = 0.0,
    @Column("max_atk") val maxAtk: Double = 0.0,
    @Column("default_magic_str") val defaultMagicStr: Double = 0.0,
    @Column("max_magic_str") val maxMagicStr: Double = 0.0,
    @Column("default_def") val defaultDef: Double = 0.0,
    @Column("max_def") val maxDef: Double = 0.0,
    @Column("default_magic_def") val defaultMagicDef: Double = 0.0,
    @Column("max_magic_def") val maxMagicDef: Double = 0.0,
    @Column("default_physical_critical") val defaultPhysicalCritical: Double = 0.0,
    @Column("max_physical_critical") val maxPhysicalCritical: Double = 0.0,
    @Column("default_magic_critical") val defaultMagicCritical: Double = 0.0,
    @Column("max_magic_critical") val maxMagicCritical: Double = 0.0,
    @Column("default_wave_hp_recovery") val defaultWaveHpRecovery: Double = 0.0,
    @Column("max_wave_hp_recovery") val maxWaveHpRecovery: Double = 0.0,
    @Column("default_wave_energy_recovery") val defaultWaveEnergyRecovery: Double = 0.0,
    @Column("max_wave_energy_recovery") val maxWaveEnergyRecovery: Double = 0.0,
    @Column("default_dodge") val defaultDodge: Double = 0.0,
    @Column("max_dodge") val maxDodge: Double = 0.0,
    @Column("default_physical_penetrate") val defaultPhysicalPenetrate: Double = 0.0,
    @Column("max_physical_penetrate") val maxPhysicalPenetrate: Double = 0.0,
    @Column("default_magic_penetrate") val defaultMagicPenetrate: Double = 0.0,
    @Column("max_magic_penetrate") val maxMagicPenetrate: Double = 0.0,
    @Column("default_life_steal") val defaultLifeSteal: Double = 0.0,
    @Column("max_life_steal") val maxLifeSteal: Double = 0.0,
    @Column("default_hp_recovery_rate") val defaultHpRecoveryRate: Double = 0.0,
    @Column("max_hp_recovery_rate") val maxHpRecoveryRate: Double = 0.0,
    @Column("default_energy_recovery_rate") val defaultEnergyRecoveryRate: Double = 0.0,
    @Column("max_energy_recovery_rate") val maxEnergyRecoveryRate: Double = 0.0,
    @Column("default_energy_reduce_rate") val defaultEnergyReduceRate: Double = 0.0,
    @Column("max_energy_reduce_rate") val maxEnergyReduceRate: Double = 0.0,
    @Column("default_accuracy") val defaultAccuracy: Double = 0.0,
    @Column("max_accuracy") val maxAccuracy: Double = 0.0,
    @Column("passive_skill_id_1") val passiveSkillId1: Int = 0,
    @Column("passive_skill_id_2") val passiveSkillId2: Int = 0,
    @Column("passive_skill_power") val passiveSkillPower: Int = 0,
    @Column("category_name") val categoryName: String = "",
    val outline: String = ""
) {
    val defaultProperty: Property
        get() = Property(
            defaultHp, defaultAtk, defaultMagicStr, defaultDef, defaultMagicDef,
            defaultPhysicalCritical, defaultMagicCritical, defaultWaveHpRecovery, defaultWaveEnergyRecovery,
            defaultDodge, defaultPhysicalPenetrate, defaultMagicPenetrate, defaultLifeSteal,
            defaultHpRecoveryRate, defaultEnergyRecoveryRate, defaultEnergyReduceRate, defaultAccuracy
        )

    val maxProperty: Property
        get() = Property(
            maxHp, maxAtk, maxMagicStr, maxDef, maxMagicDef,
            maxPhysicalCritical, maxMagicCritical, maxWaveHpRecovery, maxWaveEnergyRecovery,
            maxDodge, maxPhysicalPenetrate, maxMagicPenetrate, maxLifeSteal,
            maxHpRecoveryRate, maxEnergyRecoveryRate, maxEnergyReduceRate, maxAccuracy
        )

    fun getExEquipment(maxLevel: Int, subStatuses: List<ExSubStatus>): ExEquipment {
        return ExEquipment(
            exEquipmentId,
            name,
            description.replace("\\n", " "),
            rarity,
            category,
            talentId,
            clanBattleEquipFlag,
            defaultProperty,
            maxProperty,
            listOf(passiveSkillId1, passiveSkillId2).filter { it != 0 },
            categoryName,
            outline,
            maxLevel,
            subStatuses,
            passiveSkillPower
        )
    }
}

class ExEquipmentMaxLevel(
    val rarity: Int,
    @Column("max_level") val maxLevel: Int
)

class ExEquipmentEnhanceData(
    @Column("rankup_level") val rankUpLevel: Int,
    @Column("enhance_level") val enhanceLevel: Int,
    @Column("needed_point") val neededPoint: Int,
    /** Per point */
    @Column("needed_mana") val neededMana: Int
)

class ExEquipmentRankUpData(
    @Column("rankup_level") val rankUpLevel: Int,
    @Column("consume_gold") val consumeGold: Int
)

class ExEquipmentSubStatusData(
    @Column("ex_equipment_id") val exEquipmentId: Int,
    val status: Int,
    @Column("value_1") val value1: Int = 0,
    @Column("value_2") val value2: Int = 0,
    @Column("value_3") val value3: Int = 0,
    @Column("value_4") val value4: Int = 0,
    @Column("value_5") val value5: Int = 0
) {
    val subStatus: ExSubStatus
        get() = ExSubStatus(status, listOf(value1, value2, value3, value4, value5))
}

class UnitExEquipmentSlot(
    @Column("unit_id") val unitId: Int,
    @Column("slot_category_1") val slotCategory1: Int = 0,
    @Column("slot_category_2") val slotCategory2: Int = 0,
    @Column("slot_category_3") val slotCategory3: Int = 0
)
