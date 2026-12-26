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
        binding.exPickerLevel.addOnChangeListener { _, value, fromUser ->
            if (fromUser) changeEnhance(listOf(value.toInt()))
        }
        updateEnhance()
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
        binding.exPickerLevel.isVisible = hasLevel
        if (hasLevel) binding.exPickerLevel.apply {
            value = 0f
            valueTo = item!!.maxLevel.toFloat()
            value = item.getLevel(enhance).toFloat()
        }
        binding.exPickerSubStatus.isVisible = hasSubStatus
        binding.exPickerSubStatus.removeAllViews()
        if (hasSubStatus) {
            val options = item!!.subStatuses.flatMap { sub ->
                (sub.values.size downTo 1).map { step ->
                    sub.code(step) to I18N.getString(R.string.ex_equipment_sub_status_step, sub.getText(step), step)
                }
            }
            enhance.forEachIndexed { index, code ->
                addChip(options.find { it.first == code }?.second ?: return@forEachIndexed).apply {
                    isCloseIconVisible = true
                    setOnClickListener { changeEnhance(enhance.filterIndexed { i, _ -> i != index }) }
                    setOnCloseIconClickListener { performClick() }
                }
            }
            if (enhance.size < ExLoadout.MAX_SUB_STATUS) {
                addChip(I18N.getString(R.string.ex_equipment_sub_status_add)).setOnClickListener {
                    MaterialAlertDialogBuilder(requireContext())
                        .setItems(options.map { it.second }.toTypedArray()) { _, which ->
                            changeEnhance(enhance + options[which].first)
                        }
                        .show()
                }
            }
        }
    }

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
