package com.github.malitsplus.shizurunotes.ui.clanbattle.clanbattledetails

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.data.ClanBattlePhase
import com.github.malitsplus.shizurunotes.databinding.FragmentClanBattleDetailsBinding
import com.github.malitsplus.shizurunotes.ui.clanbattle.clanbattledetails.adapters.ClanBattlePhaseAdapter
import com.github.malitsplus.shizurunotes.ui.shared.SharedViewModelClanBattle

class ClanBattleDetailsFragment : Fragment() {

    companion object {
        private const val PHASE = "phase"

        // The system only calls the no-argument constructor when it restores a fragment, so parameters must be in arguments
        fun newInstance(phase: ClanBattlePhase) = ClanBattleDetailsFragment().apply {
            arguments = bundleOf(PHASE to phase.phase)
        }
    }

    lateinit var sharedClanBattle: SharedViewModelClanBattle

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sharedClanBattle = ViewModelProvider(requireActivity())[SharedViewModelClanBattle::class.java]
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val phase = sharedClanBattle.selectedPeriod.value?.phaseList?.find { it.phase == arguments?.getInt(PHASE) }
        val binding = DataBindingUtil.inflate<FragmentClanBattleDetailsBinding>(
            inflater, R.layout.fragment_clan_battle_details, container, false
        ).apply {
            lifecycleOwner = viewLifecycleOwner

            clanBattleBossRecycler.layoutManager = LinearLayoutManager(context)
            clanBattleBossRecycler.adapter = ClanBattlePhaseAdapter(
                phase?.bossList ?: mutableListOf()
            ).apply {
                setSharedClanBattleVM(sharedClanBattle)
            }
        }
        return binding.root
    }
}
