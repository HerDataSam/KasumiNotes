package com.github.malitsplus.shizurunotes.ui.menu

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.databinding.FragmentMenuGridBinding
import com.github.malitsplus.shizurunotes.ui.base.HintTextVT
import com.github.malitsplus.shizurunotes.ui.base.MenuEntryVT
import com.github.malitsplus.shizurunotes.ui.base.ViewType
import com.github.malitsplus.shizurunotes.ui.base.ViewTypeAdapter

/***
 * Three-column menu, each section has a title across all columns
 */
abstract class MenuGridFragment : Fragment(), OnMenuEntryClickListener {

    /** Toolbar title (string resource) */
    protected abstract val titleId: Int

    /** Section title (string resource) to menu entries */
    protected abstract val sections: List<Pair<Int, List<MenuEntry>>>

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val binding = FragmentMenuGridBinding.inflate(inflater, container, false)
        val viewList = sections.flatMap { (title, entries) ->
            listOf<ViewType<*>>(HintTextVT(getString(title))) + entries.map { MenuEntryVT(it) }
        }
        val menuAdapter = ViewTypeAdapter(viewList.toMutableList(), this)
        binding.menuGridToolbar.setTitle(titleId)
        binding.menuGridRecycler.apply {
            adapter = menuAdapter
            layoutManager = GridLayoutManager(context, SPAN_COUNT).apply {
                spanSizeLookup = object : GridLayoutManager.SpanSizeLookup() {
                    override fun getSpanSize(position: Int): Int {
                        return when (menuAdapter.getItemViewType(position)) {
                            R.layout.item_menu_entry -> 1
                            else -> SPAN_COUNT
                        }
                    }
                }
            }
        }
        return binding.root
    }

    override fun onMenuEntryClicked(entry: MenuEntry) {
        findNavController().navigate(entry.navAction)
    }

    override fun onItemClicked(position: Int) {
    }

    private companion object {
        const val SPAN_COUNT = 3
    }
}
