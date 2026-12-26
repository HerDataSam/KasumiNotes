package com.github.malitsplus.shizurunotes.ui.base

import android.animation.ValueAnimator
import android.graphics.drawable.GradientDrawable
import android.view.View
import androidx.core.animation.doOnEnd
import androidx.core.view.doOnLayout
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.github.malitsplus.shizurunotes.R
import com.google.android.material.color.MaterialColors

/** Argument with the id of the item a list was opened for, for example a pickup on My Page */
const val FOCUS_ID = "focusId"

private const val FOCUS_OFFSET = 0.08f

/** After the screen has slid in */
private const val FLASH_DELAY = 400L
private const val FLASH_DURATION = 500L
private const val FLASH_ALPHA = 110

/** 0 = none. The id is only returned once, so nothing flashes again after a rotation or coming back */
fun Fragment.takeFocusId(): Int {
    val id = arguments?.getInt(FOCUS_ID) ?: 0
    arguments?.remove(FOCUS_ID)
    return id
}

/** Shows the item near the top and highlights it with two soft pulses */
fun RecyclerView.focusItem(position: Int) = doOnLayout {
    // A scroll requested during the layout is lost
    post { (layoutManager as? LinearLayoutManager)?.scrollToPositionWithOffset(position, (height * FOCUS_OFFSET).toInt()) }
    postDelayed({ findViewHolderForAdapterPosition(position)?.itemView?.flash() }, FLASH_DELAY)
}

private fun View.flash() {
    val highlight = GradientDrawable().apply {
        setColor(MaterialColors.getColor(this@flash, androidx.appcompat.R.attr.colorPrimary))
        cornerRadius = resources.getDimension(R.dimen.focus_corner)
        setBounds(0, 0, width, height)
        alpha = 0
    }
    overlay.add(highlight)
    ValueAnimator.ofInt(0, FLASH_ALPHA, 0).apply {
        duration = FLASH_DURATION
        repeatCount = 1
        addUpdateListener { highlight.alpha = it.animatedValue as Int }
        doOnEnd { overlay.remove(highlight) }
        start()
    }
}
