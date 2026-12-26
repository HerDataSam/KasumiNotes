package com.github.malitsplus.shizurunotes.ui.knight

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.LinearLayout
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.data.SkillTree
import com.github.malitsplus.shizurunotes.databinding.FragmentKnightDetailBinding
import com.github.malitsplus.shizurunotes.databinding.ItemKnightRankBinding
import com.github.malitsplus.shizurunotes.databinding.ItemProgressRowBinding
import com.github.malitsplus.shizurunotes.db.UnitBasic
import com.github.malitsplus.shizurunotes.ui.base.StatRow

/***
 * Everything the characters of one talent get, the saved progress next to the maximum
 */
class KnightDetailFragment : Fragment() {

    private lateinit var binding: FragmentKnightDetailBinding
    private val knightVM by lazy { ViewModelProvider(requireParentFragment())[KnightViewModel::class.java] }
    private var talentId = 1

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentKnightDetailBinding.inflate(inflater, container, false)
        talentId = savedInstanceState?.getInt(TALENT) ?: 1
        knightVM.isLoaded.observe(viewLifecycleOwner) { show() }
        knightVM.progressChange.observe(viewLifecycleOwner) { show() }
        return binding.root
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(TALENT, talentId)
    }

    private fun show() {
        if (knightVM.isLoaded.value != true) return
        val talentTree = knightVM.talentSkills.value ?: SkillTree()
        val masterTree = knightVM.masterSkills.value ?: SkillTree()
        val level = knightVM.levels.value.orEmpty().find { it.talentId == talentId }
        with(binding) {
            val hasData = level != null || talentTree.nodes.isNotEmpty() || masterTree.nodes.isNotEmpty()
            knightDetailLoading.isVisible = false
            knightDetailEmpty.isVisible = !hasData
            knightDetailContent.isVisible = hasData
            if (!hasData) return
            knightDetailTalents.showTalents(layoutInflater, talentId) {
                talentId = it
                show()
            }
            knightDetailRank.bind(knightVM)
            knightDetailProgress.removeAllViews()
            val attack = level?.let {
                val selected = knightVM.level(it)
                addProgress(getString(R.string.content_talent_level), selected, it.costs.max)
                StatRow(
                    getString(R.string.knight_talent_attack), number(it.values[selected] ?: 0), "/ " + number(it.values[it.costs.max] ?: 0),
                    iconRes = UnitBasic.TALENT_ICONS[talentId]
                )
            }
            val trees = listOf(false to talentTree, true to masterTree)
            trees.filter { it.second.nodes.isNotEmpty() }.forEach { (isMaster, tree) ->
                addProgress(
                    getString(if (isMaster) R.string.content_master_skill else R.string.content_talent_skill),
                    tree.sumLevels(knightVM.progress(isMaster)), tree.sumLevels(tree.maxLevels)
                )
            }
            val saved = trees.flatMap { (isMaster, tree) -> tree.total(knightVM.progress(isMaster)) }
            val max = trees.flatMap { (_, tree) -> tree.total(tree.maxLevels) }
            knightDetailTable.setRows(listOfNotNull(attack) + knightVM.statRows(saved, talentId, max))
        }
    }

    private fun SkillTree.sumLevels(levels: Map<Int, Int>) = nodes.sumOf { levels[it.id] ?: 0 }

    private fun addProgress(title: String, value: Int, max: Int) {
        with(ItemProgressRowBinding.inflate(layoutInflater, binding.knightDetailProgress, true)) {
            progressTitle.text = title
            progressValue.text = getString(R.string.content_page_d1_d2, value, max)
            progressBar.max = max
            progressBar.progress = value
        }
    }

    private companion object {
        const val TALENT = "talent"
    }
}

/** Rank from the saved progress. Role mastery is not in the points of the database */
fun ItemKnightRankBinding.bind(knightVM: KnightViewModel) {
    val rank = knightVM.rank
    root.isVisible = !rank.isEmpty
    if (rank.isEmpty) return
    val context = root.context
    val sources = knightVM.rankSources()
    val points = sources.sumOf { it.second }
    val current = rank.rank(points)
    val start = rank.total(current) ?: 0
    val next = rank.total(current + 1)
    knightRankValue.text = context.getString(R.string.content_page_d1_d2, current, rank.rank(sources.sumOf { it.third }))
    knightRankBar.max = ((next ?: points) - start).toInt()
    knightRankBar.progress = (points - start).toInt()
    knightRankNext.isVisible = next != null
    knightRankNext.text = context.getString(R.string.knight_rank_next_s, number((next ?: points) - points))
    knightRankSources.removeAllViews()
    sources.forEach { (title, saved, max) ->
        with(ItemProgressRowBinding.inflate(LayoutInflater.from(context), knightRankSources, true)) {
            progressTitle.setText(title)
            progressValue.text = context.getString(R.string.knight_rank_points_s, number(saved), number(max))
            progressBar.isVisible = false
        }
    }
}

/** One button for each talent */
fun LinearLayout.showTalents(inflater: LayoutInflater, selected: Int, onSelect: (Int) -> Unit) {
    if (childCount == 0) (1 until UnitBasic.TALENT_ICONS.size).forEach { talentId ->
        val button = inflater.inflate(R.layout.view_role_button, this, false) as ImageButton
        button.setImageResource(UnitBasic.TALENT_ICONS[talentId])
        button.contentDescription = UnitBasic.talentName(talentId)
        addView(button, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f))
    }
    (0 until childCount).forEach { index ->
        getChildAt(index).isSelected = index + 1 == selected
        getChildAt(index).setOnClickListener { onSelect(index + 1) }
    }
}
