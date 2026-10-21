package com.github.malitsplus.shizurunotes.db

import com.github.malitsplus.shizurunotes.data.Property

class UnlockRarity6Data(
    @Column("unit_id") val unitId: Int,
    @Column("slot_id") val slotId: Int = 0,
    @Column("unlock_level") val unlockLevel: Int = 0,
    @Column("unlock_flag") val unlockFlag: Int = 0,
    @Column("consume_gold") val consumeGold: Int = 0,
    @Column("material_type") val materialType: Int = 0,
    @Column("material_id") val materialId: Int = 0,
    @Column("material_count") val materialCount: Int = 0,
    val hp: Int = 0,
    val atk: Int = 0,
    @Column("magic_str") val magicStr: Int = 0,
    val def: Int = 0,
    @Column("magic_def") val magicDef: Int = 0,
    @Column("physical_critical") val physicalCritical: Int = 0,
    @Column("magic_critical") val magicCritical: Int = 0,
    @Column("wave_hp_recovery") val waveHpRecovery: Int = 0,
    @Column("wave_energy_recovery") val waveEnergyRecovery: Int = 0,
    val dodge: Int = 0,
    @Column("physical_penetrate") val physicalPenetrate: Int = 0,
    @Column("magic_penetrate") val magicPenetrate: Int = 0,
    @Column("life_steal") val lifeSteal: Int = 0,
    @Column("hp_recovery_rate") val hpRecoveryRate: Int = 0,
    @Column("energy_recovery_rate") val energyRecoveryRate: Int = 0,
    @Column("energy_reduce_rate") val energyReduceRate: Int = 0,
    val accuracy: Int = 0
) {
    val property: Property
        get() = Property(
            hp.toDouble(), atk.toDouble(), magicStr.toDouble(), def.toDouble(), magicDef.toDouble(),
            physicalCritical.toDouble(), magicCritical.toDouble(), waveHpRecovery.toDouble(), waveEnergyRecovery.toDouble(),
            dodge.toDouble(), physicalPenetrate.toDouble(), magicPenetrate.toDouble(), lifeSteal.toDouble(),
            hpRecoveryRate.toDouble(), energyRecoveryRate.toDouble(), energyReduceRate.toDouble(), accuracy.toDouble()
        )
}
