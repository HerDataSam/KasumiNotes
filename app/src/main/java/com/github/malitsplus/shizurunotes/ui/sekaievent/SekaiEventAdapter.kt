package com.github.malitsplus.shizurunotes.ui.sekaievent

import com.github.malitsplus.shizurunotes.data.Format
import android.view.View
import androidx.navigation.findNavController
import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.data.SekaiEvent
import com.github.malitsplus.shizurunotes.databinding.ListItemSekaiEventBinding
import com.github.malitsplus.shizurunotes.ui.base.BaseRecyclerAdapter
import com.github.malitsplus.shizurunotes.ui.shared.SharedViewModelClanBattle

class SekaiEventAdapter(
    private val sharedClanBattle: SharedViewModelClanBattle
) : BaseRecyclerAdapter<SekaiEvent, ListItemSekaiEventBinding>(R.layout.list_item_sekai_event) {

    override fun onBindViewHolder(holder: VH<ListItemSekaiEventBinding>, position: Int) {
        with(holder.binding) {
            val thisSekaiEvent = itemList[position]
            sekaiEvent = thisSekaiEvent
            textSekaiEventDate.text =
                Format.period(thisSekaiEvent.startTime, thisSekaiEvent.endTime)
            clickListener = View.OnClickListener { view ->
                thisSekaiEvent.SekaiBoss?.let { boss ->
                    sharedClanBattle.mSetSelectedBoss(boss)
                    view.findNavController().navigate(
                        SekaiEventFragmentDirections.actionNavSekaiEventToNavEnemy()
                    )
                }
            }
            executePendingBindings()
        }
    }
}