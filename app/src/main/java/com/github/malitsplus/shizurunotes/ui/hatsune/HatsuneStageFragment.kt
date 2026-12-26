package com.github.malitsplus.shizurunotes.ui.hatsune

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.edit
import androidx.fragment.app.Fragment
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.findNavController
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.data.EventType
import com.github.malitsplus.shizurunotes.data.HatsuneStage
import com.github.malitsplus.shizurunotes.databinding.FragmentHatsuneStageBinding
import com.github.malitsplus.shizurunotes.ui.MainActivity
import com.github.malitsplus.shizurunotes.ui.base.ViewType
import com.github.malitsplus.shizurunotes.ui.base.ViewTypeAdapter
import com.github.malitsplus.shizurunotes.ui.shared.SharedViewModelHatsune
import com.github.malitsplus.shizurunotes.ui.shared.SharedViewModelHatsuneFactory
import com.github.malitsplus.shizurunotes.user.UserSettings
import com.google.android.material.tabs.TabLayout

class HatsuneStageFragment : Fragment(), OnHatsuneClickListener<HatsuneStage> {

    private val eventTabs = listOf(
        R.string.event_tab_story to setOf(EventType.Hatsune, EventType.Seven),
        R.string.event_tab_side_story to setOf(EventType.Shiori)
    )
    private var selectedTab = 0

    private lateinit var binding: FragmentHatsuneStageBinding
    private lateinit var sharedHatsune: SharedViewModelHatsune
    private lateinit var hatsuneStageVM: HatsuneStageViewModel
    private val hatsuneStageAdapter by lazy { ViewTypeAdapter<ViewType<*>>(onItemActionListener = this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // No view is created while on the back stack, so restore it here
        savedInstanceState?.let { selectedTab = it.getInt(SELECTED_TAB) }
        sharedHatsune = ViewModelProvider(requireActivity())[SharedViewModelHatsune::class.java]
        hatsuneStageVM =
            ViewModelProvider(this, SharedViewModelHatsuneFactory(sharedHatsune))[HatsuneStageViewModel::class.java]
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        (activity as MainActivity).hideBottomNavigation()
    }

    override fun onDetach() {
        (activity as MainActivity).showBottomNavigation()
        super.onDetach()
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentHatsuneStageBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setTabs()
        setMenu()
        sharedHatsune.loadData()
        sharedHatsune.hatsuneStageList.observe(viewLifecycleOwner, Observer {
            binding.hatsuneStageProgressBar.visibility = if (it.isEmpty()) {
                View.VISIBLE
            } else {
                View.GONE
            }
            updateList()
        })
        binding.hatsuneStageToolbar.setNavigationOnClickListener {
            it.findNavController().navigateUp()
        }
        with(binding.hatsuneStageRecycler) {
            adapter = hatsuneStageAdapter
            layoutManager = LinearLayoutManager(requireContext())
        }
    }

    private fun setTabs() {
        with(binding.hatsuneStageTabs) {
            eventTabs.forEachIndexed { index, (title, _) ->
                addTab(newTab().setText(title), index == selectedTab)
            }
            addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
                override fun onTabSelected(tab: TabLayout.Tab) {
                    selectedTab = tab.position
                    updateMenu()
                    updateList()
                    binding.hatsuneStageRecycler.scrollToPosition(0)
                }

                override fun onTabUnselected(tab: TabLayout.Tab) {}

                override fun onTabReselected(tab: TabLayout.Tab) {}
            })
        }
    }

    private fun setMenu() {
        val preference = UserSettings.get().preference
        binding.hatsuneStageToolbar.apply {
            updateMenu()
            setOnMenuItemClickListener {
                preference.edit { putBoolean(UserSettings.EVENT_SHOW_ALWAYS_OPEN, !showAlwaysOpen) }
                it.isChecked = showAlwaysOpen
                updateList()
                true
            }
        }
    }

    private fun updateMenu() {
        binding.hatsuneStageToolbar.menu.findItem(R.id.menu_event_always_open).apply {
            isVisible = eventTabs[selectedTab].second.contains(EventType.Hatsune)
            isChecked = showAlwaysOpen
        }
    }

    private val showAlwaysOpen: Boolean
        get() = UserSettings.get().preference.getBoolean(UserSettings.EVENT_SHOW_ALWAYS_OPEN, false)

    private fun updateList() {
        hatsuneStageAdapter.setUpdatedList(hatsuneStageVM.getViewList(eventTabs[selectedTab].second, showAlwaysOpen))
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(SELECTED_TAB, selectedTab)
    }

    override fun onStageClicked(item: HatsuneStage) {
        sharedHatsune.selectedHatsune.value = item
        findNavController().navigate(HatsuneStageFragmentDirections.actionNavHatsuneStageToNavHatsuneWave())
    }

    override fun onItemClicked(position: Int) {
    }

    private companion object {
        const val SELECTED_TAB = "selectedTab"
    }
}
