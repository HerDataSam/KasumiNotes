package com.github.malitsplus.shizurunotes.db

import com.github.malitsplus.shizurunotes.data.Chara
import com.github.malitsplus.shizurunotes.data.Equipment
import com.github.malitsplus.shizurunotes.data.Property

class UniqueEquipmentData(
    @Column("equipment_id") val equipmentId: Int,
    @Column("equipment_name") val equipmentName: String = "",
    val description: String = "",
    @Column("promotion_level") val promotionLevel: Int = 0,
    @Column("craft_flg") val craftFlg: Int = 0,
    @Column("equipment_enhance_point") val equipmentEnhancePoint: Int = 0,
    @Column("sale_price") val salePrice: Int = 0,
    @Column("require_level") val requireLevel: Int = 0,
    val hp: Double = 0.0,
    val atk: Double = 0.0,
    @Column("magic_str") val magicStr: Double = 0.0,
    val def: Double = 0.0,
    @Column("magic_def") val magicDef: Double = 0.0,
    @Column("physical_critical") val physicalCritical: Double = 0.0,
    @Column("magic_critical") val magicCritical: Double = 0.0,
    @Column("wave_hp_recovery") val waveHpRecovery: Double = 0.0,
    @Column("wave_energy_recovery") val waveEnergyRecovery: Double = 0.0,
    val dodge: Double = 0.0,
    @Column("physical_penetrate") val physicalPenetrate: Double = 0.0,
    @Column("magic_penetrate") val magicPenetrate: Double = 0.0,
    @Column("life_steal") val lifeSteal: Double = 0.0,
    @Column("hp_recovery_rate") val hpRecoveryRate: Double = 0.0,
    @Column("energy_recovery_rate") val energyRecoveryRate: Double = 0.0,
    @Column("energy_reduce_rate") val energyReduceRate: Double = 0.0,
    val accuracy: Double = 0.0,
    @Column("item_id_1") val itemId1: Int = 0,
    @Column("consume_num_1") val consumeNum1: Int = 0,
    @Column("item_id_2") val itemId2: Int = 0,
    @Column("consume_num_2") val consumeNum2: Int = 0,
    @Column("item_id_3") val itemId3: Int = 0,
    @Column("consume_num_3") val consumeNum3: Int = 0,
    @Column("item_id_4") val itemId4: Int = 0,
    @Column("consume_num_4") val consumeNum4: Int = 0,
    @Column("item_id_5") val itemId5: Int = 0,
    @Column("consume_num_5") val consumeNum5: Int = 0,
    @Column("item_id_6") val itemId6: Int = 0,
    @Column("consume_num_6") val consumeNum6: Int = 0,
    @Column("item_id_7") val itemId7: Int = 0,
    @Column("consume_num_7") val consumeNum7: Int = 0,
    @Column("item_id_8") val itemId8: Int = 0,
    @Column("consume_num_8") val consumeNum8: Int = 0,
    @Column("item_id_9") val itemId9: Int = 0,
    @Column("consume_num_9") val consumeNum9: Int = 0,
    @Column("item_id_10") val itemId10: Int = 0,
    @Column("consume_num_10") val consumeNum10: Int = 0,
    @Column("equip_slot") val equipSlot: Int = 0
) {
    fun getCharaUniqueEquipment(chara: Chara): Equipment {
        val enhanceData = DBHelper.get().getUniqueEquipmentEnhance(chara.unitId, equipSlot)
        val uniqueEquipEnhanceProperties = ArrayList<Property>()
        enhanceData?.forEach { rawData ->
            uniqueEquipEnhanceProperties.add(rawData.property)
        }
        return Equipment(
            equipmentId,
            equipmentName,
            description.replace("\\n", ""),
            promotionLevel,
            craftFlg,
            equipmentEnhancePoint,
            salePrice,
            requireLevel,
            chara.getMaxUniqueEquipmentLevel(equipSlot),
            property,
            uniqueEquipEnhanceProperties,
            "",
            0
        )
    }

    val property: Property
        get() = Property(
            hp, atk, magicStr, def, magicDef,
            physicalCritical, magicCritical, waveHpRecovery, waveEnergyRecovery,
            dodge, physicalPenetrate, magicPenetrate, lifeSteal,
            hpRecoveryRate, energyRecoveryRate, energyReduceRate, accuracy
        )
}
