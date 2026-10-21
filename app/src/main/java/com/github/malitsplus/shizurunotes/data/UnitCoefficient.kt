package com.github.malitsplus.shizurunotes.data

import com.github.malitsplus.shizurunotes.db.Column

class UnitCoefficient(
    @Column("hp_coefficient") var propertyHp: Double = 0.0,
    @Column("atk_coefficient") var propertyAtk: Double = 0.0,
    @Column("magic_str_coefficient") var propertyMagicStr: Double = 0.0,
    @Column("def_coefficient") var propertyDef: Double = 0.0,
    @Column("magic_def_coefficient") var propertyMagicDef: Double = 0.0,
    @Column("physical_critical_coefficient") var propertyPhysicalCritical: Double = 0.0,
    @Column("magic_critical_coefficient") var propertyMagicCritical: Double = 0.0,
    @Column("wave_hp_recovery_coefficient") var propertyWaveHpRecovery: Double = 0.0,
    @Column("wave_energy_recovery_coefficient") var propertyWaveEnergyRecovery: Double = 0.0,
    @Column("dodge_coefficient") var propertyDodge: Double = 0.0,
    @Column("physical_penetrate_coefficient") var propertyPhysicalPenetrate: Double = 0.0,
    @Column("magic_penetrate_coefficient") var propertyMagicPenetrate: Double = 0.0,
    @Column("life_steal_coefficient") var propertyLifeSteal: Double = 0.0,
    @Column("hp_recovery_rate_coefficient") var propertyHpRecoveryRate: Double = 0.0,
    @Column("energy_recovery_rate_coefficient") var propertyEnergyRecoveryRate: Double = 0.0,
    @Column("energy_reduce_rate_coefficient") var propertyEnergyReduceRate: Double = 0.0,
    @Column("accuracy_coefficient") var propertyAccuracy: Double = 0.0,
    @Column("skill_lv_coefficient") var skillLvCoefficient: Double = 0.0,
    @Column("exskill_evolution_coefficient") var exskillEvolutionCoefficient: Int = 0,
    @Column("overall_coefficient") var overallCoefficient: Double = 0.0,
    @Column("skill1_evolution_coefficient") var skill1EvolutionCoefficient: Int = 0,
    @Column("skill1_evolution_slv_coefficient") var skill1EvolutionSlvCoefficient: Double = 0.0,
    @Column("skill2_evolution_coefficient") var skill2EvolutionCoefficient: Int = 0,
    @Column("skill2_evolution_slv_coefficient") var skill2EvolutionSlvCoefficient: Double = 0.0,
    @Column("ub_evolution_coefficient") var ubEvolutionCoefficient: Int = 0,
    @Column("ub_evolution_slv_coefficient") var ubEvolutionSlvCoefficient: Double = 0.0,
    var property: Property? = null
) {
    init {
        if (property == null && (propertyHp != 0.0 || propertyAtk != 0.0)) {
            property = Property(
                propertyHp, propertyAtk, propertyMagicStr, propertyDef, propertyMagicDef,
                propertyPhysicalCritical, propertyMagicCritical, propertyWaveHpRecovery, propertyWaveEnergyRecovery,
                propertyDodge, propertyPhysicalPenetrate, propertyMagicPenetrate, propertyLifeSteal,
                propertyHpRecoveryRate, propertyEnergyRecoveryRate, propertyEnergyReduceRate, propertyAccuracy
            )
        }
    }
}
