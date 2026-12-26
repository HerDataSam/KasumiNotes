package com.github.malitsplus.shizurunotes.ui.labyrinth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.GridLayoutManager
import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.data.Relic
import com.github.malitsplus.shizurunotes.data.Stepper
import com.github.malitsplus.shizurunotes.databinding.DialogRelicBinding
import com.github.malitsplus.shizurunotes.databinding.FragmentRelicBinding
import com.github.malitsplus.shizurunotes.ui.base.OnItemActionListener
import com.github.malitsplus.shizurunotes.ui.base.RelicVT
import com.github.malitsplus.shizurunotes.ui.base.ViewTypeAdapter
import com.github.malitsplus.shizurunotes.ui.base.bind
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.util.Locale

class RelicFragment : Fragment(), OnItemActionListener {

    private lateinit var binding: FragmentRelicBinding
    private val labyrinthVM by lazy { ViewModelProvider(requireParentFragment())[LabyrinthViewModel::class.java] }
    private val relicAdapter by lazy { ViewTypeAdapter<RelicVT>(onItemActionListener = this) }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentRelicBinding.inflate(inflater, container, false)
        binding.relicRecycler.layoutManager = GridLayoutManager(requireContext(), COLUMNS)
        binding.relicRecycler.adapter = relicAdapter
        labyrinthVM.relics.observe(viewLifecycleOwner) { show(it) }
        return binding.root
    }

    override fun onViewStateRestored(savedInstanceState: Bundle?) {
        super.onViewStateRestored(savedInstanceState)
        // Not before the saved text is back
        binding.relicSearch.doAfterTextChanged {
            labyrinthVM.query = it?.toString().orEmpty().trim()
            labyrinthVM.relics.value?.let { data -> show(data) }
        }
    }

    private fun show(data: Relics): Unit = with(binding) {
        relicProgress.isVisible = false
        relicSeries.setSteps(listOf(getString(R.string.content_all)) + data.series.map { it.name }, data.series.indexOfFirst { it.id == labyrinthVM.markId } + 1) {
            labyrinthVM.markId = data.series.getOrNull(it - 1)?.id ?: 0
            labyrinthVM.step = 0
            show(data)
        }
        relicRarity.setSteps(listOf(getString(R.string.content_all)) + (1..3).map { "★$it" }, labyrinthVM.rarity) {
            labyrinthVM.rarity = it
            show(data)
        }
        val series = data.series.find { it.id == labyrinthVM.markId }
        relicSeriesCard.isVisible = series != null
        if (series != null) {
            relicSeriesEffect.bind(Stepper(
                series.description,
                series.effects.map { getString(R.string.labyrinth_or_more_d, it.first) },
                { series.effects[it].second },
                {
                    labyrinthVM.step = it
                    ""
                }
            ).apply { selected = labyrinthVM.step })
        }
        val relics = data.relics.filter { it.matches(labyrinthVM.query, labyrinthVM.markId, labyrinthVM.rarity) }
        relicEmpty.isVisible = relics.isEmpty()
        relicAdapter.setList(relics.map { RelicVT(it) })
    }

    override fun onItemClicked(position: Int) {
        val relic = relicAdapter.list.getOrNull(position)?.data ?: return
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(relic.name)
            .setView(DialogRelicBinding.inflate(layoutInflater).apply { bindDetail(relic) }.root)
            .setPositiveButton(android.R.string.ok, null)
            .show()
    }

    private fun DialogRelicBinding.bindDetail(relic: Relic) {
        relicDetailCard.bind(relic)
        relicDetailCard.root.layoutParams.width = resources.getDimensionPixelSize(R.dimen.relic_size)
        relicDetailDescription.text = relic.description
        relicDetailSeriesTitle.isVisible = relic.markId != 0
        relicDetailSeries.isVisible = relic.markId != 0
        relicDetailSeries.text = getString(R.string.labyrinth_mark_s_d, relic.markName, relic.markCount)
        relicDetailEffect.text = relic.effect
        relicDetailPrice.text = listOfNotNull(
            relic.guild.takeIf { it.isNotEmpty() }?.let { getString(R.string.labyrinth_relic_guild_s, it) },
            getString(R.string.labyrinth_relic_price_s, "%,d".format(Locale.US, relic.price)),
            getString(R.string.labyrinth_relic_jewels_d, relic.jewels)
        ).joinToString("\n")
    }

    private companion object {
        const val COLUMNS = 5
    }
}
