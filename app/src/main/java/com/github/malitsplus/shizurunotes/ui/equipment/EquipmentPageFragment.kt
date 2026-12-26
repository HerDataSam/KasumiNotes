package com.github.malitsplus.shizurunotes.ui.equipment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.StringRes
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.data.Equipment
import com.github.malitsplus.shizurunotes.data.ExEquipment
import com.github.malitsplus.shizurunotes.data.Item
import com.github.malitsplus.shizurunotes.databinding.FragmentEquipmentPageBinding
import com.github.malitsplus.shizurunotes.ui.base.EquipmentVT
import com.github.malitsplus.shizurunotes.ui.base.ExEquipmentVT
import com.github.malitsplus.shizurunotes.ui.base.HintTextVT
import com.github.malitsplus.shizurunotes.ui.base.UniqueEquipmentVT
import com.github.malitsplus.shizurunotes.ui.base.ViewType
import com.github.malitsplus.shizurunotes.ui.base.ViewTypeAdapter
import com.github.malitsplus.shizurunotes.ui.charadetails.OnExEquipmentPickListener
import com.github.malitsplus.shizurunotes.ui.shared.SharedViewModelChara
import com.github.malitsplus.shizurunotes.ui.shared.SharedViewModelEquipment
import com.github.malitsplus.shizurunotes.utils.Utils

enum class EquipmentPage(@StringRes val title: Int) {
    EQUIPMENT(R.string.title_equipment),
    UNIQUE(R.string.text_unique_equipment),
    EX(R.string.ex_equipment)
}

class EquipmentPageFragment : Fragment(), OnEquipmentActionListener<Equipment>, OnExEquipmentPickListener {

    private lateinit var binding: FragmentEquipmentPageBinding
    private lateinit var sharedEquipment: SharedViewModelEquipment
    private lateinit var sharedChara: SharedViewModelChara
    private lateinit var tabVM: EquipmentTabViewModel
    private val pageAdapter by lazy { ViewTypeAdapter<ViewType<*>>(onItemActionListener = this) }
    private val page by lazy { EquipmentPage.values()[requireArguments().getInt(PAGE)] }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentEquipmentPageBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sharedEquipment = ViewModelProvider(requireActivity())[SharedViewModelEquipment::class.java]
        sharedChara = ViewModelProvider(requireActivity())[SharedViewModelChara::class.java]
        tabVM = ViewModelProvider(requireParentFragment())[EquipmentTabViewModel::class.java]
        // Adjust the number of icons per row to the screen size
        val maxSpan = if (Utils.getScreenRatio() < 2.0) 5 else 6
        with(binding.equipmentPageRecycler) {
            layoutManager = GridLayoutManager(context, maxSpan).apply {
                spanSizeLookup = object : GridLayoutManager.SpanSizeLookup() {
                    override fun getSpanSize(position: Int): Int {
                        return if (pageAdapter.getItemViewType(position) == R.layout.item_grid_icon_equipment) 1 else maxSpan
                    }
                }
            }
            adapter = pageAdapter
            setHasFixedSize(true)
        }
        // The ranks using an equipment are also set while characters load, so all 3 screens wait for the characters
        val sources: List<LiveData<*>> = when (page) {
            EquipmentPage.EQUIPMENT -> listOf(sharedChara.charaList)
            EquipmentPage.UNIQUE -> listOf(sharedChara.charaList, tabVM.uniqueOrder)
            EquipmentPage.EX -> listOf(sharedChara.charaList, tabVM.exOrder, tabVM.exClanBattleOnly)
        }
        sources.forEach { source -> source.observe(viewLifecycleOwner) { pageAdapter.setList(getViewList()) } }
        listOf(sharedEquipment.loadingFlag, sharedChara.loadingFlag).forEach { flag ->
            flag.observe(viewLifecycleOwner) {
                binding.equipmentPageProgressBar.isVisible = sharedEquipment.loadingFlag.value == true || sharedChara.loadingFlag.value == true
            }
        }
    }

    private fun getViewList(): List<ViewType<*>> {
        val charas = sharedChara.charaList.value.orEmpty()
        if (charas.isEmpty()) return emptyList()
        return when (page) {
            EquipmentPage.EQUIPMENT -> sharedEquipment.equipmentMap.value.orEmpty().values
                .filter { it.itemId != Equipment.getNull.itemId }
                .sortedByDescending { it.itemUseRank }
                .groupBy { it.itemUseRank }
                .flatMap { (rank, items) -> listOf(HintTextVT(getString(R.string.text_drop_rank, rank.toString()))) + items.map { EquipmentVT(it) } }

            EquipmentPage.UNIQUE -> charas
                .filter { it.uniqueEquipment != Equipment.getNull }
                .let { list ->
                    val order = tabVM.uniqueOrder.value ?: UniqueOrder.DEFAULT
                    listOf(HintTextVT(getString(R.string.equipment_order_s, getString(order.label)))) + order.sections(list).flatMap { (title, items) ->
                        val header = if (title.isEmpty()) emptyList() else listOf(HintTextVT(getString(R.string.title_count, title, items.size)))
                        header + items.map { UniqueEquipmentVT(it) }
                    }
                }

            EquipmentPage.EX -> (tabVM.exOrder.value ?: ExOrder.CATEGORY).let { order ->
                order.sections(sharedChara.exEquipments, tabVM.exClanBattleOnly.value == true)
                    .flatMap { (key, items) -> listOf(HintTextVT(getHeader(order, key, items.first()))) + items.map { ExEquipmentVT(it) } }
            }
        }
    }

    private fun getHeader(order: ExOrder, key: Int, item: ExEquipment): String {
        return when (order) {
            ExOrder.CATEGORY -> item.categoryName
            ExOrder.RARITY -> "★$key"
            ExOrder.TALENT -> getString(
                when (key) {
                    1 -> R.string.talent_1
                    2 -> R.string.talent_2
                    3 -> R.string.talent_3
                    4 -> R.string.talent_4
                    5 -> R.string.talent_5
                    else -> R.string.ex_equipment_no_talent
                }
            )
        }
    }

    override fun onEquipmentClickedListener(equipment: Equipment) {
        sharedEquipment.selectedEquipment = equipment
        findNavController().navigate(EquipmentTabFragmentDirections.actionNavDropToNavEquipment())
    }

    override fun onExEquipmentPicked(item: ExEquipment?) {
        sharedChara.selectedExEquipment = item
        findNavController().navigate(EquipmentTabFragmentDirections.actionNavDropToNavExEquipment())
    }

    override fun isPicked(item: ExEquipment?) = false
    override fun isPassiveActive(item: ExEquipment?) = true
    override fun onItemClickedListener(item: Item) {}
    override fun onItemClicked(position: Int) {}
    override fun onLevelChanged(level: Int) {}

    companion object {
        private const val PAGE = "page"
        fun newInstance(page: EquipmentPage) = EquipmentPageFragment().apply { arguments = bundleOf(PAGE to page.ordinal) }
    }
}
