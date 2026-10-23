package com.github.malitsplus.shizurunotes.data.action

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.Property
import com.github.malitsplus.shizurunotes.data.PropertyKey

class PassiveAction : ActionParameter() {

    private var propertyKey: PropertyKey = PropertyKey.unknown

    override fun childInit() {
        actionValues.add(ActionValue(actionValue2, actionValue3, null))
        propertyKey = when (actionDetail1) {
            1 -> PropertyKey.hp
            2 -> PropertyKey.atk
            3 -> PropertyKey.def
            4 -> PropertyKey.magicStr
            5 -> PropertyKey.magicDef
            6 -> PropertyKey.physicalCritical
            7 -> PropertyKey.magicCritical
            8 -> PropertyKey.dodge
            9 -> PropertyKey.lifeSteal
            10 -> PropertyKey.waveHpRecovery
            11 -> PropertyKey.waveEnergyRecovery
            12 -> PropertyKey.hpRecoveryRate
            13 -> PropertyKey.energyRecoveryRate
            14 -> PropertyKey.energyReduceRate
            15 -> PropertyKey.accuracy
            else -> PropertyKey.unknown
        }
    }

    fun propertyItem(level: Int): Property {
        return Property.getPropertyWithKeyAndValue(
            Property(),
            propertyKey,
            actionValue2.value + actionValue3.value * level
        )
    }

    override fun localizedDetail(level: Int, property: Property?): String {
        val valExpr = buildExpression(level, property)
        return I18N.getString(R.string.Raise_s1_s2, valExpr, propertyKey.description())
    }
}
