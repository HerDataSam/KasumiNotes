package com.github.malitsplus.shizurunotes.db;

class HatsuneSchedule (
    @Column("event_id") val eventId: Int,
    @Column("title") val title: String,
    @Column("teaser_time") val teaserTime: String,
    @Column("start_time") val startTime: String,
    @Column("end_time") val endTime: String,
    @Column("banner_unit_id") val bannerUnitId: Int = 0,
    @Column("original_event_id") val originalEventId: Int = 0,
) {
    /** The same for the first run, its reruns and its side story */
    val rootId: Int
        get() = if (originalEventId != 0) originalEventId else eventId
}
