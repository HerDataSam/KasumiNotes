package com.github.malitsplus.shizurunotes.ui.base

import com.github.malitsplus.shizurunotes.ui.content.OnContentClickListener
import com.github.malitsplus.shizurunotes.common.I18N
import androidx.core.view.ViewCompat
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import androidx.recyclerview.widget.RecyclerView
import com.github.malitsplus.shizurunotes.BR
import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.databinding.ItemEquipmentLevelBinding
import com.github.malitsplus.shizurunotes.databinding.ItemStepperBinding
import com.github.malitsplus.shizurunotes.databinding.ItemSectionBinding
import com.github.malitsplus.shizurunotes.databinding.ItemTabsBinding
import com.github.malitsplus.shizurunotes.databinding.ItemPictureGridBinding
import com.github.malitsplus.shizurunotes.databinding.ItemPointRewardBinding
import com.github.malitsplus.shizurunotes.databinding.ItemRelicBinding
import com.github.malitsplus.shizurunotes.databinding.ItemRewardTotalBinding
import com.github.malitsplus.shizurunotes.databinding.ItemEnemyWaveBinding
import com.github.malitsplus.shizurunotes.ui.hatsune.OnWaveClickListener
import com.github.malitsplus.shizurunotes.ui.equipment.OnEquipmentActionListener

sealed class ViewTypeHolder(
    val binding: ViewDataBinding,
    val onItemActionListener: OnItemActionListener?
) : RecyclerView.ViewHolder(binding.root) {

    /***
     * 通用ViewHolder
     */
    class GeneralViewHolder(
        binding: ViewDataBinding,
        onItemActionListener: OnItemActionListener?
    ) : ViewTypeHolder(binding, onItemActionListener)

    /***
     * 装备强化等级选择ViewHolder，由于包含SeekBar监听事件，不能使用通用ViewHolder
     */
    class EquipmentLevelViewHolder(
        binding: ViewDataBinding,
        onItemActionListener: OnItemActionListener?
    ) : ViewTypeHolder(binding, onItemActionListener) {
        override fun bindItem(item: ViewType<*>) {
            super.bindItem(item)
            item as EquipmentLevelVT
            val (min, max, level) = item.data
            val onLevelChange: (Int) -> Unit = { (onItemActionListener as OnEquipmentActionListener<*>).onLevelChanged(it) }
            with(binding as ItemEquipmentLevelBinding) {
                val isStep = max - min <= MAX_STEPS
                equipmentLevelChips.isVisible = isStep
                equipmentLevelPicker.isVisible = !isStep
                if (isStep) {
                    equipmentLevelChips.setSteps((min..max).map { it.toString() }, level - min) { onLevelChange(min + it) }
                } else {
                    equipmentLevelPicker.setLevels(min, max, level, onLevelChange)
                }
            }
        }

        private companion object {
            /** More levels don't fit in one row of chips */
            const val MAX_STEPS = 6
        }
    }

    class SectionViewHolder(
        binding: ViewDataBinding,
        onItemActionListener: OnItemActionListener?
    ) : ViewTypeHolder(binding, onItemActionListener) {
        override fun bindItem(item: ViewType<*>) {
            with(binding as ItemSectionBinding) {
                val section = (item as SectionVT).data
                sectionTitle.text = section.title
                sectionCount.text = section.rows.size.toString()
                sectionArrow.rotation = if (section.isExpanded) 180f else 0f
                ViewCompat.setStateDescription(
                    root, I18N.getString(if (section.isExpanded) R.string.section_expanded else R.string.section_collapsed)
                )
                root.setOnClickListener { (onItemActionListener as OnContentClickListener).onSectionClick(section) }
            }
        }
    }

    class TabsViewHolder(
        binding: ViewDataBinding,
        onItemActionListener: OnItemActionListener?
    ) : ViewTypeHolder(binding, onItemActionListener) {
        override fun bindItem(item: ViewType<*>) {
            val tabs = (item as TabsVT).data
            (binding as ItemTabsBinding).tabsChips.setSteps(tabs.labels, tabs.selected) {
                (onItemActionListener as OnContentClickListener).onTabClick(tabs, it)
            }
        }
    }

    class PictureGridViewHolder(
        binding: ViewDataBinding,
        onItemActionListener: OnItemActionListener?
    ) : ViewTypeHolder(binding, onItemActionListener) {
        override fun bindItem(item: ViewType<*>) = (binding as ItemPictureGridBinding).bind((item as PictureGridVT).data) {
            (onItemActionListener as OnContentClickListener).onLinkClick(it)
        }
    }

    class RelicViewHolder(
        binding: ViewDataBinding,
        onItemActionListener: OnItemActionListener?
    ) : ViewTypeHolder(binding, onItemActionListener) {
        override fun bindItem(item: ViewType<*>) {
            (binding as ItemRelicBinding).bind((item as RelicVT).data)
            binding.root.setOnClickListener { onItemActionListener?.onItemClicked(bindingAdapterPosition) }
        }
    }

    class PointRewardViewHolder(
        binding: ViewDataBinding,
        onItemActionListener: OnItemActionListener?
    ) : ViewTypeHolder(binding, onItemActionListener) {
        override fun bindItem(item: ViewType<*>) = (binding as ItemPointRewardBinding).bind((item as PointRewardVT).data)
    }

    class RewardTotalViewHolder(
        binding: ViewDataBinding,
        onItemActionListener: OnItemActionListener?
    ) : ViewTypeHolder(binding, onItemActionListener) {
        override fun bindItem(item: ViewType<*>) = (binding as ItemRewardTotalBinding).bind((item as RewardTotalVT).data)
    }

    class EnemyWaveViewHolder(
        binding: ViewDataBinding,
        onItemActionListener: OnItemActionListener?
    ) : ViewTypeHolder(binding, onItemActionListener) {
        override fun bindItem(item: ViewType<*>) {
            val wave = (item as EnemyWaveVT).data
            (binding as ItemEnemyWaveBinding).bind(wave)
            binding.root.setOnClickListener { (onItemActionListener as OnWaveClickListener).onWaveClick(wave.waveGroup) }
        }
    }

    class StepperViewHolder(
        binding: ViewDataBinding,
        onItemActionListener: OnItemActionListener?
    ) : ViewTypeHolder(binding, onItemActionListener) {
        override fun bindItem(item: ViewType<*>) {
            (binding as ItemStepperBinding).bind((item as StepperVT).data)
        }
    }

//    /***
//     * 角色星级、Rank调整面板
//     * TODO: 1、增加装备、个人剧情调整选项？
//     * TODO: 2、在ViewHolder中处理一堆监听总觉得不对劲，寻找更好的处理方式？
//     */
//    class AnalyzeViewHolder(
//        binding: ViewDataBinding,
//        onItemActionListener: OnItemActionListener?
//    ): ViewTypeHolder(binding, onItemActionListener) {
//        override fun bindItem(item: ViewType<*>) {
//            super.bindItem(item)
//            item as AnalyzePanelVT
//            with (binding as ItemAnalyzeAdjustBinding) {
//                rankDropdown.apply {
//                    setAdapter(
//                        MaterialSpinnerAdapter(
//                            context,
//                            R.layout.dropdown_item_chara_list,
//                            item.data.rankList.toTypedArray()
//                        )
//                    )
//                    setText(item.data.rank.toString())
//                    onItemClickListener = item.data
//                }
//                val starViewList = listOf(
//                    charaStar1, charaStar2, charaStar3, charaStar4, charaStar5, charaStar6
//                )
//                for (i in 1..6) {
//                    starViewList[i - 1].setOnClickListener {
//                        changeStarImage(i)
//                        item.data.rarity = i
//                        item.data.updateProperty()
//                    }
//                }
//                if (item.data.chara?.maxRarity == 5) {
//                    charaStar6.visibility = View.GONE
//                }
//            }
//        }
//
//        private fun changeStarImage(rarity: Int) {
//            with(binding as ItemAnalyzeAdjustBinding) {
//                val starViewList = listOf(
//                    charaStar1, charaStar2, charaStar3, charaStar4, charaStar5, charaStar6
//                )
//                for (i in 1..6) {
//                    if (i <= rarity) {
//                        starViewList[i - 1].setImageResource(R.drawable.mic_star_filled)
//                    } else {
//                        starViewList[i - 1].setImageResource(R.drawable.mic_star_blank)
//                    }
//                }
//            }
//        }
//    }

    open fun bindItem(item: ViewType<*>) {
        binding.setVariable(BR.itemModel, item.data)
        if (item.isUserInteractionEnabled) {
            binding.setVariable(BR.itemPosition, bindingAdapterPosition)
            binding.setVariable(BR.itemActionListener, onItemActionListener)
        }
        binding.executePendingBindings()
    }

    companion object {
        fun create(
            parent: ViewGroup,
            viewType: Int,
            listener: OnItemActionListener?
        ): ViewTypeHolder {
            val binding: ViewDataBinding =
                DataBindingUtil.inflate(LayoutInflater.from(parent.context), viewType, parent, false)
            return when (viewType) {
                R.layout.item_equipment_level -> {
                    EquipmentLevelViewHolder(binding, listener)
                }
                R.layout.item_stepper -> StepperViewHolder(binding, listener)
                R.layout.item_section -> SectionViewHolder(binding, listener)
                R.layout.item_tabs -> TabsViewHolder(binding, listener)
                R.layout.item_reward_total -> RewardTotalViewHolder(binding, listener)
                R.layout.item_picture_grid -> PictureGridViewHolder(binding, listener)
                R.layout.item_relic -> RelicViewHolder(binding, listener)
                R.layout.item_point_reward -> PointRewardViewHolder(binding, listener)
                R.layout.item_enemy_wave -> EnemyWaveViewHolder(binding, listener)
//                R.layout.item_analyze_adjust -> { AnalyzeViewHolder(binding, listener) }
                else -> {
                    GeneralViewHolder(binding, listener)
                }
            }
        }
    }
}

interface OnItemActionListener {
    fun onItemClicked(position: Int)
}