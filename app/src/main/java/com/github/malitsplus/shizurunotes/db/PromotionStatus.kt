package com.github.malitsplus.shizurunotes.db

import com.github.malitsplus.shizurunotes.data.Property

class PromotionStatus(
    @Column("unit_id") val unitId: Int,
    @Column("promotion_level") val promotionLevel: Int = 0,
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
    val accuracy: Double = 0.0
) {
    val promotionStatus: Property
        get() = Property(
            hp, atk, magicStr, def, magicDef,
            physicalCritical, magicCritical, waveHpRecovery, waveEnergyRecovery,
            dodge, physicalPenetrate, magicPenetrate, lifeSteal,
            hpRecoveryRate, energyRecoveryRate, energyReduceRate, accuracy
        )
}
