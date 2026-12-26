package com.github.malitsplus.shizurunotes.ui.drop

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.github.malitsplus.shizurunotes.databinding.FragmentDropQuestBinding
import com.github.malitsplus.shizurunotes.ui.base.ViewType
import com.github.malitsplus.shizurunotes.ui.base.ViewTypeAdapter
import com.github.malitsplus.shizurunotes.ui.shared.SharedViewModelEquipment
import com.github.malitsplus.shizurunotes.ui.shared.SharedViewModelQuest

/** Quests that drop the selected equipment */
class DropQuestFragment : Fragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val sharedQuest = ViewModelProvider(requireActivity())[SharedViewModelQuest::class.java]
        val items = ViewModelProvider(requireActivity())[SharedViewModelEquipment::class.java].selectedDrops.value.orEmpty().toList()
        val dropQuestVM = ViewModelProvider(this)[DropQuestViewModel::class.java]
        val dropQuestAdapter = ViewTypeAdapter<ViewType<*>>()

        val binding = FragmentDropQuestBinding.inflate(inflater, container, false)
        binding.questToolbar.setNavigationOnClickListener { findNavController().navigateUp() }
        binding.questRecycler.layoutManager = LinearLayoutManager(requireContext())
        binding.questRecycler.adapter = dropQuestAdapter
        binding.questProgressBar.isVisible = dropQuestVM.searchedQuestList.value == null
        dropQuestVM.searchedQuestList.observe(viewLifecycleOwner) {
            binding.questProgressBar.isVisible = false
            dropQuestAdapter.setUpdatedList(it.toMutableList())
        }
        if (dropQuestVM.searchedQuestList.value == null) {
            sharedQuest.questList.observe(viewLifecycleOwner) { if (it.isNotEmpty()) dropQuestVM.search(it, items) }
            sharedQuest.loadData()
        }
        return binding.root
    }
}
