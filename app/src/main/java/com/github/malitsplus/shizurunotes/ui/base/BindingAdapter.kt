package com.github.malitsplus.shizurunotes.ui.base

import com.github.malitsplus.shizurunotes.data.Format
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.graphics.ColorUtils
import androidx.core.graphics.toColorInt
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import com.github.malitsplus.shizurunotes.data.ScheduleState
import androidx.databinding.BindingAdapter
import com.allen.library.SuperTextView
import com.bumptech.glide.Glide
import com.bumptech.glide.RequestBuilder
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.HttpException
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.Target
import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.common.ResourceManager
import com.github.malitsplus.shizurunotes.common.TextImage
import com.github.malitsplus.shizurunotes.data.Chara
import com.github.malitsplus.shizurunotes.data.ExEquipment
import com.github.malitsplus.shizurunotes.data.Skill
import com.github.malitsplus.shizurunotes.data.SrtPanel
import com.google.android.material.card.MaterialCardView

@BindingAdapter(value = ["imageUrl", "placeHolder", "errorHolder"], requireAll = false)
fun loadImage(view: ImageView, imageUrl: String?, placeHolder: Int?, errorHolder: Int?) {
    when {
        !imageUrl.isNullOrEmpty() && placeHolder != null && errorHolder != null ->
            Glide.with(view.context)
                .load(imageUrl)
                .placeholder(placeHolder)
                .error(errorHolder)
                .transition(DrawableTransitionOptions.withCrossFade())
                .into(view)

        !imageUrl.isNullOrEmpty() && placeHolder != null ->
            Glide.with(view.context)
                .load(imageUrl)
                .placeholder(placeHolder)
                .transition(DrawableTransitionOptions.withCrossFade())
                .into(view)

        !imageUrl.isNullOrEmpty() && errorHolder != null ->
            Glide.with(view.context)
                .load(imageUrl)
                .error(errorHolder)
                .transition(DrawableTransitionOptions.withCrossFade())
                .into(view)

        !imageUrl.isNullOrEmpty() ->
            Glide.with(view.context)
                .load(imageUrl)
                .transition(DrawableTransitionOptions.withCrossFade())
                .into(view)
    }
}

/*** Loads the first image that exists */
@BindingAdapter("imageUrls")
fun loadFirstImage(view: ImageView, urls: List<String>?) {
    val glide = Glide.with(view.context)
    TextImage.withoutMissing(urls.orEmpty())
        .foldRight(null as RequestBuilder<Drawable>?) { url, next ->
            glide.load(url)
                .listener(MissingImageListener(url))
                .error(next)
                .transition(DrawableTransitionOptions.withCrossFade())
        }
        ?.into(view)
        ?: glide.clear(view)
}

// Remembers only 404, so that a lost connection does not hide an image until the next start
private class MissingImageListener(private val url: String) : RequestListener<Drawable> {
    override fun onLoadFailed(
        e: GlideException?, model: Any?, target: Target<Drawable>, isFirstResource: Boolean
    ): Boolean {
        if (e?.rootCauses?.any { it is HttpException && it.statusCode == 404 } == true) TextImage.markMissing(url)
        return false
    }

    override fun onResourceReady(
        resource: Drawable, model: Any, target: Target<Drawable>?, dataSource: DataSource, isFirstResource: Boolean
    ) = false
}

@BindingAdapter("src")
fun loadSrc(view: ImageView, src: Int) {
    view.setImageResource(src)
}

@BindingAdapter("sRightText")
fun setRightString(view: SuperTextView, src: String) {
    view.setRightString(Format.grouped(src))
}

@BindingAdapter("sLeftText")
fun setLeftString(view: SuperTextView, src: String) {
    view.setLeftString(src)
}

@BindingAdapter("checkSummonSkill")
fun setVisibility(view: View, skill: Skill?) {
    view.visibility = if (skill != null && skill.enemyMinionList.isNotEmpty()) {
        View.VISIBLE
    } else {
        View.GONE
    }
}

@BindingAdapter("itemStatus")
fun setItemStatus(v: ImageView, style: String) {
    when (style) {
        "gray" -> setGray(v)
        "original" -> setOriginal(v)
    }
}

private fun setGray(v: ImageView) {
    val matrix = ColorMatrix()
    matrix.setSaturation(0f)
    v.colorFilter = ColorMatrixColorFilter(matrix)
    v.imageAlpha = 216
}

private fun setOriginal(v: ImageView) {
    v.colorFilter = null
    v.imageAlpha = 255
}

@BindingAdapter("comparisonColor")
fun setComparisonColor(v: TextView, value: Double) {
    when {
        value > 0 -> v.setTextColor(ResourceManager.get().getColor(R.color.green_350))
        value < 0 -> v.setTextColor(ResourceManager.get().getColor(R.color.red_500))
        else -> v.setTextColor(ResourceManager.get().getColor(R.color.textPrimary))
    }
}

@BindingAdapter("sRightComparisonColor")
fun setSComparisonColor(v: SuperTextView, value: Double) {
    when {
        value > 0 -> v.setRightTextColor(ResourceManager.get().getColor(R.color.green_350))
        value < 0 -> v.setRightTextColor(ResourceManager.get().getColor(R.color.red_500))
        else -> v.setRightTextColor(ResourceManager.get().getColor(R.color.textPrimary))
    }
}

@BindingAdapter("backgroundColorTint")
fun setBackgroundColorTint(v: MaterialCardView, value: Int) {
    v.backgroundTintList = ResourceManager.get().getColorStateList(value)
}

/** Text with each ★ as the star of the character rarity */
@BindingAdapter("starText")
fun setStarText(v: TextView, text: CharSequence?) {
    v.text = withStars(text ?: "", R.dimen.star_inline_small)
}

@BindingAdapter("scheduleState")
fun setScheduleState(v: TextView, state: ScheduleState?) {
    v.isVisible = state != null
    if (state == null) return
    v.setText(state.label)
    v.setBackgroundResource(R.drawable.shape_item_hint_text_background)
    v.backgroundTintList = ContextCompat.getColorStateList(v.context, state.color)
    val isColored = state == ScheduleState.ONGOING || state == ScheduleState.UPCOMING
    v.setTextColor(ContextCompat.getColor(v.context, if (isColored) R.color.black_800 else R.color.textPrimary))
}

@BindingAdapter("chara", "targetNumber")
fun setCharaTarget(v: TextView, chara: Chara, target: Int) {
    val targetValue = chara.targetRankList[target]

    v.text = I18N.getString(R.string.rank_d_equipment_two_line, targetValue / 100, targetValue % 100)
    if (targetValue == 100) {
        v.text = I18N.getString(R.string.my_chara_no_target)
    }
    if (targetValue == chara.targetSetting.rank * 100 + chara.targetSetting.equipmentNumber) {
        v.setBackgroundResource(R.drawable.shape_text_tag_background_variant)
    } else {
        v.setBackgroundResource(0)
    }
}

@BindingAdapter("setLocked")
fun setTargetLocked(v: ConstraintLayout, isLocked: Boolean) {
    if (isLocked) {
        v.setBackgroundColor(ResourceManager.get().getColor(R.color.colorCustom))
    } else {
        v.setBackgroundColor(0x00000000)
    }
}

@BindingAdapter("setLocked")
fun setTargetLocked(v: ImageView, isLocked: Boolean) {
    if (isLocked) {
        v.setBackgroundResource(R.drawable.mic_lock)
    } else {
        v.setBackgroundResource(R.drawable.mic_lock_open)
    }
}

@BindingAdapter("srtType")
fun setSrtTypeTag(v: TextView, value: SrtPanel.SrtType) {
    v.text = I18N.getString(R.string.space_modifier, value.description())
    v.setBackgroundResource(value.backgroundColor())
}

@BindingAdapter("srtStringButton")
fun setSrtStringButton(v: Button, value: Boolean) {
    if (value) {
        v.setBackgroundResource(R.drawable.shape_text_tag_background_variant)
    } else {
        v.setBackgroundResource(0)
    }
}

@BindingAdapter("onLongClick")
fun setLongClickFunction(v: View, func: () -> Unit) {
    v.setOnLongClickListener {
        func()
        return@setOnLongClickListener true
    }
}

private val EX_RARITY_COLORS = listOf("#A9714B", "#9AA5B1", "#D4A62A", "#C15BB5", "#E0475B")

/***
 * Border and placeholder of EX equipment. Shows the category and rarity until the icon is loaded or when it is missing
 */
@BindingAdapter("exEquipment")
fun setExEquipment(v: TextView, equipment: ExEquipment?) {
    val density = v.resources.displayMetrics.density
    val categoryColor = equipment?.categoryColor?.takeIf { it.matches(Regex("#[0-9A-Fa-f]{6}")) }?.toColorInt() ?: Color.GRAY
    v.background = GradientDrawable().apply {
        cornerRadius = 6 * density
        setColor(ColorUtils.setAlphaComponent(categoryColor, if (equipment == null) 0x18 else 0x50))
        if (equipment == null)
            setStroke(density.toInt(), Color.GRAY, 4 * density, 3 * density)
        else
            setStroke((2 * density).toInt(), EX_RARITY_COLORS[equipment.rarity.coerceIn(1, 5) - 1].toColorInt())
    }
    v.text = equipment?.let { withStars("${it.categoryName}\n★${it.rarity}", R.dimen.star_inline_small) } ?: "+"
    v.contentDescription = equipment?.let { "${it.name} ★${it.rarity}" } ?: I18N.getString(R.string.ex_equipment_none)
}

/*@BindingAdapter("starStatus")
fun setStarStatus(v:ImageView, style: String) {
    when (style) {
        "filled" -> setFilled(v)
        "blank" -> setBlank(v)
    }
}*/

@BindingAdapter("chipTexts")
fun setChipTexts(group: ChipGroup, texts: List<String>?) {
    group.removeAllViews()
    texts?.forEach { group.addView(Chip(group.context).apply { text = it; isClickable = false }) }
}
