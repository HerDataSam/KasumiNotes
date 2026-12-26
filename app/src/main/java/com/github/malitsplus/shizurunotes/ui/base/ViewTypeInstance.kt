package com.github.malitsplus.shizurunotes.ui.base

import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.data.EnemyWave
import com.github.malitsplus.shizurunotes.data.Relic
import com.github.malitsplus.shizurunotes.data.RewardTotal
import com.github.malitsplus.shizurunotes.data.Tabs
import com.github.malitsplus.shizurunotes.data.AttackPattern
import com.github.malitsplus.shizurunotes.data.Chara
import com.github.malitsplus.shizurunotes.data.CharaEquipmentLink
import com.github.malitsplus.shizurunotes.data.ContentRow
import com.github.malitsplus.shizurunotes.data.Enemy
import com.github.malitsplus.shizurunotes.data.Equipment
import com.github.malitsplus.shizurunotes.data.ExEquipment
import com.github.malitsplus.shizurunotes.data.EventSchedule
import com.github.malitsplus.shizurunotes.data.GachaSchedule
import com.github.malitsplus.shizurunotes.data.HatsuneStage
import com.github.malitsplus.shizurunotes.data.InGameStatComparison
import com.github.malitsplus.shizurunotes.data.Item
import com.github.malitsplus.shizurunotes.data.Minion
import com.github.malitsplus.shizurunotes.data.PictureGrid
import com.github.malitsplus.shizurunotes.data.PointReward
import com.github.malitsplus.shizurunotes.data.Property
import com.github.malitsplus.shizurunotes.data.PropertyKey
import com.github.malitsplus.shizurunotes.data.QuestArea
import com.github.malitsplus.shizurunotes.data.Rarity6Status
import com.github.malitsplus.shizurunotes.data.SecretDungeon
import com.github.malitsplus.shizurunotes.data.SecretDungeonPeriod
import com.github.malitsplus.shizurunotes.data.Section
import com.github.malitsplus.shizurunotes.data.Skill
import com.github.malitsplus.shizurunotes.data.Stepper
import com.github.malitsplus.shizurunotes.data.SrtPanel
import com.github.malitsplus.shizurunotes.data.TowerArea
import com.github.malitsplus.shizurunotes.data.WaveGroup
import com.github.malitsplus.shizurunotes.data.extension.Extension
import com.github.malitsplus.shizurunotes.db.BattleEffect
import com.github.malitsplus.shizurunotes.db.PresetTeam
import com.github.malitsplus.shizurunotes.db.RewardGroup
import com.github.malitsplus.shizurunotes.db.SpecialBattleMode
import com.github.malitsplus.shizurunotes.ui.analyze.AnalyzeViewModel
import com.github.malitsplus.shizurunotes.ui.menu.MenuEntry

data class SpaceVT(
    override val data: Int = 25,
    override val layoutId: Int = R.layout.item_space,
    override val isUserInteractionEnabled: Boolean = false
) : ViewType<Int>

data class DividerVT(
    override val data: Int = 0,
    override val layoutId: Int = R.layout.item_divider,
    override val isUserInteractionEnabled: Boolean = false
) : ViewType<Int>

data class CharaProfileVT(
    override val data: Chara,
    override val layoutId: Int = R.layout.item_chara_profile,
    override val isUserInteractionEnabled: Boolean = false
) : ViewType<Chara>

data class CharaUniqueEquipmentVT(
    override val data: Equipment,
    override val layoutId: Int = R.layout.item_chara_unique_equipment,
    override val isUserInteractionEnabled: Boolean = true
) : ViewType<Equipment>

data class CharaLoveLevelVT(
    override val data: Map.Entry<Int, Int>,
    override val layoutId: Int = R.layout.item_chara_love_level_modify,
    override val isUserInteractionEnabled: Boolean = true
) : ViewType<Map.Entry<Int, Int>>

data class CharaRarity6StatusVT(
    override val data: List<Rarity6Status>,
    override val layoutId: Int = R.layout.item_chara_rarity_6,
    override val isUserInteractionEnabled: Boolean = true
) : ViewType<List<Rarity6Status>>

data class ExLoadoutVT(
    override val data: Chara,
    override val layoutId: Int = R.layout.item_ex_loadout,
    override val isUserInteractionEnabled: Boolean = false
) : ViewType<Chara>

/***
 * @param data null = remove the equipment
 */
data class ExEquipmentVT(
    override val data: ExEquipment?,
    override val layoutId: Int = R.layout.item_ex_equipment,
    override val isUserInteractionEnabled: Boolean = true
) : ViewType<ExEquipment?>

data class EquipmentBasicVT(
    override val data: Equipment,
    override val layoutId: Int = R.layout.item_equipment_basic,
    override val isUserInteractionEnabled: Boolean = true
) : ViewType<Equipment>

data class ItemBasicVT(
    override val data: Item,
    override val layoutId: Int = R.layout.item_item_basic,
    override val isUserInteractionEnabled: Boolean = true
) : ViewType<Item>

data class ItemIconVT(
    override val data: Item,
    override val layoutId: Int = R.layout.item_item_icon,
    override val isUserInteractionEnabled: Boolean = true
) : ViewType<Item>

data class PropertyVT(
    override val data: Map.Entry<PropertyKey, Int>,
    override val layoutId: Int = R.layout.item_property,
    override val isUserInteractionEnabled: Boolean = false
) : ViewType<Map.Entry<PropertyKey, Int>>

data class EquipmentLevelVT(
    /** Lowest, highest and selected level */
    override val data: Triple<Int, Int, Int>,
    override val layoutId: Int = R.layout.item_equipment_level,
    override val isUserInteractionEnabled: Boolean = true
) : ViewType<Triple<Int, Int, Int>>

data class StepperVT(
    override val data: Stepper,
    override val layoutId: Int = R.layout.item_stepper,
    override val isUserInteractionEnabled: Boolean = true
) : ViewType<Stepper>

data class EquipmentVT(
    override val data: Equipment,
    override val layoutId: Int = R.layout.item_grid_icon_equipment,
    override val isUserInteractionEnabled: Boolean = true
) : ViewType<Equipment>

data class UniqueEquipmentVT(
    override val data: Chara,
    override val layoutId: Int = R.layout.item_unique_equipment,
    override val isUserInteractionEnabled: Boolean = true
) : ViewType<Chara>

data class EquipmentCraftVT(
    override val data: Map.Entry<Item, Int>,
    override val layoutId: Int = R.layout.item_equipment_craft_num,
    override val isUserInteractionEnabled: Boolean = true
) : ViewType<Map.Entry<Item, Int>>

data class EquipmentCharaLinkVT(
    override val data: CharaEquipmentLink,
    override val layoutId: Int = R.layout.item_equipment_chara_link,
    override val isUserInteractionEnabled: Boolean = false
) : ViewType<CharaEquipmentLink>

data class TextTagVT(
    override val data: String,
    override val layoutId: Int = R.layout.item_text_tag,
    override val isUserInteractionEnabled: Boolean = false
) : ViewType<String>

data class TextTagExtVT(
    override val data: Pair<String, String>,
    override val layoutId: Int = R.layout.item_text_tag_with_string,
    override val isUserInteractionEnabled: Boolean = false
) : ViewType<Pair<String, String>>

data class EnemyBasicVT(
    override val data: Enemy,
    override val layoutId: Int = R.layout.item_enemy_basic,
    override val isUserInteractionEnabled: Boolean = false
) : ViewType<Enemy>

data class EnemyChildVT(
    override val data: Enemy,
    override val layoutId: Int = R.layout.item_enemy_child,
    override val isUserInteractionEnabled: Boolean = false
) : ViewType<Enemy>

data class AttackPatternVT(
    override val data: AttackPattern.AttackPatternItem,
    override val layoutId: Int = R.layout.item_attack_pattern,
    override val isUserInteractionEnabled: Boolean = false
) : ViewType<AttackPattern.AttackPatternItem>

data class EnemySkillVT(
    override val data: Skill,
    override val layoutId: Int = R.layout.item_enemy_skill,
    override val isUserInteractionEnabled: Boolean = true
) : ViewType<Skill>

data class StringIntVT(
    override val data: Map.Entry<String, Int>,
    override val layoutId: Int = R.layout.item_resist_property,
    override val isUserInteractionEnabled: Boolean = false
) : ViewType<Map.Entry<String, Int>>

data class MinionBasicVT(
    override val data: Minion,
    override val layoutId: Int = R.layout.item_minion_basic,
    override val isUserInteractionEnabled: Boolean = false
) : ViewType<Minion>

data class CharaListVT(
    override val data: Chara,
    override val layoutId: Int = R.layout.item_chara,
    override val isUserInteractionEnabled: Boolean = true
) : ViewType<Chara>

data class InGameStatComparisonVT(
    override val data: InGameStatComparison,
    override val layoutId: Int = R.layout.item_comparison_in_game_stats,
    override val isUserInteractionEnabled: Boolean = false
) : ViewType<InGameStatComparison>

data class DescriptionVT(
    override val data: String,
    override val layoutId: Int = R.layout.item_description,
    override val isUserInteractionEnabled: Boolean = false
) : ViewType<String>

data class QuestAreaVT(
    override val data: QuestArea,
    override val layoutId: Int = R.layout.item_quest_area,
    override val isUserInteractionEnabled: Boolean = true
) : ViewType<QuestArea>

data class HatsuneStageVT(
    override val data: HatsuneStage,
    override val layoutId: Int = R.layout.item_hatsune_stage,
    override val isUserInteractionEnabled: Boolean = true
) : ViewType<HatsuneStage>

data class EnemyWaveVT(
    override val data: EnemyWave,
    override val layoutId: Int = R.layout.item_enemy_wave,
    override val isUserInteractionEnabled: Boolean = true
) : ViewType<EnemyWave>

data class RewardTotalVT(
    override val data: RewardTotal,
    override val layoutId: Int = R.layout.item_reward_total,
    override val isUserInteractionEnabled: Boolean = true
) : ViewType<RewardTotal>

data class PictureGridVT(
    override val data: PictureGrid,
    override val layoutId: Int = R.layout.item_picture_grid,
    override val isUserInteractionEnabled: Boolean = true
) : ViewType<PictureGrid>

data class RelicVT(
    override val data: Relic,
    override val layoutId: Int = R.layout.item_relic,
    override val isUserInteractionEnabled: Boolean = true
) : ViewType<Relic>

data class PointRewardVT(
    override val data: PointReward,
    override val layoutId: Int = R.layout.item_point_reward,
    override val isUserInteractionEnabled: Boolean = false
) : ViewType<PointReward>

data class TabsVT(
    override val data: Tabs,
    override val layoutId: Int = R.layout.item_tabs,
    override val isUserInteractionEnabled: Boolean = true
) : ViewType<Tabs>

data class TowerAreaVT(
    override val data: TowerArea,
    override val layoutId: Int = R.layout.item_tower_area,
    override val isUserInteractionEnabled: Boolean = true
) : ViewType<TowerArea>

data class TowerWaveVT(
    override val data: Map.Entry<String, WaveGroup>,
    override val layoutId: Int = R.layout.item_tower_wave,
    override val isUserInteractionEnabled: Boolean = true
) : ViewType<Map.Entry<String, WaveGroup>>

data class PropertyGroupVT(
    override val data: Property,
    override val layoutId: Int = R.layout.item_property_group,
    override val isUserInteractionEnabled: Boolean = false
) : ViewType<Property>

data class AnalyzePanelVT(
    override val data: AnalyzeViewModel,
    override val layoutId: Int = R.layout.item_analyze_adjust,
    override val isUserInteractionEnabled: Boolean = true
) : ViewType<AnalyzeViewModel>

data class ContentRowVT(
    override val data: ContentRow,
    override val layoutId: Int = if (data.link == null) R.layout.item_content_row else R.layout.item_content_card,
    override val isUserInteractionEnabled: Boolean = data.link != null
) : ViewType<ContentRow>

data class SectionVT(
    override val data: Section,
    override val layoutId: Int = R.layout.item_section,
    override val isUserInteractionEnabled: Boolean = true
) : ViewType<Section>

data class HintTextVT(
    override val data: String,
    override val layoutId: Int = R.layout.item_hint_text,
    override val isUserInteractionEnabled: Boolean = false
) : ViewType<String>

data class CharaIconVT(
    override val data: Chara,
    override val layoutId: Int = R.layout.item_grid_icon_chara,
    override val isUserInteractionEnabled: Boolean = true
) : ViewType<Chara>

data class CharaIconComparisonVT(
    override val data: Chara,
    override val layoutId: Int = R.layout.item_grid_icon_chara_comparison,
    override val isUserInteractionEnabled: Boolean = true
) : ViewType<Chara>

data class CharaIconOnOffVT(
    override val data: Pair<Chara, Boolean>,
    override val layoutId: Int = R.layout.item_grid_icon_chara_disable,
    override val isUserInteractionEnabled: Boolean = true
) : ViewType<Pair<Chara, Boolean>>

data class CharaIconUrlVT(
    override val data: String,
    override val layoutId: Int = R.layout.item_grid_icon_chara_url,
    override val isUserInteractionEnabled: Boolean = false
) : ViewType<String>

data class CharaTargetVT(
    override val data: Chara,
    override val layoutId: Int = R.layout.item_my_chara_target,
    override val isUserInteractionEnabled: Boolean = true
) : ViewType<Chara>

data class GachaListVT(
    override val data: GachaSchedule,
    override val layoutId: Int = R.layout.item_gacha,
    override val isUserInteractionEnabled: Boolean = true
) : ViewType<GachaSchedule>

data class GachaDetailsVT(
    override val data: GachaSchedule,
    override val layoutId: Int = R.layout.item_gacha_details,
    override val isUserInteractionEnabled: Boolean = false
) : ViewType<GachaSchedule>

data class ExtensionVT(
    override val data: Extension,
    override val layoutId: Int = R.layout.item_extension_class,
    override val isUserInteractionEnabled: Boolean = true
) : ViewType<Extension>

data class SrtListVT(
    override val data: SrtPanel,
    override val layoutId: Int = R.layout.item_srt_list,
    override val isUserInteractionEnabled: Boolean = true
) : ViewType<SrtPanel>

data class SrtGridVT(
    override val data: Pair<SrtPanel, Boolean>,
    override val layoutId: Int = R.layout.item_grid_icon_srt,
    override val isUserInteractionEnabled: Boolean = true
) : ViewType<Pair<SrtPanel, Boolean>>

data class SrtPanelVT(
    override val data: SrtPanel,
    override val layoutId: Int = R.layout.item_srt_panel,
    override val isUserInteractionEnabled: Boolean = false
) : ViewType<SrtPanel>

data class SrtPanelDescriptionVT(
    override val data: SrtPanel,
    override val layoutId: Int = R.layout.item_srt_description,
    override val isUserInteractionEnabled: Boolean = false
) : ViewType<SrtPanel>

data class SrtSearchStringVT(
    override val data: Pair<String, Boolean>,
    override val layoutId: Int = R.layout.item_string_button,
    override val isUserInteractionEnabled: Boolean = false
) : ViewType<Pair<String, Boolean>>

data class TextTagAlphaVT(
    override val data: String,
    override val layoutId: Int = R.layout.item_text,
    override val isUserInteractionEnabled: Boolean = false
) : ViewType<String>

data class SkillClassVT(
    override val data: Pair<Int, String>,
    override val layoutId: Int = R.layout.item_skill_class,
    override val isUserInteractionEnabled: Boolean = true
) : ViewType<Pair<Int, String>>

data class SkillSimpleVT(
    override val data: Pair<Skill, Chara>,
    override val layoutId: Int = R.layout.item_skill_simple,
    override val isUserInteractionEnabled: Boolean = true
) : ViewType<Pair<Skill, Chara>>

data class SecretDungeonPeriodVT(
    override val data: SecretDungeonPeriod,
    override val layoutId: Int = R.layout.item_secret_dungeon_period,
    override val isUserInteractionEnabled: Boolean = true
) : ViewType<SecretDungeonPeriod>

data class SecretDungeonFloorVT(
    override val data: SecretDungeon,
    override val layoutId: Int = R.layout.item_secret_dungeon_floor,
    override val isUserInteractionEnabled: Boolean = true
) : ViewType<SecretDungeon>

data class MenuEntryVT(
    override val data: MenuEntry,
    override val layoutId: Int = R.layout.item_menu_entry,
    override val isUserInteractionEnabled: Boolean = true
) : ViewType<MenuEntry>

data class RewardGroupVT(
    override val data: RewardGroup,
    override val layoutId: Int = R.layout.item_reward_group,
    override val isUserInteractionEnabled: Boolean = false
) : ViewType<RewardGroup>

data class BattleEffectVT(
    override val data: BattleEffect,
    override val layoutId: Int = R.layout.item_battle_effect,
    override val isUserInteractionEnabled: Boolean = false
) : ViewType<BattleEffect>

data class PresetTeamVT(
    override val data: PresetTeam,
    override val layoutId: Int = R.layout.item_preset_team,
    override val isUserInteractionEnabled: Boolean = false
) : ViewType<PresetTeam>

data class SpecialBattleModeVT(
    override val data: SpecialBattleMode,
    override val layoutId: Int = R.layout.item_special_battle_mode,
    override val isUserInteractionEnabled: Boolean = true
) : ViewType<SpecialBattleMode>

data class ScheduleRowVT(
    override val data: EventSchedule,
    override val layoutId: Int = R.layout.item_schedule_row,
    override val isUserInteractionEnabled: Boolean = true
) : ViewType<EventSchedule>
