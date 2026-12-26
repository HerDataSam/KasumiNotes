package com.github.malitsplus.shizurunotes.ui.content

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.navigation.navOptions
import androidx.recyclerview.widget.LinearLayoutManager
import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.data.ContentLink
import com.github.malitsplus.shizurunotes.data.ContentPage
import com.github.malitsplus.shizurunotes.data.WaveGroup
import com.github.malitsplus.shizurunotes.databinding.FragmentContentBinding
import com.github.malitsplus.shizurunotes.ui.MainActivity
import com.github.malitsplus.shizurunotes.ui.base.ViewTypeAdapter
import com.github.malitsplus.shizurunotes.ui.hatsune.OnWaveClickListener
import com.github.malitsplus.shizurunotes.ui.shared.SharedViewModelClanBattle
import com.google.android.material.dialog.MaterialAlertDialogBuilder

interface OnContentClickListener : OnWaveClickListener {
    fun onLinkClick(link: ContentLink)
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
            title = linkTitle ?: findNavController().currentDestination?.label
            setNavigationOnClickListener { findNavController().navigateUp() }
        }
        binding.contentRecycler.layoutManager = LinearLayoutManager(requireContext())
        binding.contentMap.onNodeClick = {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle(it.title)
                .setMessage(it.description)
                .setPositiveButton(android.R.string.ok, null)
                .show()
        }
        contentVM.content.observe(viewLifecycleOwner) {
            binding.contentProgressBar.isVisible = false
            binding.contentRecycler.adapter = ViewTypeAdapter(it.rows.toMutableList(), this)
            binding.contentMap.map = it.map
            binding.contentMap.isVisible = it.map != null
            binding.contentEmptyText.isVisible = it.map == null && it.rows.isEmpty()
        }
        contentVM.load(
            ContentPage.valueOf(requireNotNull(requireArguments().getString(PAGE))), requireArguments().getInt(ID)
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

    private companion object {
        const val PAGE = "page"
        const val ID = "id"
        const val TITLE = "title"
    }
}
