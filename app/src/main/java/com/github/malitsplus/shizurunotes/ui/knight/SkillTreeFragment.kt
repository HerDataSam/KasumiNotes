package com.github.malitsplus.shizurunotes.ui.knight

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.data.ContentRow
import com.github.malitsplus.shizurunotes.data.MapNode
import com.github.malitsplus.shizurunotes.data.PrincessKnight
import com.github.malitsplus.shizurunotes.data.SkillEffect
import com.github.malitsplus.shizurunotes.data.SkillTree
import com.github.malitsplus.shizurunotes.databinding.FragmentSkillTreeBinding
import com.github.malitsplus.shizurunotes.databinding.ItemStepperBinding
import com.github.malitsplus.shizurunotes.db.MasterKnight
import com.github.malitsplus.shizurunotes.db.UnitBasic
import com.github.malitsplus.shizurunotes.ui.base.ContentRowVT
import com.github.malitsplus.shizurunotes.ui.base.ViewType
import com.github.malitsplus.shizurunotes.ui.base.ViewTypeAdapter
import com.github.malitsplus.shizurunotes.ui.base.bind
import com.google.android.material.dialog.MaterialAlertDialogBuilder

/***
 * Talent skills (several pages) or master skills
 */
class SkillTreeFragment : Fragment() {

    private lateinit var binding: FragmentSkillTreeBinding
    private val knightVM by lazy { ViewModelProvider(requireParentFragment())[KnightViewModel::class.java] }
    private val isMaster get() = requireArguments().getBoolean(IS_MASTER)
    private var page = 0

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentSkillTreeBinding.inflate(inflater, container, false)
        page = savedInstanceState?.getInt(PAGE) ?: 0
        (if (isMaster) knightVM.masterSkills else knightVM.talentSkills).observe(viewLifecycleOwner) { show(it) }
        binding.skillTreeMap.onNodeClick = { showNode(it) }
        return binding.root
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(PAGE, page)
    }

    private fun show(tree: SkillTree) {
        with(binding) {
            skillTreeProgress.isVisible = false
            skillTreeEmpty.isVisible = tree.pages.isEmpty()
            skillTreeTotal.isVisible = tree.pages.isNotEmpty()
            skillTreePages.isVisible = tree.pages.size > 1
            if (tree.pages.isEmpty()) return
            val groups = tree.total.groupBy { it.talentIds }
            skillTreeTotalText.text = groups.entries.first().let { (talents, effects) -> "${MasterKnight.talentText(talents)}: ${effectText(effects)}" }
            skillTreeCostText.text = tree.cost.replace("\n", " · ")
            skillTreeTotal.setOnClickListener { showTotal(tree.cost, groups) }
            skillTreePrevious.setOnClickListener { showPage(tree, page - 1) }
            skillTreeNext.setOnClickListener { showPage(tree, page + 1) }
            showPage(tree, page)
        }
    }

    private fun showPage(tree: SkillTree, newPage: Int) {
        page = newPage.coerceIn(tree.pages.indices)
        with(binding) {
            skillTreeMap.map = tree.pages[page]
            skillTreePage.text = getString(R.string.content_page_d1_d2, page + 1, tree.pages.size)
            skillTreePrevious.isEnabled = page > 0
            skillTreeNext.isEnabled = page < tree.pages.lastIndex
        }
    }

    private fun effectText(effects: List<SkillEffect>) =
        effects.joinToString(", ") { "${knightVM.effectNames[it.type].orEmpty()} ${PrincessKnight.format(it.type, it.value)}" }

    private fun showTotal(cost: String, groups: Map<List<Int>, List<SkillEffect>>) {
        val rows = groups.map { (talents, effects) ->
            val icon = talents.singleOrNull()?.let { UnitBasic.TALENT_ICONS[it] } ?: 0
            ContentRowVT(ContentRow(MasterKnight.talentText(talents), effectText(effects).replace(", ", "\n"), iconRes = icon))
        } + ContentRowVT(ContentRow(getString(R.string.content_total_cost), cost))
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.content_total_effect)
            .setView(RecyclerView(requireContext()).apply {
                layoutManager = LinearLayoutManager(context)
                adapter = ViewTypeAdapter<ViewType<*>>(rows.toMutableList())
            })
            .setPositiveButton(android.R.string.ok, null)
            .show()
    }

    private fun showNode(node: MapNode) {
        val stepper = node.stepper ?: return
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(node.title)
            .setView(ItemStepperBinding.inflate(layoutInflater).apply { bind(stepper) }.root)
            .setPositiveButton(android.R.string.ok, null)
            .show()
    }

    companion object {
        private const val IS_MASTER = "isMaster"
        private const val PAGE = "page"

        fun newInstance(isMaster: Boolean) = SkillTreeFragment().apply { arguments = bundleOf(IS_MASTER to isMaster) }
    }
}
