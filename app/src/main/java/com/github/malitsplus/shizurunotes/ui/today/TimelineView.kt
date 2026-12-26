package com.github.malitsplus.shizurunotes.ui.today

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.text.format.DateFormat
import android.util.AttributeSet
import android.util.TypedValue
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.isVisible
import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.data.EventSchedule
import com.github.malitsplus.shizurunotes.databinding.ItemTimelineBarBinding
import com.github.malitsplus.shizurunotes.ui.base.loadImage
import java.time.DayOfWeek
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle

private fun View.dp(value: Float) = value * resources.displayMetrics.density
private fun View.sp(value: Float) =
    TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, value, resources.displayMetrics)

/** Dates must still fit when the font is enlarged */
private val View.dayWidth: Float
    get() = dp(Timeline.DAY_WIDTH_DP.toFloat()) * resources.configuration.fontScale.coerceIn(1f, 1.5f)

private val LocalDate.isWeekend: Boolean
    get() = dayOfWeek == DayOfWeek.SATURDAY || dayOfWeek == DayOfWeek.SUNDAY

fun EventSchedule.timeText(context: Context, now: LocalDateTime): String {
    fun text(duration: Duration): String {
        val hours = duration.toHours()
        return if (hours >= 24)
            context.getString(R.string.timeline_d_h, hours / 24, hours % 24)
        else
            context.getString(R.string.timeline_h_m, hours, duration.toMinutes() % 60)
    }
    return when {
        startTime.isAfter(now) -> context.getString(R.string.timeline_starts_in_s, text(Duration.between(now, startTime)))
        endTime.isAfter(now) -> context.getString(R.string.timeline_left_s, text(Duration.between(now, endTime)))
        else -> context.getString(R.string.today_ended)
    }
}

fun TimelineBar.title(context: Context): String {
    val title = schedules.first().title.trim()
    return if (schedules.size == 1) title
    else context.getString(R.string.timeline_merged_s_d, title, schedules.size - 1)
}

/***
 * Date axis, fixed at the top and only scrolled horizontally
 */
class TimelineAxisView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {
    private val locale = resources.configuration.locale
    private val monthFormat = DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, "MMMM"), locale)
    private val textColor = ContextCompat.getColor(context, R.color.textPrimary)
    private val weekendColor = ContextCompat.getColor(context, R.color.red_200)
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val lineHeight = sp(18f)

    var timeline: Timeline? = null
        set(value) {
            field = value
            contentDescription = value?.let { "${it.now.format(monthFormat)} ${it.now.dayOfMonth}, ${time(it)}" }
            invalidate()
        }

    /** The month stays at the left edge of the screen */
    var stickyX = 0
        set(value) {
            field = value
            invalidate()
        }

    private fun time(timeline: Timeline) = timeline.now.format(DateTimeFormatter.ofPattern("HH:mm", locale))

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        setMeasuredDimension((dayWidth * Timeline.DAYS).toInt(), (lineHeight * 4 + dp(4f)).toInt())
    }

    override fun onDraw(canvas: Canvas) {
        val timeline = timeline ?: return
        paint.textSize = sp(13f)
        for (i in 0 until Timeline.DAYS) {
            val date = timeline.from.plusDays(i.toLong())
            paint.color = if (date.isWeekend) weekendColor else textColor
            paint.textAlign = Paint.Align.CENTER
            val x = dayWidth * (i + .5f)
            canvas.drawText(date.dayOfWeek.getDisplayName(TextStyle.NARROW, locale), x, lineHeight * 1.8f, paint)
            paint.isFakeBoldText = date == timeline.now.toLocalDate()
            canvas.drawText(date.dayOfMonth.toString(), x, lineHeight * 2.8f, paint)
            paint.isFakeBoldText = false
            if (i == 0 || date.dayOfMonth == 1) {
                // The next month's text pushes the current month to the left
                val monthEnd = (i + date.lengthOfMonth() - date.dayOfMonth + 1) * dayWidth
                val month = date.format(monthFormat)
                val left = maxOf(i * dayWidth, stickyX.toFloat())
                    .coerceAtMost(maxOf(i * dayWidth, monthEnd - paint.measureText(month) - dp(16f)))
                paint.color = textColor
                paint.textAlign = Paint.Align.LEFT
                canvas.drawText(month, left + dp(8f), lineHeight * .8f, paint)
            }
        }
        drawNow(canvas, timeline)
    }

    private fun drawNow(canvas: Canvas, timeline: Timeline) {
        val x = timeline.nowPosition * dayWidth
        val text = time(timeline)
        paint.textAlign = Paint.Align.CENTER
        paint.textSize = sp(12f)
        val half = paint.measureText(text) / 2 + dp(6f)
        paint.color = ContextCompat.getColor(context, R.color.red_200)
        canvas.drawRoundRect(x - half, lineHeight * 3f, x + half, height.toFloat(), dp(8f), dp(8f), paint)
        paint.color = ContextCompat.getColor(context, R.color.black_800)
        canvas.drawText(text, x, lineHeight * 3.8f, paint)
    }
}

/***
 * Content of the timeline. The outer HorizontalScrollView scrolls horizontally and the ScrollView vertically
 */
class TimelineView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ViewGroup(context, attrs) {
    private class Item(val view: View, val left: Int, val width: Int, val text: View? = null, val icons: View? = null)

    private var timeline: Timeline? = null
    private var rows: List<List<Item>> = emptyList()
    private val rowGap = dp(4f).toInt()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var stickyX = 0

    init {
        setWillNotDraw(false)
    }

    fun setTimeline(
        timeline: Timeline,
        showCampaign: Boolean,
        onBarClicked: (TimelineBar) -> Unit,
        onCampaignClicked: () -> Unit
    ) {
        this.timeline = timeline
        removeAllViews()
        val result = mutableListOf<List<Item>>()
        timeline.lanes.mapTo(result) { lane -> lane.map { barItem(timeline, it, onBarClicked) } }
        if (timeline.campaignLanes.isNotEmpty()) {
            result.add(listOf(campaignHeader(timeline.campaignLanes.sumOf { it.size }, showCampaign, onCampaignClicked)))
            if (showCampaign) {
                timeline.campaignLanes.mapTo(result) { lane -> lane.map { barItem(timeline, it, onBarClicked) } }
            }
        }
        if (result.isEmpty()) {
            result.add(listOf(textItem(context.getString(R.string.today_no_schedule))))
        }
        rows = result
        rows.flatten().forEach { addView(it.view) }
        requestLayout()
        invalidate()
    }

    private fun barItem(timeline: Timeline, bar: TimelineBar, onClicked: (TimelineBar) -> Unit): Item {
        val inset = dp(1f)
        val left = (timeline.left(bar) * dayWidth + inset).toInt()
        val width = (timeline.right(bar) * dayWidth - inset).toInt() - left
        val title = bar.title(context)
        val time = bar.schedules.first().timeText(context, timeline.now)
        val binding = ItemTimelineBarBinding.inflate(LayoutInflater.from(context), this, false)
        with(binding) {
            timelineBarTitle.text = title
            timelineBarTime.text = time
            timelineBarCard.setCardBackgroundColor(ContextCompat.getColor(context, bar.group.color))
            timelineBarCard.contentDescription =
                listOf(bar.group.label, title, time, bar.schedules.first().durationString).joinToString(", ")
            timelineBarCard.setOnClickListener { onClicked(bar) }

            // Leave at least 96dp for the text in the part visible at the start position
            val visibleWidth = left + width - maxOf(left, initialScrollX)
            val urls = bar.schedules.first().unitIconUrls
            val iconSize = dp(36f).toInt()
            val count = ((visibleWidth - dp(96f)) / iconSize).toInt().coerceIn(0, MAX_ICONS).coerceAtMost(urls.size)
            urls.take(count).forEach { url ->
                val icon = ImageView(context)
                loadImage(icon, url, R.drawable.mic_chara_icon_place_holder, R.drawable.mic_chara_icon_error)
                timelineBarIcons.addView(icon, 0, LayoutParams(iconSize, iconSize))
            }
            if (count in 1 until urls.size) {
                val more = TextView(context)
                more.text = context.getString(R.string.timeline_more_d, urls.size - count)
                more.setTextColor(ContextCompat.getColor(context, R.color.black_800))
                timelineBarIcons.addView(more)
            }
            timelineBarIcons.isVisible = count > 0
            return Item(timelineBarCard, left, width, timelineBarText, timelineBarIcons)
        }
    }

    private fun textItem(text: String): Item {
        val view = TextView(context)
        view.text = text
        view.gravity = Gravity.CENTER_VERTICAL
        view.minimumHeight = dp(48f).toInt()
        view.setPadding(dp(16f).toInt(), 0, dp(16f).toInt(), 0)
        view.setTextColor(ContextCompat.getColor(context, R.color.textPrimary))
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
        return Item(view, 0, resources.displayMetrics.widthPixels)
    }

    private fun campaignHeader(count: Int, expanded: Boolean, onClicked: () -> Unit): Item {
        val item = textItem(context.getString(if (expanded) R.string.timeline_campaign_expanded_d else R.string.timeline_campaign_collapsed_d, count))
        item.view.contentDescription = context.getString(R.string.timeline_campaign_d, count)
        ViewCompat.setStateDescription(
            item.view,
            context.getString(if (expanded) R.string.timeline_expanded else R.string.timeline_collapsed)
        )
        val background = TypedValue()
        context.theme.resolveAttribute(android.R.attr.selectableItemBackground, background, true)
        item.view.setBackgroundResource(background.resourceId)
        item.view.setOnClickListener { onClicked() }
        return item
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        var height = rowGap
        rows.forEach { row ->
            row.forEach {
                it.view.measure(exactly(it.width), MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED))
            }
            val rowHeight = row.maxOf { it.view.measuredHeight }
            row.forEach { it.view.measure(exactly(it.width), exactly(rowHeight)) }
            height += rowHeight + rowGap
        }
        setMeasuredDimension((dayWidth * Timeline.DAYS).toInt(), resolveSize(height, heightMeasureSpec))
    }

    private fun exactly(size: Int) = MeasureSpec.makeMeasureSpec(size, MeasureSpec.EXACTLY)

    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
        var top = rowGap
        rows.forEach { row ->
            row.forEach { it.view.layout(it.left, top, it.left + it.width, top + it.view.measuredHeight) }
            top += row.first().view.measuredHeight + rowGap
        }
        setStickyX(stickyX)
    }

    /** While scrolling, the start of the text stays at the left edge of the screen. What doesn't fit is cut off by the icons on the right */
    fun setStickyX(x: Int) {
        stickyX = x
        rows.flatten().forEach { item ->
            if (item.text == null) {
                item.view.translationX = x.toFloat()
            } else {
                val iconWidth = if (item.icons?.isVisible == true) item.icons.width else 0
                val max = (item.width - iconWidth - dp(24f).toInt()).coerceAtLeast(0)
                item.text.translationX = (x - item.left).coerceIn(0, max).toFloat()
            }
        }
    }

    override fun onDraw(canvas: Canvas) {
        val timeline = timeline ?: return
        for (i in 0 until Timeline.DAYS) {
            val x = i * dayWidth
            if (timeline.from.plusDays(i.toLong()).isWeekend) {
                paint.color = ContextCompat.getColor(context, R.color.textPrimary)
                paint.alpha = 20
                canvas.drawRect(x, 0f, x + dayWidth, height.toFloat(), paint)
            }
            paint.color = ContextCompat.getColor(context, R.color.textPrimary)
            paint.alpha = 30
            canvas.drawRect(x, 0f, x + dp(1f), height.toFloat(), paint)
        }
        // Drawn below the content so that it doesn't cover the text
        paint.color = ContextCompat.getColor(context, R.color.red_200)
        val x = timeline.nowPosition * dayWidth
        canvas.drawRect(x - dp(1f), 0f, x + dp(1f), height.toFloat(), paint)
    }

    /** Show today near the left edge */
    val initialScrollX: Int
        get() = ((Timeline.DAYS_BEFORE - .5f) * dayWidth).toInt()

    private companion object {
        const val MAX_ICONS = 4
    }
}
