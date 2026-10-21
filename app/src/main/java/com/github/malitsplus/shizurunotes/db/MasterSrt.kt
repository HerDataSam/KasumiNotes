package com.github.malitsplus.shizurunotes.db

import com.github.malitsplus.shizurunotes.data.SrtPanel

class MasterSrt {
    fun getSrtPanels(): MutableList<SrtPanel> {
        val srtPanelList = mutableListOf<SrtPanel>()
        DBHelper.get().getSrtPanel()?.forEach {
            val srtPanel = SrtPanel(
                it.readingId,
                it.reading,
                it.readType,
                it.panelId,
                it.detailText
            )

            srtPanelList.add(srtPanel)
        }
        return srtPanelList
    }
}
