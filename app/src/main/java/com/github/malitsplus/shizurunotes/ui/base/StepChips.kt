package com.github.malitsplus.shizurunotes.ui.base

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.core.view.isVisible
import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.data.Stepper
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
        stepperDetail.text = stepper.detail(stepper.selected)
        stepperDetail.isVisible = stepperDetail.text.isNotEmpty()
    }
    stepperTitle.text = stepper.title
    stepperTitle.isVisible = stepper.title.isNotEmpty()
    stepperChips.isVisible = stepper.labels.size > 1
    stepperChips.setSteps(stepper.labels, stepper.selected) {
        stepper.selected = it
        update()
    }
    update()
}
