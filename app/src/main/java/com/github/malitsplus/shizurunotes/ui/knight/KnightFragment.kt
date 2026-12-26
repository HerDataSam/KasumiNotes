package com.github.malitsplus.shizurunotes.ui.knight

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.github.malitsplus.shizurunotes.databinding.FragmentKnightBinding
import com.github.malitsplus.shizurunotes.ui.MainActivity
import com.google.android.material.tabs.TabLayoutMediator

class KnightFragment : Fragment() {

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
            knightToolbar.setNavigationOnClickListener { findNavController().navigateUp() }
            knightPager.adapter = object : FragmentStateAdapter(this@KnightFragment) {
                override fun getItemCount() = KnightPage.values().size
                override fun createFragment(position: Int): Fragment = when (KnightPage.values()[position]) {
                    KnightPage.DETAIL -> KnightDetailFragment()
                    KnightPage.TALENT_LEVEL -> KnightLevelFragment()
                    KnightPage.TALENT_SKILL -> SkillTreeFragment.newInstance(isMaster = false)
                    KnightPage.MASTER_SKILL -> SkillTreeFragment.newInstance(isMaster = true)
                    KnightPage.ROLE_MASTERY -> RoleMasteryFragment()
                }
            }
            // Swiping moves the sliders and the node maps
            knightPager.isUserInputEnabled = false
            // The animation can stop at the wrong page when it skips some
            TabLayoutMediator(knightTabs, knightPager, true, false) { tab, position -> tab.setText(KnightPage.values()[position].title) }.attach()
        }
        return binding.root
    }
}
