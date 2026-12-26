package com.github.malitsplus.shizurunotes.ui.knight

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.Statics
import com.github.malitsplus.shizurunotes.data.KnightLevel
import com.github.malitsplus.shizurunotes.data.LevelCosts
import com.github.malitsplus.shizurunotes.databinding.FragmentKnightLevelBinding
import com.github.malitsplus.shizurunotes.databinding.ItemKnightLevelBinding
import com.github.malitsplus.shizurunotes.db.UnitBasic
import com.github.malitsplus.shizurunotes.ui.base.loadImage

class KnightLevelFragment : Fragment() {

    private lateinit var binding: FragmentKnightLevelBinding

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentKnightLevelBinding.inflate(inflater, container, false)
        ViewModelProvider(requireParentFragment())[KnightViewModel::class.java].levels.observe(viewLifecycleOwner) { levels ->
            binding.knightLevelProgress.isVisible = false
            binding.knightLevelEmpty.isVisible = levels.isEmpty()
            binding.knightLevelList.removeAllViews()
            levels.forEach { addLevel(it) }
        }
        return binding.root
    }

    private fun addLevel(level: KnightLevel) {
        with(ItemKnightLevelBinding.inflate(layoutInflater, binding.knightLevelList, true)) {
            knightLevelTitle.text = level.title
            knightLevelIcon.isVisible = level.talentId != 0
            if (level.talentId != 0) knightLevelIcon.setImageResource(UnitBasic.TALENT_ICONS[level.talentId])
            knightLevelValue.isVisible = level.values.isNotEmpty()
            knightLevelItem.isVisible = level.itemId != 0
            if (level.itemId != 0) loadImage(
                knightLevelItem, Statics.itemIconUrl(level.itemId), R.drawable.mic_chara_icon_place_holder, R.drawable.mic_chara_icon_error
            )
            val costs = level.costs
            knightLevelPicker.setLevels(costs.min, costs.max, KnightViewModel.getSelected(level.key, costs.max)) {
                KnightViewModel.setSelected(level.key, it)
                update(level, it)
            }
            update(level, knightLevelPicker.level)
        }
    }

    private fun ItemKnightLevelBinding.update(level: KnightLevel, selected: Int) {
        val costs = level.costs
        knightLevelValue.text = getString(R.string.content_talent_attack_d, level.values[selected] ?: 0)
        knightLevelCost.text = getString(
            R.string.level_cost_item, LevelCosts.start(selected, costs.min, costs.max), costs.max,
            level.itemName.ifEmpty { getString(R.string.content_exp) }, costs.remaining(selected)
        )
    }
}
