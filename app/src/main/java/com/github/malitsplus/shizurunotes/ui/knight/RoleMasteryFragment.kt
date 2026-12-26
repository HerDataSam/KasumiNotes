package com.github.malitsplus.shizurunotes.ui.knight

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.LinearLayout
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.data.MasteryRole
import com.github.malitsplus.shizurunotes.data.MasterySlot
import com.github.malitsplus.shizurunotes.data.RewardData
import com.github.malitsplus.shizurunotes.databinding.FragmentRoleMasteryBinding
import com.github.malitsplus.shizurunotes.db.RewardGroup
import com.github.malitsplus.shizurunotes.ui.base.loadImage

class RoleMasteryFragment : Fragment() {

    private lateinit var binding: FragmentRoleMasteryBinding
    private var roles = emptyList<MasteryRole>()
    private var roleIndex = 0
    private var slotIndex = 0

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentRoleMasteryBinding.inflate(inflater, container, false)
        roleIndex = savedInstanceState?.getInt(ROLE) ?: 0
        slotIndex = savedInstanceState?.getInt(SLOT) ?: 0
        ViewModelProvider(requireParentFragment())[KnightViewModel::class.java].roles.observe(viewLifecycleOwner) {
            roles = it
            binding.masteryProgress.isVisible = false
            binding.masteryEmpty.isVisible = it.isEmpty()
            binding.masteryContent.isVisible = it.isNotEmpty()
            if (it.isNotEmpty()) {
                addRoles()
                update()
            }
        }
        return binding.root
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(ROLE, roleIndex)
        outState.putInt(SLOT, slotIndex)
    }

    private fun addRoles() {
        binding.masteryRoles.removeAllViews()
        roles.forEachIndexed { index, role ->
            val button = layoutInflater.inflate(R.layout.view_role_button, binding.masteryRoles, false) as ImageButton
            button.setImageResource(role.iconRes)
            button.contentDescription = role.name
            button.setOnClickListener {
                roleIndex = index
                update()
            }
            binding.masteryRoles.addView(button, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f))
        }
    }

    private fun update() {
        val role = roles[roleIndex.coerceIn(roles.indices)]
        slotIndex = slotIndex.coerceIn(role.slots.indices)
        with(binding) {
            roles.indices.forEach { masteryRoles.getChildAt(it).isSelected = it == roleIndex }
            masteryRoleName.text = role.name
            listOf(masterySlot1, masterySlot2, masterySlot3, masterySlot4).forEachIndexed { index, view ->
                val slot = role.slots.getOrNull(index)
                view.root.visibility = if (slot == null) View.INVISIBLE else View.VISIBLE
                if (slot == null) return@forEachIndexed
                val step = slot.steps[selected(slot)]
                view.masterySlotName.text = slot.name
                view.masterySlotValue.text = step.value
                loadImage(view.masterySlotIcon, step.iconUrl, R.drawable.mic_chara_icon_place_holder, R.drawable.mic_chara_icon_error)
                view.masterySlotCard.isChecked = index == slotIndex
                view.masterySlotCard.setOnClickListener {
                    slotIndex = index
                    update()
                }
            }
            val slot = role.slots[slotIndex]
            val index = selected(slot)
            val step = slot.steps[index]
            masteryName.text = slot.name
            masteryValue.text = step.value
            val levels = slot.steps.map { it.level }.distinct()
            masteryLevels.setSteps(levels.map { getString(R.string.content_level_d, it) }, levels.indexOf(step.level)) {
                select(slot, levels[it], step.star)
            }
            val stars = slot.steps.map { it.star }.distinct()
            masteryStars.setSteps(stars.map { "★$it" }, stars.indexOf(step.star)) { select(slot, step.level, stars[it]) }
            masteryCostTitle.setText(if (index == slot.steps.lastIndex) R.string.level_cost_all else R.string.level_cost_remaining)
            masteryCost.itemModel = RewardGroup(slot.remainingItems(index).map { (itemId, count) -> RewardData(ITEM, itemId, count, 0) })
            masteryCost.executePendingBindings()
        }
    }

    /** Index of the chosen step, the highest one by default */
    private fun selected(slot: MasterySlot) =
        KnightViewModel.getSelected("knightMastery${slot.id}", slot.steps.lastIndex).coerceIn(slot.steps.indices)

    private fun select(slot: MasterySlot, level: Int, star: Int) {
        KnightViewModel.setSelected("knightMastery${slot.id}", slot.steps.indexOfFirst { it.level == level && it.star == star })
        update()
    }

    private companion object {
        const val ROLE = "role"
        const val SLOT = "slot"
        const val ITEM = 2
    }
}
