package com.github.malitsplus.shizurunotes.ui.labyrinth

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.navigation.fragment.findNavController
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.data.ContentPage
import com.github.malitsplus.shizurunotes.data.PointReward
import com.github.malitsplus.shizurunotes.data.Relic
import com.github.malitsplus.shizurunotes.data.RelicSeries
import com.github.malitsplus.shizurunotes.data.SkillTree
import com.github.malitsplus.shizurunotes.databinding.FragmentKnightBinding
import com.github.malitsplus.shizurunotes.db.MasterLabyrinth
import com.github.malitsplus.shizurunotes.ui.MainActivity
import com.github.malitsplus.shizurunotes.ui.base.ViewType
import com.github.malitsplus.shizurunotes.ui.content.ContentFragment
import com.google.android.material.tabs.TabLayoutMediator
import kotlin.concurrent.thread

class Relics(val relics: List<Relic>, val series: List<RelicSeries>)

class LabyrinthRewards(
    val total: List<ViewType<*>>, val points: List<PointReward>, val missions: List<ViewType<*>>, val shop: List<ViewType<*>>
)

/***
 * Shared by the tabs, also keeps what the user selected
 */
class LabyrinthViewModel : ViewModel() {
    val relics = MutableLiveData<Relics>()
    val tree = MutableLiveData<SkillTree>()
    val rewards = MutableLiveData<LabyrinthRewards>()
    var enhanceNames = emptyMap<Int, String>()
        private set

    var query = ""
    var markId = 0
    var rarity = 0
    var step = 0
    var rewardPage = 0

    init {
        thread {
            val master = MasterLabyrinth()
            relics.postValue(Relics(master.relics(), master.series()))
            enhanceNames = master.enhanceNames()
            tree.postValue(master.enhanceTree())
            rewards.postValue(LabyrinthRewards(master.rewardTotal(), master.pointRewards(), master.missions(), master.shop()))
        }
    }
}

/***
 * 여명계 라비린스
 */
class LabyrinthFragment : Fragment() {

    override fun onAttach(context: Context) {
        super.onAttach(context)
        (activity as MainActivity).hideBottomNavigation()
    }

    override fun onDetach() {
        (activity as MainActivity).showBottomNavigation()
        super.onDetach()
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val binding = FragmentKnightBinding.inflate(inflater, container, false)
        with(binding) {
            knightToolbar.setTitle(R.string.title_labyrinth)
            knightToolbar.setNavigationOnClickListener { findNavController().navigateUp() }
            knightPager.adapter = object : FragmentStateAdapter(this@LabyrinthFragment) {
                override fun getItemCount() = TABS.size
                override fun createFragment(position: Int): Fragment = when (position) {
                    0 -> RelicFragment()
                    1 -> ContentFragment.embedded(ContentPage.LABYRINTH_GUIDE)
                    2 -> AlphaEnhanceFragment()
                    else -> LabyrinthRewardFragment()
                }
            }
            // Swiping moves the node map
            knightPager.isUserInputEnabled = false
            TabLayoutMediator(knightTabs, knightPager, true, false) { tab, position -> tab.setText(TABS[position]) }.attach()
        }
        return binding.root
    }

    private companion object {
        val TABS = listOf(R.string.labyrinth_relics, R.string.labyrinth_guide, R.string.labyrinth_enhance, R.string.labyrinth_rewards)
    }
}
