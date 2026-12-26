package com.github.malitsplus.shizurunotes.ui.charadetails

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.ExEquipment
import com.github.malitsplus.shizurunotes.data.ExLoadout
import com.github.malitsplus.shizurunotes.data.ExSubStatus
import com.github.malitsplus.shizurunotes.databinding.FragmentExPickerBinding
import com.github.malitsplus.shizurunotes.ui.base.ExEquipmentVT
import com.github.malitsplus.shizurunotes.ui.base.OnItemActionListener
import com.github.malitsplus.shizurunotes.ui.base.ViewTypeAdapter
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.chip.Chip
import com.google.android.material.dialog.MaterialAlertDialogBuilder

/***
 * Chooses EX equipment. Must be opened by [CharaDetailsFragment] through childFragmentManager
 */
class ExEquipmentPickerBottomSheet : BottomSheetDialogFragment(), OnExEquipmentPickListener {

    private val slot get() = requireArguments().getInt(SLOT)
    private val detailsViewModel by lazy {
        ViewModelProvider(requireParentFragment())[CharaDetailsViewModel::class.java]
    }

    /** Index of the sub stat whose grade is changed */
    private var selectedSubStatus = 0

    private lateinit var binding: FragmentExPickerBinding

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentExPickerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val candidates = detailsViewModel.getChara()?.exCandidates?.getOrNull(slot).orEmpty()
        binding.exPickerList.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = ViewTypeAdapter(
                (listOf(null) + candidates).map { ExEquipmentVT(it) }.toMutableList(),
                this@ExEquipmentPickerBottomSheet
            )
        }
        selectedSubStatus = savedInstanceState?.getInt(SUB_STATUS) ?: 0
        updateEnhance()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(SUB_STATUS, selectedSubStatus)
    }

    private fun changeEnhance(enhance: List<Int>) {
        detailsViewModel.changeExEnhance(slot, enhance)
        updateEnhance()
    }

    /***
     * Shows the enhance level for ★1–4 and the sub stats for ★5
     */
    private fun updateEnhance() {
        val chara = detailsViewModel.getChara()
        val item = chara?.exLoadout?.getOrNull(slot)
        val enhance = chara?.getExEnhance(slot).orEmpty()
        val hasLevel = item != null && item.rarity < 5 && item.maxLevel > 0
        val hasSubStatus = item != null && item.subStatuses.isNotEmpty()

        binding.exPickerStat.isVisible = item != null
        binding.exPickerStat.text = item?.let {
            val level = if (hasLevel) " Lv.${it.getLevel(enhance)}/${it.maxLevel}" else ""
            "${it.name}$level\n${it.getStatText(enhance)}"
        }
        binding.exPickerStep.isVisible = hasLevel || hasSubStatus && enhance.isNotEmpty()
        if (hasLevel) {
            binding.exPickerStep.setSteps((0..item!!.maxLevel).map { it.toString() }, item.getLevel(enhance)) { changeEnhance(listOf(it)) }
        }
        binding.exPickerSubStatus.isVisible = hasSubStatus
        binding.exPickerSubStatus.removeAllViews()
        if (hasSubStatus) {
            selectedSubStatus = selectedSubStatus.coerceIn(0, maxOf(enhance.lastIndex, 0))
            enhance.forEachIndexed { index, code ->
                val (sub, step) = findSubStatus(item!!, code) ?: return@forEachIndexed
                addChip(I18N.getString(R.string.ex_equipment_sub_status_step, sub.getText(step), ExSubStatus.GRADES[step - 1])).apply {
                    isCheckable = true
                    isChecked = index == selectedSubStatus
                    isCloseIconVisible = true
                    setOnClickListener {
                        selectedSubStatus = index
                        updateEnhance()
                    }
                    setOnCloseIconClickListener { changeEnhance(enhance.filterIndexed { i, _ -> i != index }) }
                }
            }
            enhance.getOrNull(selectedSubStatus)?.let { findSubStatus(item!!, it) }?.let { (sub, step) ->
                binding.exPickerStep.setSteps(ExSubStatus.GRADES.take(sub.values.size), step - 1) { index ->
                    changeEnhance(enhance.mapIndexed { i, code -> if (i == selectedSubStatus) sub.code(index + 1) else code })
                }
            }
            if (enhance.size < ExLoadout.MAX_SUB_STATUS) {
                addChip(I18N.getString(R.string.ex_equipment_sub_status_add)).setOnClickListener {
                    MaterialAlertDialogBuilder(requireContext())
                        .setItems(item!!.subStatuses.map { it.key.description() }.toTypedArray()) { _, which ->
                            // Starts at the highest grade
                            val sub = item.subStatuses[which]
                            selectedSubStatus = enhance.size
                            changeEnhance(enhance + sub.code(sub.values.size))
                        }
                        .show()
                }
            }
        }
    }

    private fun findSubStatus(item: ExEquipment, code: Int): Pair<ExSubStatus, Int>? =
        item.subStatuses.firstNotNullOfOrNull { sub -> (1..sub.values.size).find { sub.code(it) == code }?.let { sub to it } }

    private fun addChip(label: String) = Chip(requireContext()).apply {
        text = label
        binding.exPickerSubStatus.addView(this)
    }

    override fun isPicked(item: ExEquipment?): Boolean {
        return detailsViewModel.getChara()?.exLoadout?.getOrNull(slot) == item
    }

    override fun isPassiveActive(item: ExEquipment?): Boolean {
        return detailsViewModel.getChara()?.isExPassiveActive(item) != false
    }

    override fun onExEquipmentPicked(item: ExEquipment?) {
        detailsViewModel.changeExEquipment(slot, item?.exEquipmentId ?: 0)
        if (item == null) {
            dismiss()
        } else {
            binding.exPickerList.adapter?.notifyDataSetChanged()
            updateEnhance()
        }
    }

    override fun onItemClicked(position: Int) {
    }

    companion object {
        private const val SLOT = "slot"
        private const val SUB_STATUS = "subStatus"

        fun newInstance(slot: Int) = ExEquipmentPickerBottomSheet().apply {
            arguments = bundleOf(SLOT to slot)
        }
    }
}

interface OnExEquipmentPickListener : OnItemActionListener {
    fun isPicked(item: ExEquipment?): Boolean
    fun isPassiveActive(item: ExEquipment?): Boolean
    fun onExEquipmentPicked(item: ExEquipment?)
}

interface OnExEquipmentListener {
    fun onExSlotClicked(slot: Int)
    fun onExSetClicked(set: Int)
}
