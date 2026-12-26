package com.github.malitsplus.shizurunotes.ui.labyrinth

import com.github.malitsplus.shizurunotes.data.Format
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
import com.github.malitsplus.shizurunotes.data.nextReward
import com.github.malitsplus.shizurunotes.databinding.FragmentLabyrinthRewardBinding
import com.github.malitsplus.shizurunotes.ui.base.PointRewardVT
import com.github.malitsplus.shizurunotes.ui.base.ViewType
import com.github.malitsplus.shizurunotes.ui.base.ViewTypeAdapter
import com.github.malitsplus.shizurunotes.user.UserSettings

/***
 * Rewards for points with the own points, missions and shop
 */
class LabyrinthRewardFragment : Fragment() {

    private lateinit var binding: FragmentLabyrinthRewardBinding
    private val labyrinthVM by lazy { ViewModelProvider(requireParentFragment())[LabyrinthViewModel::class.java] }
    private val rewardAdapter by lazy { ViewTypeAdapter<ViewType<*>>() }
    private val points get() = UserSettings.get().preference.getLong(POINTS, 0)

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentLabyrinthRewardBinding.inflate(inflater, container, false)
        with(binding) {
            labyrinthRewardRecycler.layoutManager = GridLayoutManager(requireContext(), COLUMNS).apply {
                spanSizeLookup = object : GridLayoutManager.SpanSizeLookup() {
                    override fun getSpanSize(position: Int) = if (rewardAdapter.list.getOrNull(position) is PointRewardVT) 1 else COLUMNS
                }
            }
            labyrinthRewardRecycler.adapter = rewardAdapter
            if (points > 0) labyrinthPoints.setText(points.toString())
        }
        labyrinthVM.rewards.observe(viewLifecycleOwner) { show(it) }
        return binding.root
    }

    override fun onViewStateRestored(savedInstanceState: Bundle?) {
        super.onViewStateRestored(savedInstanceState)
        binding.labyrinthPoints.doAfterTextChanged { text ->
            UserSettings.get().preference.edit().putLong(POINTS, text?.toString()?.toLongOrNull() ?: 0).apply()
            labyrinthVM.rewards.value?.let {
                updatePoints(it)
                rewardAdapter.notifyDataSetChanged()
            }
        }
    }

    private fun show(rewards: LabyrinthRewards) {
        with(binding) {
            labyrinthRewardProgress.isVisible = false
            labyrinthRewardPages.setSteps(PAGES.map { getString(it) }, labyrinthVM.rewardPage) {
                labyrinthVM.rewardPage = it
                show(rewards)
            }
            labyrinthPointsLayout.isVisible = labyrinthVM.rewardPage == 0 && rewards.points.isNotEmpty()
        }
        rewardAdapter.setList(when (labyrinthVM.rewardPage) {
            0 -> rewards.total + rewards.points.map { PointRewardVT(it) }
            1 -> rewards.missions
            else -> rewards.shop
        })
        binding.labyrinthRewardRecycler.scrollToPosition(0)
        if (labyrinthVM.rewardPage == 0) updatePoints(rewards)
    }

    /** Marks the received rewards and moves to the next one */
    private fun updatePoints(rewards: LabyrinthRewards) {
        if (rewards.points.isEmpty()) return
        val next = nextReward(rewards.points, points)
        rewards.points.forEachIndexed { index, reward ->
            reward.isReached = reward.points <= points
            reward.isNext = points > 0 && index == next && !reward.isReached
        }
        val missing = rewards.points[next].points - points
        binding.labyrinthPointsLayout.helperText = when {
            points == 0L -> " "
            missing > 0 -> getString(R.string.labyrinth_next_s, Format.number(missing))
            else -> getString(R.string.labyrinth_all_received)
        }
        if (points > 0 && labyrinthVM.rewardPage == 0)
            (binding.labyrinthRewardRecycler.layoutManager as GridLayoutManager).scrollToPositionWithOffset(rewards.total.size + next, 0)
    }

    private companion object {
        const val COLUMNS = 5
        const val POINTS = "labyrinthPoints"
        val PAGES = listOf(R.string.labyrinth_point_rewards, R.string.labyrinth_missions, R.string.labyrinth_shop)
    }
}
