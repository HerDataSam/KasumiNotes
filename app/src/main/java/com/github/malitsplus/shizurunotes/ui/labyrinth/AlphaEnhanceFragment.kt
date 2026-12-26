package com.github.malitsplus.shizurunotes.ui.labyrinth

import com.github.malitsplus.shizurunotes.data.Format
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.data.AlphaEnhance
import com.github.malitsplus.shizurunotes.data.MapNode
import com.github.malitsplus.shizurunotes.data.NodeState
import com.github.malitsplus.shizurunotes.data.SkillEffect
import com.github.malitsplus.shizurunotes.data.SkillTree
import com.github.malitsplus.shizurunotes.databinding.DialogSkillTotalBinding
import com.github.malitsplus.shizurunotes.databinding.FragmentSkillTreeBinding
import com.github.malitsplus.shizurunotes.ui.base.StatRow
import com.github.malitsplus.shizurunotes.user.UserSettings
import com.google.android.material.dialog.MaterialAlertDialogBuilder

/***
 * Tree of the alpha enhancement, from left to right. Works like the skill trees, but each node has one step
 */
class AlphaEnhanceFragment : Fragment() {

    private lateinit var binding: FragmentSkillTreeBinding
    private val labyrinthVM by lazy { ViewModelProvider(requireParentFragment())[LabyrinthViewModel::class.java] }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentSkillTreeBinding.inflate(inflater, container, false)
        labyrinthVM.tree.observe(viewLifecycleOwner) { tree ->
            show(tree)
            savedInstanceState?.getFloatArray(POSITION)?.takeIf { tree.pages.isNotEmpty() }?.let { binding.skillTreeMap.position = it }
        }
        return binding.root
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        if (::binding.isInitialized) outState.putFloatArray(POSITION, binding.skillTreeMap.position)
    }

    private fun show(tree: SkillTree) = with(binding) {
        skillTreeProgress.isVisible = false
        skillTreeEmpty.isVisible = tree.pages.isEmpty()
        skillTreeTotal.isVisible = tree.pages.isNotEmpty()
        if (tree.pages.isEmpty()) return@with
        skillTreeNodes.progressTitle.setText(R.string.node_done)
        skillTreeNodes.progressBar.max = tree.nodes.size
        skillTreeShowTotal.setOnClickListener { showTotal(tree) }
        skillTreeFill.setOnClickListener { confirm(R.string.node_fill_all) { save(tree, tree.maxLevels) } }
        skillTreeReset.setOnClickListener { confirm(R.string.node_reset) { save(tree, emptyMap()) } }
        skillTreeMap.onNodeClick = { showNode(tree, it) }
        updateNodes(tree)
        skillTreeMap.focusId = tree.lastReached(progress(tree))
        skillTreeMap.map = tree.pages.first()
    }

    /** Everything is reached until the user saves something, like in the skill trees */
    private fun progress(tree: SkillTree): Map<Int, Int> =
        UserSettings.get().preference.getString(PROGRESS, null)?.let { tree.load(it) } ?: tree.maxLevels

    private fun save(tree: SkillTree, levels: Map<Int, Int>) {
        UserSettings.get().preference.edit().putString(PROGRESS, tree.save(levels)).apply()
        updateNodes(tree)
    }

    private fun updateNodes(tree: SkillTree) {
        val levels = progress(tree)
        tree.pages.flatMap { it.nodes }.forEach { mapNode ->
            val node = tree.node(mapNode.id) ?: return@forEach
            mapNode.state = tree.state(levels, node)
            mapNode.caption = node.steps.flatMap { it.effects }.joinToString { "+" + AlphaEnhance.format(it.type, it.value) }
        }
        val done = levels.size
        binding.skillTreeNodes.progressBar.progress = done
        binding.skillTreeNodes.progressValue.text = getString(R.string.content_page_d1_d2, done, tree.nodes.size)
        binding.skillTreeMap.invalidate()
    }

    private fun confirm(title: Int, action: () -> Unit) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(title)
            .setMessage(R.string.node_replace_progress)
            .setPositiveButton(title) { _, _ -> action() }
            .setNegativeButton(R.string.text_cancel, null)
            .show()
    }

    private fun showNode(tree: SkillTree, mapNode: MapNode) {
        val levels = progress(tree)
        val node = tree.node(mapNode.id) ?: return
        val toHere = tree.fillTo(levels, node.id)
        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle(mapNode.title)
            .setMessage(listOfNotNull(
                mapNode.description,
                getString(R.string.labyrinth_cost_s, number(node.steps.sumOf { it.itemCount })),
                // What is missing up to here
                (cost(tree, toHere) - cost(tree, levels)).takeIf { mapNode.state != NodeState.DONE }
                    ?.let { getString(R.string.labyrinth_cost_to_here_s, number(it)) }
            ).joinToString("\n\n"))
            .setNegativeButton(R.string.text_cancel, null)
        if (mapNode.state == NodeState.DONE) dialog.setPositiveButton(R.string.labyrinth_undo) { _, _ -> save(tree, tree.setLevel(levels, node.id, 0)) }
        dialog.setNeutralButton(R.string.node_fill_to_here) { _, _ -> save(tree, toHere) }.show()
    }

    private fun showTotal(tree: SkillTree) {
        val saved = progress(tree)
        val view = DialogSkillTotalBinding.inflate(layoutInflater)
        var isMax = false
        fun update() {
            with(view) {
                skillTotalRange.setSteps(listOf(getString(R.string.node_my_progress), getString(R.string.node_maximum)), if (isMax) 1 else 0) {
                    isMax = it == 1
                    update()
                }
                skillTotalTalents.isVisible = false
                val current = values(tree.total(if (isMax) tree.maxLevels else saved))
                skillTotalTable.setRows(values(tree.total(tree.maxLevels)).map { (type, max) ->
                    StatRow(
                        labyrinthVM.enhanceNames[type].orEmpty(), AlphaEnhance.format(type, current[type] ?: 0),
                        if (isMax) "" else "/ " + AlphaEnhance.format(type, max), tree.iconUrls[type]
                    )
                })
                skillTotalCostTitle.setText(if (isMax) R.string.level_cost_all else R.string.level_cost_remaining)
                val steps = tree.remainingSteps(if (isMax) emptyMap() else saved)
                skillTotalCostTitle.isVisible = steps.isNotEmpty()
                skillTotalCost.isVisible = steps.isNotEmpty()
                skillTotalCost.text = getString(R.string.labyrinth_cost_s, number(steps.sumOf { it.itemCount }))
            }
        }
        update()
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.content_total_effect)
            .setView(view.root)
            .setPositiveButton(android.R.string.ok, null)
            .show()
    }

    private fun values(effects: List<SkillEffect>) = effects.associate { it.type to it.value }

    private fun cost(tree: SkillTree, levels: Map<Int, Int>) = tree.reachedSteps(levels).sumOf { it.itemCount }

    private fun number(value: Long) = Format.number(value)

    private companion object {
        const val PROGRESS = "labyrinthAlphaEnhance"
        const val POSITION = "position"
    }
}
