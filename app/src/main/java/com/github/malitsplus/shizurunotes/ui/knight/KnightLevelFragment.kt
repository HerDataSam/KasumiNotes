package com.github.malitsplus.shizurunotes.ui.knight

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.Statics
import com.github.malitsplus.shizurunotes.data.KnightLevel
import com.github.malitsplus.shizurunotes.data.LevelCosts
import com.github.malitsplus.shizurunotes.databinding.FragmentKnightLevelBinding
import com.github.malitsplus.shizurunotes.databinding.ItemKnightLevelBinding
import com.github.malitsplus.shizurunotes.databinding.ItemKnightRankBinding
import com.github.malitsplus.shizurunotes.db.UnitBasic
import com.github.malitsplus.shizurunotes.ui.base.loadImage

/***
 * Shows the saved levels. They can only be changed after tapping edit
 */
class KnightLevelFragment : Fragment() {

    private lateinit var binding: FragmentKnightLevelBinding
    private var rankBinding: ItemKnightRankBinding? = null
    private val knightVM by lazy { ViewModelProvider(requireParentFragment())[KnightViewModel::class.java] }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentKnightLevelBinding.inflate(inflater, container, false)
        with(binding) {
            knightLevelEdit.setOnClickListener { setEditing(true) }
            knightLevelCancel.setOnClickListener { setEditing(false) }
            knightLevelSave.setOnClickListener {
                // Takes over a number that is still being typed
                knightLevelList.requestFocus()
                knightVM.saveLevels()
                showLevels()
            }
        }
        knightVM.levels.observe(viewLifecycleOwner) { showLevels() }
        // The trees come later than the levels and can change in the other tabs
        knightVM.isLoaded.observe(viewLifecycleOwner) { rankBinding?.bind(knightVM) }
        knightVM.progressChange.observe(viewLifecycleOwner) { rankBinding?.bind(knightVM) }
        return binding.root
    }

    private fun setEditing(isEditing: Boolean) {
        knightVM.editedLevels = if (isEditing) mutableMapOf() else null
        showLevels()
    }

    private fun showLevels() {
        val levels = knightVM.levels.value ?: return
        val isEditing = knightVM.editedLevels != null
        if (!isEditing) requireContext().getSystemService(InputMethodManager::class.java)
            .hideSoftInputFromWindow(binding.root.windowToken, 0)
        with(binding) {
            knightLevelProgress.isVisible = false
            knightLevelEmpty.isVisible = levels.isEmpty()
            knightLevelEdit.isVisible = levels.isNotEmpty() && !isEditing
            knightLevelCancel.isVisible = isEditing
            knightLevelSave.isVisible = isEditing
            knightLevelList.removeAllViews()
        }
        levels.forEach { addLevel(it, isEditing) }
        rankBinding = ItemKnightRankBinding.inflate(layoutInflater, binding.knightLevelList, true).apply { bind(knightVM) }
    }

    private fun addLevel(level: KnightLevel, isEditing: Boolean) {
        with(ItemKnightLevelBinding.inflate(layoutInflater, binding.knightLevelList, true)) {
            knightLevelTitle.text = level.title
            knightLevelIcon.setImageResource(UnitBasic.TALENT_ICONS[level.talentId])
            knightLevelPicker.isVisible = isEditing
            knightLevelCostRow.isVisible = isEditing
            knightLevelBar.isVisible = !isEditing
            knightLevelBar.max = level.costs.max
            val selected = knightVM.editedLevels?.get(level.key) ?: knightVM.level(level)
            update(level, selected)
            if (!isEditing) return
            knightLevelItem.isVisible = level.itemId != 0
            if (level.itemId != 0) loadImage(
                knightLevelItem, Statics.itemIconUrl(level.itemId), R.drawable.mic_chara_icon_place_holder, R.drawable.mic_chara_icon_error
            )
            knightLevelPicker.setLevels(level.costs.min, level.costs.max, selected) {
                knightVM.editedLevels?.put(level.key, it)
                rankBinding?.bind(knightVM)
                update(level, it)
            }
        }
    }

    private fun ItemKnightLevelBinding.update(level: KnightLevel, selected: Int) {
        val costs = level.costs
        knightLevelNumber.text = getString(R.string.content_page_d1_d2, selected, costs.max)
        knightLevelValue.text = getString(R.string.content_talent_attack_d, level.values[selected] ?: 0)
        knightLevelBar.progress = selected
        knightLevelCost.text = getString(
            R.string.level_cost_item, LevelCosts.start(selected, costs.min, costs.max), costs.max,
            level.itemName.ifEmpty { getString(R.string.content_exp) }, costs.remaining(selected)
        )
    }
}
