package com.github.malitsplus.shizurunotes.ui.knight

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.core.os.bundleOf
import androidx.core.view.children
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.data.LevelCosts
import com.github.malitsplus.shizurunotes.data.MapNode
import com.github.malitsplus.shizurunotes.data.PrincessKnight
import com.github.malitsplus.shizurunotes.data.SkillTree
import com.github.malitsplus.shizurunotes.data.Stepper
import com.github.malitsplus.shizurunotes.databinding.DialogSkillTotalBinding
import com.github.malitsplus.shizurunotes.databinding.FragmentSkillTreeBinding
import com.github.malitsplus.shizurunotes.databinding.ItemStepperBinding
import com.github.malitsplus.shizurunotes.db.MasterKnight
import com.github.malitsplus.shizurunotes.ui.base.bind
import com.google.android.material.dialog.MaterialAlertDialogBuilder

/***
 * Talent skills (several pages) or master skills
 */
class SkillTreeFragment : Fragment() {

    private lateinit var binding: FragmentSkillTreeBinding
    private val knightVM by lazy { ViewModelProvider(requireParentFragment())[KnightViewModel::class.java] }
    private val isMaster get() = requireArguments().getBoolean(IS_MASTER)
    private var page = -1

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentSkillTreeBinding.inflate(inflater, container, false)
        page = savedInstanceState?.getInt(PAGE) ?: page
        knightVM.tree(isMaster).observe(viewLifecycleOwner) { tree ->
            show(tree)
            savedInstanceState?.getFloatArray(POSITION)?.takeIf { tree.pages.isNotEmpty() }?.let { binding.skillTreeMap.position = it }
        }
        return binding.root
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(PAGE, page)
        outState.putFloatArray(POSITION, binding.skillTreeMap.position)
    }

    private fun show(tree: SkillTree) {
        with(binding) {
            skillTreeProgress.isVisible = false
            skillTreeEmpty.isVisible = tree.pages.isEmpty()
            skillTreeTotal.isVisible = tree.pages.isNotEmpty()
            skillTreePages.isVisible = tree.pages.size > 1
            if (tree.pages.isEmpty()) return
            skillTreeNodes.progressTitle.setText(R.string.node_done)
            skillTreeNodes.progressBar.max = tree.nodes.size
            skillTreeShowTotal.setOnClickListener { showTotal(tree) }
            skillTreeFill.setOnClickListener { confirm(R.string.node_fill_all) { save(tree, tree.maxLevels) } }
            skillTreeReset.setOnClickListener { confirm(R.string.node_reset) { save(tree, emptyMap()) } }
            skillTreePrevious.setOnClickListener { showPage(tree, page - 1) }
            skillTreeNext.setOnClickListener { showPage(tree, page + 1) }
            skillTreeMap.onNodeClick = { showNode(tree, it) }
            updateNodes(tree)
            // Start where the user is
            skillTreeMap.focusId = tree.lastReached(knightVM.progress(isMaster))
            if (page < 0) page = tree.pages.indexOfFirst { page -> page.nodes.any { it.id == skillTreeMap.focusId } }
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

    private fun updateNodes(tree: SkillTree) {
        val levels = knightVM.progress(isMaster)
        tree.pages.flatMap { it.nodes }.forEach { mapNode ->
            val node = tree.node(mapNode.id) ?: return@forEach
            mapNode.state = tree.state(levels, node)
            mapNode.caption = "${levels[node.id] ?: 0}/${node.steps.size}"
        }
        val done = tree.nodes.count { levels[it.id] == it.steps.size }
        binding.skillTreeNodes.progressBar.progress = done
        binding.skillTreeNodes.progressValue.text = getString(R.string.content_page_d1_d2, done, tree.nodes.size)
        binding.skillTreeMap.invalidate()
    }

    private fun save(tree: SkillTree, levels: Map<Int, Int>) {
        knightVM.saveProgress(isMaster, levels)
        updateNodes(tree)
    }

    private fun confirm(title: Int, action: () -> Unit) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(title)
            .setMessage(R.string.node_replace_progress)
            .setPositiveButton(title) { _, _ -> action() }
            .setNegativeButton(R.string.text_cancel, null)
            .show()
    }

    private fun showTotal(tree: SkillTree) {
        val saved = knightVM.progress(isMaster)
        val view = DialogSkillTotalBinding.inflate(layoutInflater)
        var isMax = false
        var talentId = 1
        fun update() {
            with(view) {
                skillTotalRange.setSteps(listOf(getString(R.string.node_my_progress), getString(R.string.node_maximum)), if (isMax) 1 else 0) {
                    isMax = it == 1
                    update()
                }
                // Master skills are the same for all talents
                skillTotalTalents.isVisible = !isMaster
                skillTotalTalents.showTalents(layoutInflater, talentId) {
                    talentId = it
                    update()
                }
                val maximum = tree.total(tree.maxLevels)
                // Keeps all the rows, so the table doesn't jump
                skillTotalTable.setRows(
                    if (isMax) knightVM.statRows(maximum, talentId) else knightVM.statRows(tree.total(saved), talentId, maximum)
                )
                skillTotalCostTitle.setText(if (isMax) R.string.level_cost_all else R.string.level_cost_remaining)
                val steps = tree.remainingSteps(if (isMax) emptyMap() else saved)
                skillTotalCostTitle.isVisible = steps.isNotEmpty()
                skillTotalCost.isVisible = steps.isNotEmpty()
                skillTotalCost.text = MasterKnight.costText(tree, steps)
            }
        }
        update()
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.content_total_effect)
            .setView(view.root)
            .setPositiveButton(android.R.string.ok, null)
            .show()
    }

    private fun showNode(tree: SkillTree, mapNode: MapNode) {
        val node = tree.node(mapNode.id) ?: return
        val levels = knightVM.progress(isMaster)
        val isUnlocked = tree.isUnlocked(levels, node)
        val stepper = Stepper(
            MasterKnight.talentText(node.steps.flatMap { it.effects }.flatMap { it.talentIds }.distinct()),
            (0..node.steps.size).map { it.toString() },
            // Physical and magic values are stored separately but are the same
            { level ->
                node.steps.getOrNull(level - 1)?.effects?.map { PrincessKnight.format(it.type, it.value) }?.distinct()?.joinToString(" / ")
                    ?: getString(R.string.node_not_enhanced)
            },
            { level ->
                val start = LevelCosts.start(level, 0, node.steps.size)
                val hint = if (isUnlocked) "" else "\n\n" + getString(R.string.node_locked_hint)
                getString(R.string.level_cost_s, start, node.steps.size, MasterKnight.costText(tree, node.steps.drop(start))) + hint
            }
        )
        stepper.selected = levels[node.id] ?: 0
        val view = ItemStepperBinding.inflate(layoutInflater).apply { bind(stepper) }
        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle(mapNode.title)
            .setView(view.root)
            .setPositiveButton(R.string.text_save) { _, _ -> save(tree, tree.setLevel(levels, node.id, stepper.selected)) }
            .setNegativeButton(R.string.text_cancel, null)
            .setNeutralButton(R.string.node_fill_to_here) { _, _ -> save(tree, tree.fillTo(levels, node.id)) }
            .show()
        if (!isUnlocked) {
            view.stepperChips.children.forEach { it.isEnabled = false }
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).isEnabled = false
        }
    }

    companion object {
        private const val IS_MASTER = "isMaster"
        private const val PAGE = "page"
        private const val POSITION = "position"

        fun newInstance(isMaster: Boolean) = SkillTreeFragment().apply { arguments = bundleOf(IS_MASTER to isMaster) }
    }
}
