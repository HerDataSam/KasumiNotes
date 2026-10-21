package com.github.malitsplus.shizurunotes.db

import com.github.malitsplus.shizurunotes.data.Property

class UnitRarity(
    @Column("unit_id") val unitId: Int,
    val rarity: Int = 0,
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
    @Column("hp_growth") val hpGrowth: Double = 0.0,
    @Column("atk_growth") val atkGrowth: Double = 0.0,
    @Column("magic_str_growth") val magicStrGrowth: Double = 0.0,
    @Column("def_growth") val defGrowth: Double = 0.0,
    @Column("magic_def_growth") val magicDefGrowth: Double = 0.0,
    @Column("physical_critical_growth") val physicalCriticalGrowth: Double = 0.0,
    @Column("magic_critical_growth") val magicCriticalGrowth: Double = 0.0,
    @Column("wave_hp_recovery_growth") val waveHpRecoveryGrowth: Double = 0.0,
    @Column("wave_energy_recovery_growth") val waveEnergyRecoveryGrowth: Double = 0.0,
    @Column("dodge_growth") val dodgeGrowth: Double = 0.0,
    @Column("physical_penetrate_growth") val physicalPenetrateGrowth: Double = 0.0,
    @Column("magic_penetrate_growth") val magicPenetrateGrowth: Double = 0.0,
    @Column("life_steal_growth") val lifeStealGrowth: Double = 0.0,
    @Column("hp_recovery_rate_growth") val hpRecoveryRateGrowth: Double = 0.0,
    @Column("energy_recovery_rate_growth") val energyRecoveryRateGrowth: Double = 0.0,
    @Column("energy_reduce_rate_growth") val energyReduceRateGrowth: Double = 0.0,
    @Column("accuracy_growth") val accuracyGrowth: Double = 0.0
) {
    val property: Property
        get() = Property(
            hp, atk, magicStr, def, magicDef,
            physicalCritical, magicCritical, waveHpRecovery, waveEnergyRecovery,
            dodge, physicalPenetrate, magicPenetrate, lifeSteal,
            hpRecoveryRate, energyRecoveryRate, energyReduceRate, accuracy
        )

    val propertyGrowth: Property
        get() = Property(
            hpGrowth, atkGrowth, magicStrGrowth, defGrowth, magicDefGrowth,
            physicalCriticalGrowth, magicCriticalGrowth, waveHpRecoveryGrowth, waveEnergyRecoveryGrowth,
            dodgeGrowth, physicalPenetrateGrowth, magicPenetrateGrowth, lifeStealGrowth,
            hpRecoveryRateGrowth, energyRecoveryRateGrowth, energyReduceRateGrowth, accuracyGrowth
        )
}
