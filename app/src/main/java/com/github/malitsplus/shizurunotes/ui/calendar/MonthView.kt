package com.github.malitsplus.shizurunotes.ui.calendar

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.text.TextPaint
import android.text.TextUtils
import android.util.AttributeSet
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.ViewConfiguration
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.ui.today.title
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import kotlin.math.abs

/***
 * Grid of a month. The days are views, the bars are drawn below them
 */
class MonthView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ViewGroup(context, attrs) {
    private val locale = resources.configuration.locale
    private val density = resources.displayMetrics.density
    private val textColor = ContextCompat.getColor(context, R.color.textPrimary)
    private val weekendColor = ContextCompat.getColor(context, R.color.red_200)
    private val darkColor = ContextCompat.getColor(context, R.color.black_800)
    private val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { textSize = resources.getDimension(R.dimen.text_badge) }
    private val lineHeight = paint.fontSpacing
    private val headerHeight = lineHeight * 2
    private val numberHeight = lineHeight * 1.9f
    private val barHeight = lineHeight * 1.25f
    private val laneHeight = barHeight + 2 * density
    private val weekHeight = numberHeight + laneHeight * LANES + lineHeight * 1.2f
    private val touchSlop = ViewConfiguration.get(context).scaledTouchSlop
    private var touchX = 0f
    private var touchY = 0f

    private var calendar: MonthCalendar? = null
    private var today: LocalDate? = null
    private var selected: LocalDate? = null

    /** -1 = previous month, 1 = next month */
    var onSwipe: (Int) -> Unit = {}

    init {
        setWillNotDraw(false)
    }

    fun setMonth(calendar: MonthCalendar, today: LocalDate, selected: LocalDate, onDayClicked: (LocalDate) -> Unit) {
        this.calendar = calendar
        this.today = today
        this.selected = selected
        val days = calendar.weeks.flatMap { it.days }
        if (childCount != days.size) {
            removeAllViews()
            repeat(days.size) { addView(dayView()) }
        }
        val background = TypedValue()
        context.theme.resolveAttribute(android.R.attr.selectableItemBackground, background, true)
        days.forEachIndexed { index, day ->
            (getChildAt(index) as TextView).apply {
                text = day.dayOfMonth.toString()
                setTextColor(when {
                    day == today -> darkColor
                    day.dayOfWeek == DayOfWeek.SATURDAY || day.dayOfWeek == DayOfWeek.SUNDAY -> weekendColor
                    else -> textColor
                })
                alpha = if (YearMonth.from(day) == calendar.month) 1f else .4f
                setBackgroundResource(background.resourceId)
                isSelected = day == selected
                contentDescription = listOfNotNull(
                    "%d.%d %s".format(day.monthValue, day.dayOfMonth, day.dayOfWeek.getDisplayName(TextStyle.FULL, locale)),
                    if (day == today) context.getString(R.string.calendar_today) else null,
                    context.getString(R.string.calendar_schedules_d, calendar.schedules(day).size)
                ).joinToString(", ")
                setOnClickListener { onDayClicked(day) }
            }
        }
        requestLayout()
        invalidate()
    }

    private fun dayView() = TextView(context).apply {
        gravity = Gravity.CENTER_HORIZONTAL
        setPadding(0, (lineHeight * .3f).toInt(), 0, 0)
        setTextSize(TypedValue.COMPLEX_UNIT_PX, resources.getDimension(R.dimen.text_small))
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val width = MeasureSpec.getSize(widthMeasureSpec)
        for (i in 0 until childCount) {
            getChildAt(i).measure(
                MeasureSpec.makeMeasureSpec(width / DAYS, MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(weekHeight.toInt(), MeasureSpec.EXACTLY)
            )
        }
        setMeasuredDimension(width, (headerHeight + weekHeight * childCount / DAYS).toInt())
    }

    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
        for (i in 0 until childCount) {
            val left = width * (i % DAYS) / DAYS
            val top = (headerHeight + weekHeight * (i / DAYS)).toInt()
            getChildAt(i).let { it.layout(left, top, left + it.measuredWidth, top + it.measuredHeight) }
        }
    }

    override fun onDraw(canvas: Canvas) {
        val calendar = calendar ?: return
        val dayWidth = width / DAYS.toFloat()
        paint.textAlign = Paint.Align.CENTER
        calendar.weeks.first().days.forEachIndexed { index, day ->
            paint.color = if (index == 0 || index == DAYS - 1) weekendColor else textColor
            canvas.drawText(day.dayOfWeek.getDisplayName(TextStyle.NARROW, locale), dayWidth * (index + .5f), lineHeight * 1.3f, paint)
        }
        calendar.weeks.forEachIndexed { index, week -> drawWeek(canvas, week, headerHeight + weekHeight * index, dayWidth) }
    }

    private fun drawWeek(canvas: Canvas, week: CalendarWeek, top: Float, dayWidth: Float) {
        paint.color = textColor
        paint.alpha = 30
        canvas.drawRect(0f, top, width.toFloat(), top + density, paint)
        week.days.forEachIndexed { index, day ->
            val x = dayWidth * index
            if (day == selected) {
                paint.color = textColor
                paint.alpha = 40
                canvas.drawRoundRect(x + density, top + density, x + dayWidth - density, top + weekHeight - density, 6 * density, 6 * density, paint)
            }
            if (day == today) {
                paint.color = weekendColor
                canvas.drawCircle(x + dayWidth / 2, top + numberHeight / 2, numberHeight / 2 - density, paint)
            }
            val hidden = week.hidden(index, LANES)
            if (hidden > 0) {
                paint.color = textColor
                paint.textAlign = Paint.Align.CENTER
                canvas.drawText(context.getString(R.string.timeline_more_d, hidden), x + dayWidth / 2, top + numberHeight + laneHeight * LANES + lineHeight * .85f, paint)
            }
        }
        paint.textAlign = Paint.Align.LEFT
        week.bars.filter { it.lane < LANES }.forEach { item ->
            val left = dayWidth * item.first + density
            val right = dayWidth * (item.last + 1) - density
            val barTop = top + numberHeight + laneHeight * item.lane
            paint.color = ContextCompat.getColor(context, item.bar.group.color)
            canvas.drawRoundRect(left, barTop, right, barTop + barHeight, 3 * density, 3 * density, paint)
            paint.color = darkColor
            val title = TextUtils.ellipsize(item.bar.title(context), paint, right - left - 6 * density, TextUtils.TruncateAt.END).toString()
            canvas.drawText(title, left + 3 * density, barTop + barHeight * .78f, paint)
        }
    }

    override fun onInterceptTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                touchX = event.x
                touchY = event.y
            }
            MotionEvent.ACTION_MOVE -> {
                val x = abs(event.x - touchX)
                if (x > touchSlop && x > abs(event.y - touchY) * 2) {
                    parent.requestDisallowInterceptTouchEvent(true)
                    return true
                }
            }
        }
        return false
    }

    /** Only gets the swipes, the days handle the clicks */
    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.actionMasked == MotionEvent.ACTION_UP) {
            val x = event.x - touchX
            if (abs(x) > width / 6f) onSwipe(if (x > 0) -1 else 1)
        }
        return true
    }

    private companion object {
        const val DAYS = 7

        /** Bars per day, the others are counted */
        const val LANES = 4
    }
}
