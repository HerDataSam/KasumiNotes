package com.github.malitsplus.shizurunotes.ui.shared

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.github.malitsplus.shizurunotes.common.Statics
import com.github.malitsplus.shizurunotes.data.Chara
import com.github.malitsplus.shizurunotes.data.Equipment
import com.github.malitsplus.shizurunotes.data.ExEquipment
import com.github.malitsplus.shizurunotes.data.ExLoadout
import com.github.malitsplus.shizurunotes.data.Minion
import com.github.malitsplus.shizurunotes.data.Property
import com.github.malitsplus.shizurunotes.data.Rarity6Status
import com.github.malitsplus.shizurunotes.data.RoleMastery
import com.github.malitsplus.shizurunotes.data.Skill
import com.github.malitsplus.shizurunotes.db.DBHelper.Companion.get
import com.github.malitsplus.shizurunotes.db.MasterExEquipment
import com.github.malitsplus.shizurunotes.db.MasterUniqueEquipment
import com.github.malitsplus.shizurunotes.db.MasterUnlockRarity6
import com.github.malitsplus.shizurunotes.db.PromotionStatus
import com.github.malitsplus.shizurunotes.db.UnitAttackPattern
import com.github.malitsplus.shizurunotes.db.UnitPromotion
import com.github.malitsplus.shizurunotes.db.UnitRarity
import com.github.malitsplus.shizurunotes.user.UserData
import com.github.malitsplus.shizurunotes.user.UserSettings
import com.github.malitsplus.shizurunotes.utils.LogUtils
import kotlin.concurrent.thread
import kotlin.math.min

class SharedViewModelChara : ViewModel() {

    val loadingFlag = MutableLiveData(false)
    val charaList = MutableLiveData<MutableList<Chara>>()

    var maxCharaLevel: Int = 0
    var maxCharaContentsLevel: Int = 0
    var maxCharaRank: Int = 0
    var maxCharaRarity: Int = 0
    var maxCharaContentsRank: Int = 0
    var maxCharaContentsEquipment: Int = 0
    var maxUniqueEquipmentLevel: Int = 0
    var maxEnemyLevel: Int = 0

    var selectedChara: Chara? = null
    var selectedMinion: MutableList<Minion>? = null
    var selectedRarity6Status: Rarity6Status? = null
    var useMyChara: Boolean = false
    var backFlag = false
    var exEquipments: List<ExEquipment> = emptyList()
    var selectedExEquipment: ExEquipment? = null

    var rankComparisonFrom: Int = 0
    var rankComparisonTo: Int = 0

    var equipmentComparisonFrom: Int = 0
    var equipmentComparisonTo: Int = 0

    var equipmentComparisonFromList: List<Int>? = null
    var equipmentComparisonToList: List<Int>? = null

    var selectedActionType: Int = 0
    var selectedActionDetails: Int = -1

    var nicknames: Map<Int, UserSettings.NicknameData>? = null
    var myCharaList: List<UserData.MyCharaData>? = null
    var myCharaTargetList: List<UserData.MyCharaData>? = null

    /***
     * 从数据库读取所有角色数据。
     * 此方法应该且仅应该在程序初始化时或数据库更新完成后使用。
     */
    fun loadData(equipmentMap: Map<Int, Equipment>) {
        if (charaList.value.isNullOrEmpty()) {
            var succeeded: Boolean
            loadingFlag.postValue(true)
            thread(start = true) {
                val innerCharaList = mutableListOf<Chara>()
                try {
                    loadUserSettings()
                    loadBasic(innerCharaList)
                    exEquipments = MasterExEquipment().getAll()
                    val exCategories = MasterExEquipment().getSlotCategories()
                    val roleMasteries = get().getRoleMasteries().groupBy { it.unitRoleId }.mapValues { RoleMastery.maxValues(it.value) }
                    loadMaxData()
                    // Querying each character is slow, so read the whole table once and group it
                    val rarities = get().getUnitRarityList().orEmpty().groupBy { it.unitId }
                    val promotionStatuses = get().getCharaPromotionStatus().orEmpty().groupBy { it.unitId }
                    val promotionBonuses = get().getCharaPromotionBonus().orEmpty().groupBy { it.unitId }
                    val promotions = get().getCharaPromotion().orEmpty().groupBy { it.unitId }
                    val attackPatterns = get().getUnitAttackPattern().orEmpty().groupBy { it.unitId }
                    innerCharaList.forEach {
                        it.exCandidates = ExLoadout.candidates(exEquipments, exCategories[it.unitId].orEmpty(), it.talent)
                        it.roleMastery = roleMasteries[it.role].orEmpty()
                        setCharaMaxData(it)
                        setCharaRarity(it, rarities[it.unitId].orEmpty())
                        setCharaPromotionStatus(it, promotionStatuses[it.unitId].orEmpty(), promotionBonuses[it.unitId].orEmpty())
                        setCharaEquipments(it, promotions[it.unitId].orEmpty(), equipmentMap)
                        setUniqueEquipment(it)
                        setRarity6Status(it)
                        setCharaStoryStatus(it)
                        setCharaDisplay(it)
                        setUnitNickname(it)
                        //it.setCharaPropertyMax()
                    }
                    setUnitSkillData(innerCharaList)
                    innerCharaList.forEach { setUnitAttackPattern(it, attackPatterns[it.unitId].orEmpty()) }
                    succeeded = true
                } catch (ex: Exception) {
                    succeeded = false
                    innerCharaList.clear()
                    LogUtils.file(LogUtils.E, "loadCharaData", ex.message)
                }
                charaList.postValue(innerCharaList)
                loadingFlag.postValue(false)
                callBack?.charaLoadFinished(succeeded)
            }
        }
    }

    private fun loadUserSettings() {
        nicknames = UserSettings.get().nicknames
        myCharaList = UserSettings.get().loadCharaData()
        myCharaTargetList = UserSettings.get().loadCharaData(suffix = UserSettings.TARGET)
        UserSettings.get().checkContentsMax()

        upgradeSetting()


    }

    private fun loadBasic(innerCharaList: MutableList<Chara>) {
        get().getCharaBase()?.forEach {
            val chara = Chara()
            it.setCharaBasic(chara)
            innerCharaList.add(chara)
        }
    }

    private fun loadMaxData() {
        maxCharaLevel = get().maxCharaLevel - 1
        maxCharaContentsLevel = UserSettings.get().contentsMaxLevel
        maxCharaRank = get().maxCharaRank
        maxCharaContentsRank = UserSettings.get().contentsMaxRank
        maxCharaContentsEquipment = UserSettings.get().contentsMaxEquipment
        maxUniqueEquipmentLevel = get().maxUniqueEquipmentLevel
        maxEnemyLevel = get().maxEnemyLevel
    }

    private fun setCharaMaxData(chara: Chara) {
        chara.maxCharaLevel = maxCharaLevel
        chara.maxCharaContentsLevel = maxCharaContentsLevel
        chara.maxCharaRank = maxCharaRank
        chara.maxCharaContentsRank = maxCharaContentsRank
        chara.maxCharaContentsEquipment = maxCharaContentsEquipment
        chara.maxUniqueEquipmentLevel = maxUniqueEquipmentLevel
    }

    // personalization function
    fun setCharaDisplay(chara: Chara) {
        myCharaList?.find { it.charaId == chara.charaId }?.let { myChara ->
            chara.displaySetting.level = min(myChara.level, maxCharaContentsLevel)
            chara.displaySetting.rank = myChara.rank
            chara.displaySetting.rarity = myChara.rarity
            chara.displaySetting.equipment = myChara.equipment
            chara.displaySetting.uniqueEquipment = myChara.uniqueEquipment
            chara.displaySetting.uniqueEquipment2 = myChara.uniqueEquipment2
            chara.displaySetting.loveLevel = myChara.loveLevel
            chara.displaySetting.skillLevel = myChara.skillLevels
            chara.displaySetting.exEquipment = myChara.exEquipment
            chara.displaySetting.exActiveSet = myChara.exActiveSet
            chara.displaySetting.exEnhance = myChara.exEnhance
            // TODO: setting
            //chara.displayLevel = myChara.level
            //chara.displayRank = myChara.rank
            //chara.displayRarity = myChara.rarity
            //chara.displayEquipments[chara.displayRank] = myChara.equipment
            //chara.displayUniqueEquipmentLevel = myChara.uniqueEquipment
            chara.isBookmarked = true
            chara.isBookmarkLocked = myChara.isBookmarkLocked

            myCharaTargetList?.find { it.charaId == chara.charaId }?.let { target ->
                chara.targetSetting.rank = target.rank
                chara.targetSetting.equipment = target.equipment
                //chara.targetSetting.rank = target.rank
                // TODO: setting
                //chara.targetRank = target.rank
                //chara.targetEquipments = target.equipment
                //chara.targetEquipmentNumber = target.equipment.count { it > 0 }
                // Target rarity? target unique equipments?
            }
        } ?: run {
            chara.displaySetting.level = chara.maxCharaContentsLevel
            chara.displaySetting.rank = chara.maxCharaContentsRank
            chara.displaySetting.rarity = chara.maxCharaRarity
            chara.displaySetting.equipment = chara.getEquipmentList(chara.maxCharaContentsEquipment)
            // TODO: setting
            //chara.displayLevel = chara.maxCharaContentsLevel
            //chara.displayRank = chara.maxCharaContentsRank
            //chara.displayRarity = chara.maxCharaRarity
            //chara.displayEquipments[chara.displayRank] = chara.getEquipmentList(chara.maxCharaContentsEquipment)

            if (chara.uniqueEquipment == Equipment.getNull) {
                //chara.displayUniqueEquipmentLevel = 0
                chara.displaySetting.uniqueEquipment = 0
                chara.displaySetting.uniqueEquipment2 = 0
            } else {
                chara.displaySetting.uniqueEquipment = chara.maxUniqueEquipmentLevel

                if (chara.uniqueEquipment2 != Equipment.getNull)
                    chara.displaySetting.uniqueEquipment2 = 5
                //a.maxUniqueEquipmentLevel
            }
        }

        chara.setCharaProperty()
    }

    private fun setCharaRarity(chara: Chara, rarities: List<UnitRarity>) {
        chara.maxCharaRarity = rarities.maxOfOrNull { it.rarity } ?: 5
        if (maxCharaRarity < chara.maxCharaRarity)
            maxCharaRarity = chara.maxCharaRarity
        rarities.forEach {
            if (it.rarity == 6) {
                chara.maxCharaRarity = 6
                chara.displaySetting.rarity = 6
                chara.maxCharaLoveLevel = 12
                chara.iconUrl = Statics.ICON_URL.format(chara.prefabId + 60)
                chara.imageUrl = Statics.FULL_IMAGE_URL.format(chara.prefabId + 60)
            }
            chara.rarityProperty[it.rarity] = it.property
            chara.rarityPropertyGrowth[it.rarity] = it.propertyGrowth
        }
    }

    private fun setCharaStoryStatus(chara: Chara) {
        //var property = Property()
        //var charaId = 0
        //var loveLevel = 1
        //chara.storyProperty[1] = property
        get().getCharaStoryStatus(chara.charaId)?.forEach {
            //if (charaId == it.chara_id_1) {
            /* //fill the love_level gap, but maybe it does not need?
            for (i in loveLevel..it.love_level) {
                if (charaId == chara.charaId)
                    chara.storyProperty[it.love_level] = property
                else {
                    if (chara.otherStoryProperty[charaId].isNullOrEmpty()) {
                        chara.otherStoryProperty[charaId] = mutableMapOf()
                    }
                    chara.otherStoryProperty[charaId]?.set(it.love_level, property)
                }
            }*/
            // current love_level property
            //property = property.plus(it.getCharaStoryStatus(chara))
            //chara.storyStatusList.add(it.getCharaStoryStatus(chara))
            //}
            //else {
            // reset for new chara
            //charaId = it.chara_id_1
            //property = Property()
            //property = property.plus(it.getCharaStoryStatus(chara))
            //chara.storyStatusList.add(it.getCharaStoryStatus(chara))
            //}
            //loveLevel = it.love_level

            // add love_level
            if (it.charaId1 == chara.charaId) {
                chara.storyStatusList.add(it.getCharaStoryStatus(chara))
                //chara.storyProperty[it.love_level] = property
            } else {
                if (chara.otherStoryProperty[it.charaId1].isNullOrEmpty()) {
                    chara.otherStoryProperty[it.charaId1] = mutableListOf(it.getCharaStoryStatus(chara))
                    //chara.otherStoryProperty[charaId]?.set(1, Property())
                } else {
                    chara.otherStoryProperty[it.charaId1]?.add(it.getCharaStoryStatus(chara))
                }
            }
        }
        // TODO: save love level
        chara.displaySetting.loveLevel = when (chara.displaySetting.rarity) {
            6 -> 12
            in 1..2 -> 4
            else -> 8
        }
        chara.otherStoryProperty.entries.forEach { entry ->
            val possibleChara = myCharaList?.find { it.charaId == entry.key }
            if (possibleChara != null) {
                chara.otherLoveLevel[entry.key] = possibleChara.loveLevel
            } else {
                if (myCharaList.isNullOrEmpty()) {
                    // The character list isn't fully loaded yet, so it's unknown whether the other character has 6★. Rely on the story data
                    chara.otherLoveLevel[entry.key] = entry.value.maxOf { it.loveLevel }
                } else
                    chara.otherLoveLevel[entry.key] = 1
            }
        }
    }

    private fun setCharaPromotionStatus(chara: Chara, statuses: List<PromotionStatus>, bonuses: List<PromotionStatus>) {
        val promotionStatus = mutableMapOf<Int, Property>()
        statuses.forEach {
            promotionStatus[it.promotionLevel] = it.promotionStatus
        }
        chara.promotionStatus = promotionStatus

        val promotionBonus = mutableMapOf<Int, Property>()
        val maxPromotionLevel = promotionStatus.keys.maxByOrNull { it } ?: 1
        if (maxPromotionLevel >= 20) {
            bonuses.forEach {
                promotionBonus[it.promotionLevel] = it.promotionStatus
            }
        }
        chara.promotionBonus = promotionBonus
    }

    private fun setCharaEquipments(chara: Chara, promotions: List<UnitPromotion>, equipmentMap: Map<Int, Equipment>) {
        val rankEquipments = mutableMapOf<Int, List<Equipment>>()
        val displayEquipments = mutableMapOf<Int, MutableList<Int>>()
        promotions.forEach { slots ->
            val equipmentList = mutableListOf<Equipment>()
            val equipmentLevel = mutableListOf<Int>()
            slots.charaSlots.forEach { id ->
                equipmentMap[id]?.let {
                    equipmentList.add(it)
                    equipmentLevel.add(it.maxEnhanceLevel)
                    it.addCharaEquipmentLink(chara.unitId, chara.prefabId, chara.searchAreaWidth, slots.promotionLevel)
                }
            }
            rankEquipments[slots.promotionLevel] = equipmentList
            displayEquipments[slots.promotionLevel] = equipmentLevel
        }
        chara.rankEquipments = rankEquipments
        chara.displayEquipments = displayEquipments
    }

    private fun setUniqueEquipment(chara: Chara) {
        val uniqueEquipments = MasterUniqueEquipment().getCharaUniqueEquipment(chara)

        when (uniqueEquipments.size) {
            0 -> {}
            1 -> chara.uniqueEquipment = uniqueEquipments[0]
            else -> {
                chara.uniqueEquipment = uniqueEquipments[0]
                chara.uniqueEquipment2 = uniqueEquipments[1]
            }
        }
    }

    private fun setRarity6Status(chara: Chara) {
        chara.rarity6Status = MasterUnlockRarity6().getCharaUnlockRarity6(chara)
    }

    private fun setUnitSkillData(charas: List<Chara>) {
        val unitSkills = get().getUnitSkillData().orEmpty().associateBy { it.unitId }
        val charaSkills = charas.map { chara ->
            chara to listOfNotNull(chara.unitId, chara.unitConversionId.takeIf { chara.isConvertible })
                .flatMap { unitSkills[it]?.getSkills(chara).orEmpty() }
        }
        val skillData = get().getSkillData(charaSkills.flatMap { it.second }.map { it.first }.toSet()).orEmpty().associateBy { it.skillId }
        val actionData = get().getSkillActions(skillData.values.flatMap { it.actions }.toSet()).orEmpty().associateBy { it.actionId }
        charaSkills.forEach { (chara, skills) ->
            skills.mapTo(chara.skills) { (id, skillClass) -> Skill(id, skillClass, 0, skillData[id]) { actionData[it] } }
        }
    }

    private fun setUnitAttackPattern(chara: Chara, patterns: List<UnitAttackPattern>) {
        patterns.forEach {
            chara.attackPatternList.add(
                it.attackPattern.setItems(
                    chara.skills,
                    chara.atkType
                )
            )
        }
    }

    fun setUnitNickname(chara: Chara) {
        nicknames!![chara.charaId]?.let { nickname ->
            chara.shortName = nickname.shortNickname
            chara.shortestName = nickname.shortestNickname
        }
    }

    fun mSetSelectedChara(chara: Chara?) {
        chara?.apply {
            skills.forEach {
                it.setActionDescriptions(chara.displaySetting.level, chara.charaProperty)
            }
        }
        this.selectedChara = chara
    }

    fun loadExternalData() {
        nicknames = UserSettings.get().nicknames
        charaList.value?.forEach {
            setUnitNickname(it)
        }
    }

    fun loadCharaMaxData() {
        if (charaList.value.isNullOrEmpty()) return
        loadMaxData()
        charaList.value?.forEach {
            setCharaMaxData(it)
            setCharaDisplay(it)
        }
    }

    fun updateChara(chara: Chara) {
        charaList.value?.let { list ->
            val index = list.indexOfFirst { it.charaId == chara.charaId }
            list.set(index, chara)
        }
        charaList.value?.forEach {
            it.apply {
                if (this.otherLoveLevel.containsKey(chara.charaId)) {
                    this.otherLoveLevel[chara.charaId] = chara.displaySetting.loveLevel
                }
            }
        }
    }

    private fun upgradeSetting() {
        var upgraded = false
        myCharaList?.forEach {
            if (it.loveLevel == 0 || it.skillLevels.isNullOrEmpty()) {
                val targetLoveLevel = when (it.rarity) {
                    in 1..2 -> 4
                    6 -> 12
                    else -> 8
                }
                UserSettings.get().saveCharaData(
                    it.charaId, it.rarity, it.level, it.rank,
                    it.equipment, it.uniqueEquipment, it.uniqueEquipment2,
                    targetLoveLevel, mutableListOf(it.level, it.level, it.level, it.level), it.isBookmarkLocked,
                    it.exEquipment, it.exActiveSet, it.exEnhance
                )
                upgraded = true
            }
        }
        if (upgraded)
            myCharaList = UserSettings.get().loadCharaData()

        upgraded = false
        myCharaTargetList?.forEach {
            if (it.loveLevel == 0 || it.skillLevels.isNullOrEmpty()) {
                val targetLoveLevel = when (it.rarity) {
                    in 1..2 -> 4
                    6 -> 12
                    else -> 8
                }
                UserSettings.get().saveCharaData(
                    it.charaId, it.rarity, it.level, it.rank,
                    it.equipment, it.uniqueEquipment, it.uniqueEquipment2,
                    targetLoveLevel, mutableListOf(it.level, it.level, it.level, it.level), it.isBookmarkLocked,
                    it.exEquipment, it.exActiveSet, it.exEnhance, UserSettings.TARGET
                )
            }
            upgraded = true
        }
        if (upgraded)
            myCharaTargetList = UserSettings.get().loadCharaData(suffix = UserSettings.TARGET)
    }

    fun selectCharaById(unitId: Int) {
        charaList.value?.forEach {
            if (it.unitId == unitId)
                selectedChara = it
        }
    }

    var callBack: MasterCharaCallBack? = null

    interface MasterCharaCallBack {
        fun charaLoadFinished(succeeded: Boolean)
    }
}