package com.github.malitsplus.shizurunotes.ui.content

import com.github.malitsplus.shizurunotes.ui.base.takeFocusId
import com.github.malitsplus.shizurunotes.ui.base.focusItem
import com.github.malitsplus.shizurunotes.data.ContentRow
import com.github.malitsplus.shizurunotes.data.PictureGrid
import android.content.Context
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.navigation.navOptions
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.data.Content
import com.github.malitsplus.shizurunotes.data.ContentLink
import com.github.malitsplus.shizurunotes.data.ContentPage
import com.github.malitsplus.shizurunotes.data.MapNode
import com.github.malitsplus.shizurunotes.data.Section
import com.github.malitsplus.shizurunotes.data.Tabs
import com.github.malitsplus.shizurunotes.data.WaveGroup
import com.github.malitsplus.shizurunotes.databinding.FragmentContentBinding
import com.github.malitsplus.shizurunotes.databinding.ItemLegendGroupBinding
import com.github.malitsplus.shizurunotes.databinding.ItemNodeCardBinding
import com.github.malitsplus.shizurunotes.ui.MainActivity
import com.github.malitsplus.shizurunotes.ui.base.SectionVT
import com.github.malitsplus.shizurunotes.ui.base.TabsVT
import com.github.malitsplus.shizurunotes.ui.base.ViewType
import com.github.malitsplus.shizurunotes.ui.base.ViewTypeAdapter
import com.github.malitsplus.shizurunotes.ui.base.bind
import com.github.malitsplus.shizurunotes.ui.base.loadStartIcon
import com.github.malitsplus.shizurunotes.ui.hatsune.OnWaveClickListener
import com.github.malitsplus.shizurunotes.ui.shared.SharedViewModelClanBattle
import com.google.android.material.dialog.MaterialAlertDialogBuilder

interface OnContentClickListener : OnWaveClickListener {
    fun onLinkClick(link: ContentLink)
    fun onSectionClick(section: Section)
    fun onTabClick(tabs: Tabs, index: Int)
}

/***
 * Screen shared by the new content, page and id decide what is shown
 */
class ContentFragment : Fragment(), OnContentClickListener {

    private lateinit var binding: FragmentContentBinding

    /** Pages opened from the menu or a schedule have no title argument and use the label in the navigation graph */
    private val linkTitle: String?
        get() = requireArguments().getString(TITLE)

    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (linkTitle == null) (activity as MainActivity).hideBottomNavigation()
    }

    override fun onDetach() {
        if (linkTitle == null) (activity as MainActivity).showBottomNavigation()
        super.onDetach()
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentContentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val contentVM = ViewModelProvider(this)[ContentViewModel::class.java]
        binding.contentToolbar.apply {
            // An empty title is used inside of tabs, which have their own toolbar
            binding.contentAppbar.isVisible = linkTitle != ""
            title = linkTitle ?: findNavController().currentDestination?.label
            setNavigationOnClickListener { findNavController().navigateUp() }
        }
        binding.contentRecycler.layoutManager = LinearLayoutManager(requireContext())
        binding.contentMap.onNodeClick = ::showNode
        contentVM.content.observe(viewLifecycleOwner) {
            binding.contentProgressBar.isVisible = false
            savedInstanceState?.getBooleanArray(SECTIONS)?.let { saved ->
                sections(it).zip(saved.toList()).forEach { (section, isExpanded) -> section.isExpanded = isExpanded }
            }
            savedInstanceState?.getIntArray(TABS)?.let { saved ->
                tabs(it).zip(saved.toList()).forEach { (tabs, selected) -> tabs.selected = selected.coerceIn(tabs.rows.indices) }
            }
            val rows = visibleRows(it.rows)
            binding.contentRecycler.adapter = ViewTypeAdapter(rows, this)
            focusLink(rows)
            binding.contentMap.map = it.map
            binding.contentMap.isVisible = it.map != null
            showLegend(it.map?.legend.orEmpty())
            showFilter(it, contentVM)
            binding.contentEmptyText.isVisible = it.map == null && it.rows.isEmpty() && it.filters.isEmpty()
        }
        contentVM.load(
            ContentPage.valueOf(requireNotNull(requireArguments().getString(PAGE))), requireArguments().getInt(ID)
        )
    }

    private fun focusLink(rows: List<ViewType<*>>) {
        val focusId = takeFocusId()
        val position = rows.indexOfFirst { row -> focusId != 0 && row.data.let { (it as? ContentRow)?.link ?: (it as? PictureGrid)?.link }?.id == focusId }
        if (position != -1) binding.contentRecycler.focusItem(position)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        ViewModelProvider(this)[ContentViewModel::class.java].content.value?.let {
            outState.putBooleanArray(SECTIONS, sections(it).map { section -> section.isExpanded }.toBooleanArray())
            outState.putIntArray(TABS, tabs(it).map { tabs -> tabs.selected }.toIntArray())
        }
    }

    private fun showNode(node: MapNode) {
        val card = ItemNodeCardBinding.inflate(layoutInflater).apply {
            Glide.with(this@ContentFragment).load(node.baseUrl).into(nodeCardBase)
            Glide.with(this@ContentFragment).load(node.iconUrl).into(nodeCardIcon)
            nodeCardDescription.text = node.description
            nodeCardStepper.root.isVisible = node.stepper != null
            node.stepper?.let { nodeCardStepper.bind(it) }
        }
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(node.title)
            .setView(card.root)
            .setPositiveButton(android.R.string.ok, null)
            .show()
    }

    private fun showLegend(legend: List<Pair<String, List<MapNode>>>) = with(binding.contentLegend) {
        isVisible = legend.isNotEmpty()
        removeAllViews()
        legend.forEach { (title, nodes) ->
            val group = ItemLegendGroupBinding.inflate(layoutInflater, this, true)
            group.legendTitle.text = title
            nodes.forEach { node ->
                group.legendNodes.addView(TextView(context).apply {
                    textSize = 12f
                    gravity = Gravity.CENTER_VERTICAL
                    minHeight = resources.getDimensionPixelSize(R.dimen.legend_height)
                    text = "${node.label} ${node.title}"
                    loadStartIcon(node.iconUrl.ifEmpty { node.baseUrl }, 20) { text = node.title }
                    setOnClickListener { showNode(node) }
                })
            }
        }
    }

    private fun showFilter(content: Content, contentVM: ContentViewModel) {
        binding.contentFilters.isVisible = content.filters.isNotEmpty()
        val rows = content.filters.getOrNull(contentVM.filter)?.second ?: return
        binding.contentFilters.setSteps(content.filters.map { it.first }, contentVM.filter) {
            contentVM.filter = it
            showFilter(content, contentVM)
        }
        binding.contentRecycler.adapter = ViewTypeAdapter(visibleRows(rows), this)
    }

    private fun sections(content: Content) = allRows(content).flatMap { if (it is TabsVT) it.data.rows.flatten() else listOf(it) }
        .filterIsInstance<SectionVT>().map { it.data }

    private fun allRows(content: Content) = content.rows + content.filters.flatMap { it.second }

    private fun visibleRows(rows: List<ViewType<*>>): MutableList<ViewType<*>> = rows.flatMap {
        when {
            it is SectionVT && it.data.isExpanded -> listOf(it) + it.data.rows
            it is TabsVT -> listOf(it) + visibleRows(it.data.rows[it.data.selected])
            else -> listOf(it)
        }
    }.toMutableList()

    private fun tabs(content: Content) = allRows(content).filterIsInstance<TabsVT>().map { it.data }

    override fun onTabClick(tabs: Tabs, index: Int) {
        if (index == tabs.selected) return
        @Suppress("UNCHECKED_CAST")
        val adapter = binding.contentRecycler.adapter as ViewTypeAdapter<ViewType<*>>
        val position = adapter.list.indexOfFirst { it.data === tabs }
        if (position == -1) return
        val count = visibleRows(tabs.rows[tabs.selected]).size
        tabs.selected = index
        adapter.replaceElements(position + 1, count, visibleRows(tabs.rows[index]))
    }

    override fun onSectionClick(section: Section) {
        @Suppress("UNCHECKED_CAST")
        val adapter = binding.contentRecycler.adapter as ViewTypeAdapter<ViewType<*>>
        val position = adapter.list.indexOfFirst { it.data === section }
        if (position == -1) return
        section.isExpanded = !section.isExpanded
        adapter.notifyItemChanged(position)
        adapter.replaceElements(
            position + 1, if (section.isExpanded) 0 else section.rows.size, if (section.isExpanded) section.rows else emptyList()
        )
    }

    override fun onLinkClick(link: ContentLink) {
        navigate(R.id.nav_content, bundleOf(PAGE to link.page.name, ID to link.id, TITLE to link.title))
    }

    override fun onWaveClick(waveGroup: WaveGroup) {
        ViewModelProvider(requireActivity())[SharedViewModelClanBattle::class.java].mSetSelectedBoss(waveGroup.enemyList)
        navigate(R.id.nav_enemy, null)
    }

    private fun navigate(destination: Int, arguments: Bundle?) {
        findNavController().navigate(destination, arguments, navOptions {
            anim {
                enter = R.anim.slide_in_right
                exit = R.anim.slide_out_left
                popEnter = R.anim.slide_in_left
                popExit = R.anim.slide_out_right
            }
        })
    }

    override fun onItemClicked(position: Int) {
    }

    companion object {
        fun embedded(page: ContentPage) = ContentFragment().apply { arguments = bundleOf(PAGE to page.name, TITLE to "") }

        private const val PAGE = "page"
        private const val ID = "id"
        private const val TITLE = "title"
        private const val SECTIONS = "sections"
        private const val TABS = "tabs"
    }
}
