package com.github.malitsplus.shizurunotes.ui.content

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.util.AttributeSet
import android.util.TypedValue
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.View
import android.widget.OverScroller
import androidx.annotation.ColorRes
import androidx.core.content.ContextCompat
import androidx.core.graphics.ColorUtils
import androidx.core.view.ViewCompat
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import androidx.customview.widget.ExploreByTouchHelper
import com.bumptech.glide.Glide
import com.bumptech.glide.request.target.CustomTarget
import com.bumptech.glide.request.transition.Transition
import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.data.MapNode
import com.github.malitsplus.shizurunotes.data.NodeMap
import com.github.malitsplus.shizurunotes.data.NodeState
import com.google.android.material.color.MaterialColors
import kotlin.math.cos
import kotlin.math.sign
import kotlin.math.sin

/***
 * Node map that can be dragged and zoomed (skill trees, caravan board)
 */
class NodeMapView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    var onNodeClick: (MapNode) -> Unit = {}

    var map: NodeMap? = null
        set(value) {
            field = value
            nodeById = value?.nodes.orEmpty().associateBy { it.id }
            minX = value?.nodes?.minOfOrNull { it.x } ?: 0
            minY = value?.nodes?.minOfOrNull { it.y } ?: 0
            cellWidth = dp(value?.cellWidthDp ?: 0)
            cellHeight = dp(value?.cellHeightDp ?: 0)
            contentWidth = ((value?.nodes?.maxOfOrNull { it.x } ?: 0) - minX + 1) * cellWidth
            contentHeight = ((value?.nodes?.maxOfOrNull { it.y } ?: 0) - minY + 1) * cellHeight
            centerX = Float.NaN
            resetPosition()
            loadIcons()
        }

    /** Node to show in the center first, null = the first node. Set it before [map] */
    var focusId: Int? = null

    private val icons = mutableMapOf<String, Drawable>()
    private var nodeById = emptyMap<Int, MapNode>()
    private var minX = 0
    private var minY = 0
    private var cellWidth = 0f
    private var cellHeight = 0f
    private var contentWidth = 0f
    private var contentHeight = 0f

    private val minZoom
        get() = minOf(width / contentWidth, height / contentHeight).coerceIn(MIN_ZOOM, 1f)
    private var zoom = 1f
    private var offsetX = 0f
    private var offsetY = 0f

    /** Point of the map in the middle of the view, as the user left it. NaN = not placed yet */
    private var centerX = Float.NaN
    private var centerY = Float.NaN

    /** To save and restore what the user sees. Set it after [map] */
    var position: FloatArray
        get() = floatArrayOf(centerX, centerY, zoom)
        set(value) {
            centerX = value[0]
            centerY = value[1]
            zoom = value[2]
            place()
        }

    private val gap = dp(6)
    private val arrow = Path()
    private val hexagon = Path()
    private val corner = dp(8)
    private val radius = dp(38)
    private val rect = RectF()
    private val backgroundColor = MaterialColors.getColor(this, android.R.attr.colorBackground)
    private val nodePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val linkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        strokeWidth = dp(3)
    }
    private val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(3)
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        textSize = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, 11f, resources.displayMetrics)
    }

    private val scroller = OverScroller(context)
    private val gestureDetector = GestureDetector(context, object : GestureDetector.SimpleOnGestureListener() {
        override fun onDown(e: MotionEvent): Boolean {
            scroller.forceFinished(true)
            return true
        }

        override fun onScroll(e1: MotionEvent?, e2: MotionEvent, distanceX: Float, distanceY: Float): Boolean {
            moveTo(offsetX - distanceX, offsetY - distanceY)
            return true
        }

        override fun onFling(e1: MotionEvent?, e2: MotionEvent, velocityX: Float, velocityY: Float): Boolean {
            scroller.fling(
                offsetX.toInt(), offsetY.toInt(), velocityX.toInt(), velocityY.toInt(),
                Int.MIN_VALUE / 2, Int.MAX_VALUE / 2, Int.MIN_VALUE / 2, Int.MAX_VALUE / 2
            )
            postInvalidateOnAnimation()
            return true
        }

        override fun onSingleTapUp(e: MotionEvent): Boolean {
            nodeAt(e.x, e.y)?.let {
                performClick()
                onNodeClick(it)
            }
            return true
        }
    })
    private val scaleDetector = ScaleGestureDetector(context, object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
        override fun onScale(detector: ScaleGestureDetector): Boolean {
            val old = zoom
            zoom = (zoom * detector.scaleFactor).coerceIn(minZoom, MAX_ZOOM)
            moveTo(
                detector.focusX - (detector.focusX - offsetX) * zoom / old,
                detector.focusY - (detector.focusY - offsetY) * zoom / old
            )
            return true
        }
    })

    /** Lets TalkBack select each node */
    private val touchHelper = object : ExploreByTouchHelper(this) {
        override fun getVirtualViewAt(x: Float, y: Float): Int = nodeAt(x, y)?.id ?: INVALID_ID

        override fun getVisibleVirtualViews(virtualViewIds: MutableList<Int>) {
            map?.nodes?.filter { isOnScreen(it) }?.mapTo(virtualViewIds) { it.id }
        }

        override fun onPopulateNodeForVirtualView(virtualViewId: Int, node: AccessibilityNodeInfoCompat) {
            val target = nodeById[virtualViewId]
            node.contentDescription = target?.let {
                if (map?.isRound == true) "${it.title}, ${it.caption}, ${resources.getString(it.state.text)}"
                else "${it.title}, ${it.description}"
            }.orEmpty()
            node.addAction(AccessibilityNodeInfoCompat.ACTION_CLICK)
            target?.let { setRect(it) } ?: rect.setEmpty()
            @Suppress("DEPRECATION")
            node.setBoundsInParent(Rect().also { rect.roundOut(it) }.takeUnless { it.isEmpty } ?: Rect(0, 0, 1, 1))
        }

        override fun onPerformActionForVirtualView(virtualViewId: Int, action: Int, arguments: Bundle?): Boolean {
            if (action != AccessibilityNodeInfoCompat.ACTION_CLICK) return false
            onNodeClick(nodeById[virtualViewId] ?: return false)
            return true
        }
    }

    init {
        ViewCompat.setAccessibilityDelegate(this, touchHelper)
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        // A pager lays its pages out with a temporary size first, so this must not move the map
        if (centerX.isNaN()) resetPosition() else place()
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        scaleDetector.onTouchEvent(event)
        if (!scaleDetector.isInProgress) gestureDetector.onTouchEvent(event)
        return true
    }

    override fun dispatchHoverEvent(event: MotionEvent): Boolean =
        touchHelper.dispatchHoverEvent(event) || super.dispatchHoverEvent(event)

    override fun computeScroll() {
        if (scroller.computeScrollOffset()) {
            moveTo(scroller.currX.toFloat(), scroller.currY.toFloat())
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val nodes = map?.nodes ?: return
        canvas.save()
        canvas.translate(offsetX, offsetY)
        canvas.scale(zoom, zoom)
        nodes.forEach { node ->
            nodeById[node.shortcut]?.let { drawArrow(canvas, node, it, R.color.Pigeon) }
            node.links.mapNotNull { nodeById[it] }.forEach {
                if (map?.isRound == false) {
                    drawArrow(canvas, node, it, R.color.yellow_900)
                    return@forEach
                }
                val isReached = map?.isRound == true && node.isReached && it.isReached
                linkPaint.color = ContextCompat.getColor(context, if (isReached) R.color.green_350 else R.color.colorCustom)
                canvas.drawLine(centerX(node), centerY(node), centerX(it), centerY(it), linkPaint)
            }
        }
        nodes.filter { isOnScreen(it) }.forEach { node ->
            if (map?.isRound == true) {
                drawRound(canvas, node)
                return@forEach
            }
            rect.set(
                centerX(node) - cellWidth / 2 + gap, centerY(node) - cellHeight / 2 + gap,
                centerX(node) + cellWidth / 2 - gap, centerY(node) + cellHeight / 2 - gap
            )
            if (drawPicture(canvas, node)) return@forEach
            nodePaint.color = node.color
            canvas.drawRoundRect(rect, corner, corner, nodePaint)
            if (node.rank > 0) {
                ringPaint.color = ContextCompat.getColor(context, RANK_COLORS[node.rank.coerceAtMost(RANK_COLORS.size) - 1])
                canvas.drawRoundRect(rect, corner, corner, ringPaint)
            }
            textPaint.color = if (ColorUtils.calculateLuminance(node.color) > 0.3) Color.BLACK else Color.WHITE
            val captionSpace = if (node.caption.isEmpty()) 0f else textPaint.fontSpacing
            textPaint.textSize *= SYMBOL_SCALE
            drawLines(canvas, node.label, rect.centerX(), rect.centerY() - captionSpace / 2)
            textPaint.textSize /= SYMBOL_SCALE
            if (node.caption.isNotEmpty()) drawLines(canvas, node.caption, rect.centerX(), rect.bottom - captionSpace * 0.6f)
        }
        canvas.restore()
    }

    /** The base fills the area of the node, the icon has the same scale */
    private fun drawPicture(canvas: Canvas, node: MapNode): Boolean {
        val pictures = listOf(node.baseUrl, node.iconUrl).filter { it.isNotEmpty() }.map { icons[it] ?: return false }
        val scale = rect.width() / BASE_SIZE
        pictures.forEach {
            val halfWidth = it.intrinsicWidth * scale / 2
            val halfHeight = it.intrinsicHeight * scale / 2
            it.setBounds(
                (rect.centerX() - halfWidth).toInt(), (rect.centerY() - halfHeight).toInt(),
                (rect.centerX() + halfWidth).toInt(), (rect.centerY() + halfHeight).toInt()
            )
            it.draw(canvas)
        }
        return pictures.isNotEmpty()
    }

    /** Line between two square nodes in the same row or column, with the head in front of the second one */
    private fun drawArrow(canvas: Canvas, from: MapNode, to: MapNode, @ColorRes color: Int) {
        val x = centerX(to)
        val y = centerY(to)
        val directionX = sign(x - centerX(from))
        val directionY = sign(y - centerY(from))
        val endX = x - directionX * (cellWidth / 2 - gap)
        val endY = y - directionY * (cellHeight / 2 - gap)
        val head = gap * 1.6f
        linkPaint.color = ContextCompat.getColor(context, color)
        canvas.drawLine(centerX(from), centerY(from), endX - directionX * head, endY - directionY * head, linkPaint)
        arrow.rewind()
        arrow.moveTo(endX, endY)
        arrow.lineTo(endX - directionX * head - directionY * head, endY - directionY * head + directionX * head)
        arrow.lineTo(endX - directionX * head + directionY * head, endY - directionY * head - directionX * head)
        arrow.close()
        canvas.drawPath(arrow, linkPaint)
    }

    private fun drawLines(canvas: Canvas, text: String, centerX: Float, centerY: Float) {
        val lines = text.split("\n")
        var y = centerY - lines.size * textPaint.fontSpacing / 2 - textPaint.fontMetrics.top
        lines.forEach {
            canvas.drawText(it, centerX, y, textPaint)
            y += textPaint.fontSpacing
        }
    }

    private fun drawRound(canvas: Canvas, node: MapNode) {
        val x = centerX(node)
        val y = centerY(node)
        val icon = icons[node.iconUrl]
        val alpha = when (node.state) {
            NodeState.LOCKED -> 70
            NodeState.OPEN -> 150
            else -> 255
        }
        // Hides the links behind transparent nodes
        nodePaint.color = backgroundColor
        drawShape(canvas, x, y, radius, nodePaint)
        if (icon != null) {
            icon.alpha = alpha
            icon.setBounds((x - radius).toInt(), (y - radius).toInt(), (x + radius).toInt(), (y + radius).toInt())
            icon.draw(canvas)
        } else {
            nodePaint.color = node.color
            nodePaint.alpha = alpha
            drawShape(canvas, x, y, radius, nodePaint)
            textPaint.color = if (ColorUtils.calculateLuminance(node.color) > 0.3) Color.BLACK else Color.WHITE
            drawLines(canvas, node.label, x, y)
        }
        val ring = when (node.state) {
            NodeState.DONE -> R.color.green_350
            NodeState.IN_PROGRESS -> R.color.yellow_700
            else -> null
        }
        if (ring != null) {
            ringPaint.color = ContextCompat.getColor(context, ring)
            drawShape(canvas, x, y, radius + ringPaint.strokeWidth / 2, ringPaint)
        }
        if (node.caption.isEmpty()) return
        val captionY = y + radius
        val halfWidth = textPaint.measureText(node.caption) / 2 + gap * 2
        rect.set(x - halfWidth, captionY - textPaint.fontSpacing / 2, x + halfWidth, captionY + textPaint.fontSpacing / 2)
        nodePaint.color = ring?.let { ContextCompat.getColor(context, it) } ?: Color.BLACK
        canvas.drawRoundRect(rect, corner, corner, nodePaint)
        textPaint.color = if (ring == null) Color.WHITE else Color.BLACK
        drawLines(canvas, node.caption, x, captionY)
    }

    private fun drawShape(canvas: Canvas, x: Float, y: Float, radius: Float, paint: Paint) {
        if (map?.isHexagon != true) {
            canvas.drawCircle(x, y, radius, paint)
            return
        }
        hexagon.rewind()
        for (i in 0 until 6) {
            // A corner at the top like the icons
            val angle = Math.PI / 3 * i - Math.PI / 2
            val pointX = x + radius * cos(angle).toFloat()
            val pointY = y + radius * sin(angle).toFloat()
            if (i == 0) hexagon.moveTo(pointX, pointY) else hexagon.lineTo(pointX, pointY)
        }
        hexagon.close()
        canvas.drawPath(hexagon, paint)
    }

    /** The label stays when the icon can't be loaded */
    private fun loadIcons() {
        map?.nodes.orEmpty().flatMap { listOf(it.iconUrl, it.baseUrl) }.distinct().filter { it.isNotEmpty() && it !in icons }.forEach { url ->
            Glide.with(this).load(url).into(object : CustomTarget<Drawable>() {
                override fun onResourceReady(resource: Drawable, transition: Transition<in Drawable>?) {
                    icons[url] = resource
                    invalidate()
                }

                override fun onLoadCleared(placeholder: Drawable?) {
                    icons.remove(url)
                }
            })
        }
    }

    /** Show the whole width if possible, but keep the text readable */
    private fun resetPosition() {
        val first = nodeById[focusId] ?: map?.nodes?.firstOrNull()
        if (first == null || width == 0) return
        scroller.forceFinished(true)
        // Wide maps show the whole height
        zoom = (if (map?.isHexagon == true) height / contentHeight else width / contentWidth).coerceIn(MIN_START_ZOOM, 1f)
        centerX = centerX(first)
        centerY = centerY(first)
        place()
    }

    private fun moveTo(x: Float, y: Float) {
        offsetX = clamp(x, width - contentWidth * zoom)
        offsetY = clamp(y, height - contentHeight * zoom)
        centerX = (width / 2 - offsetX) / zoom
        centerY = (height / 2 - offsetY) / zoom
        touchHelper.invalidateRoot()
        postInvalidateOnAnimation()
    }

    /** Shows the center, or the closest possible point */
    private fun place() {
        offsetX = clamp(width / 2 - centerX * zoom, width - contentWidth * zoom)
        offsetY = clamp(height / 2 - centerY * zoom, height - contentHeight * zoom)
        touchHelper.invalidateRoot()
        postInvalidateOnAnimation()
    }

    /** Centre content that is smaller than the view */
    private fun clamp(offset: Float, space: Float) = if (space >= 0) space / 2 else offset.coerceIn(space, 0f)

    private val MapNode.isReached get() = state == NodeState.DONE || state == NodeState.IN_PROGRESS

    private fun centerX(node: MapNode) = (node.x - minX + 0.5f) * cellWidth

    private fun centerY(node: MapNode) = (node.y - minY + 0.5f) * cellHeight

    /** Sets rect to the area of the node on screen */
    private fun setRect(node: MapNode) {
        val x = offsetX + centerX(node) * zoom
        val y = offsetY + centerY(node) * zoom
        rect.set(x - cellWidth * zoom / 2, y - cellHeight * zoom / 2, x + cellWidth * zoom / 2, y + cellHeight * zoom / 2)
    }

    private fun isOnScreen(node: MapNode): Boolean {
        setRect(node)
        return rect.intersects(0f, 0f, width.toFloat(), height.toFloat())
    }

    private fun nodeAt(x: Float, y: Float): MapNode? = map?.nodes?.find {
        setRect(it)
        rect.contains(x, y)
    }

    private fun dp(value: Int) = value * resources.displayMetrics.density

    private companion object {
        const val MIN_ZOOM = 0.2f
        const val MIN_START_ZOOM = 0.7f
        const val MAX_ZOOM = 2f
        /** Width of the base pictures in pixels */
        const val BASE_SIZE = 200f
        const val SYMBOL_SCALE = 1.9f
        val RANK_COLORS = listOf(R.color.Graphite, R.color.Maya, R.color.yellow_700)
    }
}
