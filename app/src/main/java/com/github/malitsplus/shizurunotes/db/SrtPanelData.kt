package com.github.malitsplus.shizurunotes.db

class SrtPanelData(
    @Column("reading_id") val readingId: Int,
    val reading: String = "",
    @Column("read_type") val readType: Int = 0,
    @Column("panel_id") val panelId: Int = 0,
    @Column("detail_text") val detailText: String = ""
)
