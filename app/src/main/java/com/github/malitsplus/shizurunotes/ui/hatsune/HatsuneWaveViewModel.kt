package com.github.malitsplus.shizurunotes.ui.hatsune

import androidx.lifecycle.ViewModel
import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.ContentRow
import com.github.malitsplus.shizurunotes.data.EnemyWave
import com.github.malitsplus.shizurunotes.data.ScheduleState
import com.github.malitsplus.shizurunotes.data.WaveGroup
import com.github.malitsplus.shizurunotes.ui.base.ContentRowVT
import com.github.malitsplus.shizurunotes.ui.base.EnemyWaveVT
import com.github.malitsplus.shizurunotes.ui.base.RewardTotalVT
import com.github.malitsplus.shizurunotes.ui.base.HintTextVT
import com.github.malitsplus.shizurunotes.ui.base.ItemIconVT
import com.github.malitsplus.shizurunotes.ui.base.OnItemActionListener
import com.github.malitsplus.shizurunotes.ui.base.ViewType
import com.github.malitsplus.shizurunotes.ui.shared.SharedViewModelHatsune
import java.time.LocalDateTime

class HatsuneWaveViewModel(
    private val sharedHatsune: SharedViewModelHatsune
) : ViewModel() {

    val viewList = mutableListOf<ViewType<*>>()
        get() {
            field.clear()
            sharedHatsune.selectedHatsune.value?.let { stage ->
                val state = ScheduleState.of(stage.startTime, stage.endTime, LocalDateTime.now())
                field.add(ContentRowVT(ContentRow(stage.durationString, state = state), R.layout.item_content_card))
                stage.rewardTotal?.let { field.add(RewardTotalVT(it)) }
                if (stage.hatsuneItem.isNotEmpty()) {
                    field.add(HintTextVT("하드 드롭"))
                }
                stage.hatsuneItem.forEach { item ->
                    field.add(ItemIconVT(item))
                }
                if (stage.battleWaveGroupMap.isNotEmpty()) {
                    field.add(HintTextVT("보스"))
                } else if (stage.isLoaded) {
                    field.add(HintTextVT(I18N.getString(R.string.event_no_boss)))
                }
                stage.battleWaveGroupMap.forEach {
                    field.add(EnemyWaveVT(EnemyWave(it.key, it.value)))
                }
                if (stage.bonuses.isNotEmpty()) {
                    field.add(HintTextVT(I18N.getString(R.string.event_unit_bonus)))
                }
                stage.bonuses.forEach {
                    field.add(ContentRowVT(it))
                }
            }
            return field
        }
}

interface OnWaveClickListener : OnItemActionListener {
    fun onWaveClick(waveGroup: WaveGroup)
}