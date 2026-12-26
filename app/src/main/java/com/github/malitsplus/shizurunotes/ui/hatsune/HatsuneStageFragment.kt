package com.github.malitsplus.shizurunotes.ui.hatsune

import com.github.malitsplus.shizurunotes.ui.base.takeFocusId
import com.github.malitsplus.shizurunotes.ui.base.focusItem
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.SearchView
import androidx.core.view.doOnLayout
import androidx.fragment.app.Fragment
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.findNavController
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.data.EventType
import com.github.malitsplus.shizurunotes.data.HatsuneStage
import com.github.malitsplus.shizurunotes.databinding.FragmentHatsuneStageBinding
import com.github.malitsplus.shizurunotes.ui.MainActivity
import com.github.malitsplus.shizurunotes.ui.base.ViewType
import com.github.malitsplus.shizurunotes.ui.base.ViewTypeAdapter
import com.github.malitsplus.shizurunotes.ui.shared.SharedViewModelHatsune
import com.github.malitsplus.shizurunotes.ui.shared.SharedViewModelHatsuneFactory
import com.google.android.material.tabs.TabLayout

class HatsuneStageFragment : Fragment(), OnHatsuneClickListener<HatsuneStage> {

    private val eventTabs = listOf(
        R.string.event_tab_story to setOf(EventType.Hatsune, EventType.Seven),
        R.string.event_tab_side_story to setOf(EventType.Shiori)
    )
    private var selectedTab = 0
    private var searchText = ""
    private var isPositioned = false

    private lateinit var binding: FragmentHatsuneStageBinding
    private lateinit var sharedHatsune: SharedViewModelHatsune
    private lateinit var hatsuneStageVM: HatsuneStageViewModel
    private val hatsuneStageAdapter by lazy { ViewTypeAdapter<ViewType<*>>(onItemActionListener = this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // No view is created while on the back stack, so restore it here
        savedInstanceState?.let {
            selectedTab = it.getInt(SELECTED_TAB)
            searchText = it.getString(SEARCH_TEXT).orEmpty()
            isPositioned = it.getBoolean(IS_POSITIONED)
        }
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
        setSearch()
        sharedHatsune.loadData()
        sharedHatsune.hatsuneStageList.observe(viewLifecycleOwner, Observer {
            binding.hatsuneStageProgressBar.visibility = if (it.isEmpty()) {
                View.VISIBLE
            } else {
                View.GONE
            }
            updateList()
            // Later the list keeps its own position
            if (!isPositioned && it.isNotEmpty()) {
                isPositioned = true
                if (!focusStage(it) && searchText.isEmpty()) scrollToCurrent()
            }
        })
        binding.hatsuneStageToolbar.setNavigationOnClickListener {
            it.findNavController().navigateUp()
        }
        with(binding.hatsuneStageRecycler) {
            // Keep the saved scroll position until the events are loaded
            hatsuneStageAdapter.stateRestorationPolicy = RecyclerView.Adapter.StateRestorationPolicy.PREVENT_WHEN_EMPTY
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
                    updateList()
                    if (searchText.isEmpty()) scrollToCurrent() else binding.hatsuneStageRecycler.scrollToPosition(0)
                }

                override fun onTabUnselected(tab: TabLayout.Tab) {}

                override fun onTabReselected(tab: TabLayout.Tab) {}
            })
        }
    }

    private fun setSearch() {
        val item = binding.hatsuneStageToolbar.menu.findItem(R.id.menu_event_search)
        with(item.actionView as SearchView) {
            queryHint = getString(R.string.event_search_hint)
            maxWidth = Int.MAX_VALUE
            if (searchText.isNotEmpty()) {
                val restored = searchText
                item.expandActionView()
                setQuery(restored, false)
                clearFocus()
            }
            setOnQueryTextListener(object : SearchView.OnQueryTextListener {
                override fun onQueryTextSubmit(text: String): Boolean {
                    clearFocus()
                    return true
                }

                override fun onQueryTextChange(text: String): Boolean {
                    if (text != searchText) {
                        searchText = text
                        updateList()
                        binding.hatsuneStageRecycler.scrollToPosition(0)
                    }
                    return true
                }
            })
        }
    }

    private fun updateList() {
        hatsuneStageAdapter.setUpdatedList(hatsuneStageVM.getViewList(eventTabs[selectedTab].second, searchText))
    }

    /** @return false when the screen was not opened for one of the events */
    private fun focusStage(stages: List<HatsuneStage>): Boolean {
        val focusId = takeFocusId()
        val stage = stages.find { it.eventId == focusId } ?: return false
        binding.hatsuneStageTabs.getTabAt(eventTabs.indexOfFirst { (_, types) -> stage.type in types })?.select()
        binding.hatsuneStageRecycler.focusItem(hatsuneStageAdapter.list.indexOfFirst { it.data === stage })
        return true
    }

    /** Shows the current event a little above the middle, below a part of the next events */
    private fun scrollToCurrent() {
        val current = hatsuneStageVM.getCurrent(eventTabs[selectedTab].second)
        val position = hatsuneStageAdapter.list.indexOfFirst { current != null && it.data === current }.coerceAtLeast(0)
        with(binding.hatsuneStageRecycler) {
            doOnLayout {
                // A scroll requested during the layout is lost
                post { (layoutManager as? LinearLayoutManager)?.scrollToPositionWithOffset(position, (height * CURRENT_OFFSET).toInt()) }
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(SELECTED_TAB, selectedTab)
        outState.putString(SEARCH_TEXT, searchText)
        outState.putBoolean(IS_POSITIONED, isPositioned)
    }

    override fun onStageClicked(item: HatsuneStage) {
        sharedHatsune.selectedHatsune.value = item
        findNavController().navigate(HatsuneStageFragmentDirections.actionNavHatsuneStageToNavHatsuneWave())
    }

    override fun onItemClicked(position: Int) {
    }

    private companion object {
        const val SELECTED_TAB = "selectedTab"
        const val SEARCH_TEXT = "searchText"
        const val IS_POSITIONED = "isPositioned"
        const val CURRENT_OFFSET = 0.36f
    }
}
