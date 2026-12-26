package com.github.malitsplus.shizurunotes.ui.equipment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.data.Chara
import com.github.malitsplus.shizurunotes.data.ExEquipment
import com.github.malitsplus.shizurunotes.databinding.FragmentEquipmentBinding
import com.github.malitsplus.shizurunotes.ui.base.ViewType
import com.github.malitsplus.shizurunotes.ui.base.ViewTypeAdapter
import com.github.malitsplus.shizurunotes.ui.charadetails.OnExEquipmentPickListener
import com.github.malitsplus.shizurunotes.ui.mychara.OnCharaClickListener
import com.github.malitsplus.shizurunotes.ui.shared.SharedViewModelChara

class ExEquipmentFragment : Fragment(), OnExEquipmentPickListener, OnCharaClickListener<Chara> {

    private lateinit var binding: FragmentEquipmentBinding
    private lateinit var sharedChara: SharedViewModelChara
    private val maxSpan = 6
    private val exAdapter by lazy { ViewTypeAdapter<ViewType<*>>(onItemActionListener = this) }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentEquipmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sharedChara = ViewModelProvider(requireActivity())[SharedViewModelChara::class.java]
        val exVM = ViewModelProvider(this)[ExEquipmentViewModel::class.java]
        sharedChara.selectedExEquipment?.let { exVM.load(it, sharedChara.charaList.value.orEmpty(), savedInstanceState?.getIntArray(STEPS)) }
        with(binding) {
            equipmentToolbar.title = sharedChara.selectedExEquipment?.name
            equipmentToolbar.setNavigationOnClickListener { findNavController().navigateUp() }
            equipmentRecycler.adapter = exAdapter
            equipmentRecycler.layoutManager = GridLayoutManager(requireContext(), maxSpan).apply {
                spanSizeLookup = object : GridLayoutManager.SpanSizeLookup() {
                    override fun getSpanSize(position: Int): Int {
                        return if (exAdapter.getItemViewType(position) == R.layout.item_grid_icon_chara) 1 else maxSpan
                    }
                }
            }
        }
        exVM.viewList.observe(viewLifecycleOwner) { exAdapter.setList(it) }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putIntArray(STEPS, ViewModelProvider(this)[ExEquipmentViewModel::class.java].steps)
    }

    override fun onCharaClickedListener(chara: Chara) {
        sharedChara.mSetSelectedChara(chara)
        sharedChara.backFlag = false
        findNavController().navigate(ExEquipmentFragmentDirections.actionNavExEquipmentToNavCharaDetails())
    }

    override fun isPicked(item: ExEquipment?) = false
    override fun isPassiveActive(item: ExEquipment?) = true
    override fun onExEquipmentPicked(item: ExEquipment?) {}
    override fun onItemClicked(position: Int) {}

    private companion object {
        const val STEPS = "steps"
    }
}
