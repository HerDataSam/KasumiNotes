package com.github.malitsplus.shizurunotes.ui.equipment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.findNavController
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.data.Equipment
import com.github.malitsplus.shizurunotes.data.Item
import com.github.malitsplus.shizurunotes.databinding.FragmentEquipmentBinding
import com.github.malitsplus.shizurunotes.ui.base.EquipmentLevelVT
import com.github.malitsplus.shizurunotes.ui.base.ViewType
import com.github.malitsplus.shizurunotes.ui.base.ViewTypeAdapter
import com.github.malitsplus.shizurunotes.ui.shared.SharedViewModelEquipment
import com.github.malitsplus.shizurunotes.ui.shared.SharedViewModelEquipmentFactory

class EquipmentFragment : Fragment(), OnEquipmentActionListener<Equipment> {

    lateinit var binding: FragmentEquipmentBinding
    lateinit var sharedEquipment: SharedViewModelEquipment
    lateinit var equipmentVM: EquipmentViewModel
    lateinit var equipment: Equipment

    private val maxSpan = 6
    private val equipmentAdapter by lazy { ViewTypeAdapter<ViewType<*>>(onItemActionListener = this) }

    override fun onResume() {
        super.onResume()
        sharedEquipment.selectedDrops.value?.clear()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sharedEquipment = ViewModelProvider(requireActivity())[SharedViewModelEquipment::class.java]
        equipmentVM =
            ViewModelProvider(this, SharedViewModelEquipmentFactory(sharedEquipment))[EquipmentViewModel::class.java]
        equipment = sharedEquipment.selectedEquipment ?: Equipment.getNull
        savedInstanceState?.let { equipmentVM.level = it.getInt(LEVEL, equipmentVM.level) }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentEquipmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        with(binding) {
            equipmentToolbar.apply {
                title = equipment.itemName
                setNavigationOnClickListener { view ->
                    view.findNavController().navigateUp()
                }
            }

            equipmentRecycler.apply {
                // disable the default animation
                itemAnimator = null

                equipmentAdapter.setList(equipmentVM.getViewList())
                adapter = equipmentAdapter
                layoutManager = GridLayoutManager(requireContext(), maxSpan).apply {
                    spanSizeLookup = spanSize
                }
            }
            this
        }
    }

    /** Only updates what changed, so the level selector keeps the focus while it is used */
    override fun onLevelChanged(level: Int) {
        if (level == equipmentVM.level) return
        equipmentVM.level = level
        val old = equipmentAdapter.list.toList()
        val new = equipmentVM.getViewList()
        val selector = old.indexOfFirst { it is EquipmentLevelVT }
        val newSelector = new.indexOfFirst { it is EquipmentLevelVT }
        // Below the selector first, so the positions above stay valid. Not while the list is computing its layout
        binding.equipmentRecycler.post {
            replace(old.drop(selector + 1), new.drop(newSelector + 1), selector + 1)
            replace(old.take(selector), new.take(newSelector), 0)
        }
    }

    private fun replace(old: List<ViewType<*>>, new: List<ViewType<*>>, start: Int) {
        if (old.map { it.layoutId } == new.map { it.layoutId }) {
            new.forEachIndexed { index, item -> if (item != old[index]) equipmentAdapter.updateElement(item, start + index) }
        } else {
            equipmentAdapter.replaceElements(start, old.size, new)
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(LEVEL, equipmentVM.level)
    }

    private val spanSize = object : GridLayoutManager.SpanSizeLookup() {
        override fun getSpanSize(position: Int): Int {
            return when (equipmentAdapter.getItemViewType(position)) {
                R.layout.item_property -> maxSpan / 2
                R.layout.item_grid_icon_equipment -> maxSpan / 6
                R.layout.item_equipment_craft_num -> maxSpan / 6
                R.layout.item_equipment_chara_link -> maxSpan / 6
                R.layout.item_grid_icon_chara_url -> maxSpan / 6
                else -> maxSpan
            }
        }
    }

    override fun onItemClickedListener(item: Item) {
        if (Equipment.isDropItem(item.itemId)) {
            sharedEquipment.setDrop(item)
            findNavController().navigate(EquipmentFragmentDirections.actionNavEquipmentToNavDropQuest())
        }
    }

    override fun onEquipmentClickedListener(equipment: Equipment) {
        sharedEquipment.selectedEquipment = equipment
        findNavController().navigate(EquipmentFragmentDirections.actionNavEquipmentToNavEquipment())
    }

    override fun onItemClicked(position: Int) {
    }

    private companion object {
        const val LEVEL = "level"
    }
}
