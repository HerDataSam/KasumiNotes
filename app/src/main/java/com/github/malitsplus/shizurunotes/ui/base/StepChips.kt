package com.github.malitsplus.shizurunotes.ui.base

import android.content.Context
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.widget.TextView
import androidx.appcompat.widget.TooltipCompat
import androidx.core.view.isVisible
import com.bumptech.glide.Glide
import com.bumptech.glide.request.target.CustomTarget
import com.bumptech.glide.request.transition.Transition
import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.data.Stepper
import com.github.malitsplus.shizurunotes.databinding.ItemPictureBinding
import com.github.malitsplus.shizurunotes.databinding.ItemStepperBinding
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup

/***
 * One row of chips to choose from a few steps. Use [LevelPicker] for many levels
 */
class StepChips @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ChipGroup(context, attrs) {

    init {
        isSingleSelection = true
        isSelectionRequired = true
        chipSpacingVertical = 0
        // The owner keeps the selected step
        isSaveFromParentEnabled = false
    }

    fun setSteps(labels: List<String>, selected: Int, onSelect: (Int) -> Unit) {
        // Keep the chips when only the selection changes, otherwise a touched chip would be replaced
        if (childCount != labels.size) {
            removeAllViews()
            repeat(labels.size) {
                addView(LayoutInflater.from(context).inflate(R.layout.view_step_chip, this, false).apply { id = View.generateViewId() })
            }
        }
        labels.forEachIndexed { index, label ->
            (getChildAt(index) as Chip).apply {
                text = label
                isChecked = index == selected
                setOnClickListener { onSelect(index) }
            }
        }
    }
}

fun ItemStepperBinding.bind(stepper: Stepper) {
    fun update() {
        stepperValue.text = stepper.value(stepper.selected)
        stepperValue.isVisible = stepperValue.text.isNotEmpty()
        stepperDetail.text = stepper.detail(stepper.selected)
        stepperDetail.isVisible = stepperDetail.text.isNotEmpty()
        val pictures = stepper.pictures(stepper.selected)
        stepperPictures.isVisible = pictures.isNotEmpty()
        stepperPictures.removeAllViews()
        pictures.forEach { picture ->
            with(ItemPictureBinding.inflate(LayoutInflater.from(root.context), stepperPictures, true)) {
                Glide.with(pictureImage).load(picture.url).placeholder(R.drawable.mic_chara_icon_place_holder)
                    .error(R.drawable.mic_chara_icon_error).into(pictureImage)
                pictureCaption.text = picture.caption
                root.contentDescription = picture.name + " " + picture.caption
                TooltipCompat.setTooltipText(root, picture.name)
            }
        }
    }
    if (stepper.iconUrl.isNotEmpty()) stepperValue.loadStartIcon(stepper.iconUrl, 28)
    stepperTitle.text = stepper.title
    stepperTitle.isVisible = stepper.title.isNotEmpty()
    stepperChips.isVisible = stepper.labels.size > 1
    stepperChips.setSteps(stepper.labels, stepper.selected) {
        stepper.selected = it
        update()
    }
    update()
}

/** Shows the picture in front of the text. The text stays as it is when it can't be loaded */
fun TextView.loadStartIcon(url: String, sizeDp: Int, onLoaded: () -> Unit = {}) {
    val size = (sizeDp * resources.displayMetrics.density).toInt()
    Glide.with(this).load(url).into(object : CustomTarget<Drawable>(size, size) {
        override fun onResourceReady(resource: Drawable, transition: Transition<in Drawable>?) {
            val scale = size.toFloat() / maxOf(resource.intrinsicWidth, resource.intrinsicHeight, 1)
            resource.setBounds(0, 0, (resource.intrinsicWidth * scale).toInt(), (resource.intrinsicHeight * scale).toInt())
            setCompoundDrawablesRelative(resource, null, null, null)
            compoundDrawablePadding = size / 4
            onLoaded()
        }

        override fun onLoadCleared(placeholder: Drawable?) = setCompoundDrawablesRelative(null, null, null, null)
    })
}
