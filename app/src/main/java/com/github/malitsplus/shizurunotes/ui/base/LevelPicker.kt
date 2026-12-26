package com.github.malitsplus.shizurunotes.ui.base

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.LinearLayout
import com.github.malitsplus.shizurunotes.databinding.ViewLevelPickerBinding

/***
 * Chooses from many levels with a slider, -/+ buttons (long press repeats) or a typed number. Use [StepChips] for a few steps
 */
class LevelPicker @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : LinearLayout(context, attrs) {

    private val binding = ViewLevelPickerBinding.inflate(LayoutInflater.from(context), this)
    private var min = 0
    private var max = 1
    private var onLevelChange: (Int) -> Unit = {}

    var level = 0
        private set

    init {
        orientation = VERTICAL
        with(binding) {
            pickerSlider.addOnChangeListener { _, value, fromUser -> if (fromUser) change(value.toInt()) }
            pickerMax.setOnClickListener { change(max) }
            setStep(pickerMinus, -1)
            setStep(pickerPlus, 1)
            pickerNumber.setOnEditorActionListener { view, action, _ ->
                if (action == EditorInfo.IME_ACTION_DONE) {
                    view.clearFocus()
                    context.getSystemService(InputMethodManager::class.java).hideSoftInputFromWindow(view.windowToken, 0)
                }
                false
            }
            pickerNumber.setOnFocusChangeListener { _, hasFocus ->
                if (!hasFocus) change(pickerNumber.text.toString().toIntOrNull() ?: level)
            }
        }
    }

    fun setLevels(min: Int, max: Int, level: Int, onLevelChange: (Int) -> Unit) {
        this.min = min
        this.max = maxOf(max, min + 1)
        this.onLevelChange = {}
        with(binding.pickerSlider) {
            // The value has to be inside the range at any time
            valueFrom = minOf(valueFrom, min.toFloat())
            valueTo = maxOf(valueTo, this@LevelPicker.max.toFloat())
            value = level.coerceIn(min, this@LevelPicker.max).toFloat()
            valueFrom = min.toFloat()
            valueTo = this@LevelPicker.max.toFloat()
        }
        change(level)
        this.onLevelChange = onLevelChange
    }

    private fun change(newLevel: Int) {
        level = newLevel.coerceIn(min, max)
        with(binding) {
            pickerSlider.value = level.toFloat()
            if (pickerNumber.text.toString() != level.toString()) pickerNumber.setText(level.toString())
            pickerMinus.isEnabled = level > min
            pickerPlus.isEnabled = level < max
        }
        onLevelChange(level)
    }

    private fun setStep(button: View, step: Int) {
        val repeat = object : Runnable {
            override fun run() {
                if (!button.isPressed || !button.isEnabled) return
                change(level + step)
                button.postDelayed(this, REPEAT_MS)
            }
        }
        button.setOnClickListener { change(level + step) }
        button.setOnLongClickListener { button.post(repeat) }
    }

    private companion object {
        const val REPEAT_MS = 60L
    }
}
