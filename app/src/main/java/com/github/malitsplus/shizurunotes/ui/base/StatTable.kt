package com.github.malitsplus.shizurunotes.ui.base

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.GridLayout
import androidx.core.view.isVisible
import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.databinding.ItemStatCellBinding

/***
 * @param iconUrl used when iconRes is 0
 * @param max shown in small text next to the value, empty = none
 */
class StatRow(val name: String, val value: String, val max: String = "", val iconUrl: String? = null, val iconRes: Int = 0)

/***
 * Effects in two columns, with an icon, the name and the value
 */
class StatTable @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : GridLayout(context, attrs) {

    init {
        columnCount = 2
    }

    fun setRows(rows: List<StatRow>) {
        removeAllViews()
        rows.forEach { row ->
            with(ItemStatCellBinding.inflate(LayoutInflater.from(context), this, false)) {
                statName.text = row.name
                statValue.text = row.value
                statMax.text = row.max
                statMax.isVisible = row.max.isNotEmpty()
                if (row.iconRes != 0) statIcon.setImageResource(row.iconRes)
                else loadImage(statIcon, row.iconUrl, R.drawable.mic_chara_icon_place_holder, R.drawable.mic_chara_icon_error)
                addView(root, LayoutParams(spec(UNDEFINED), spec(UNDEFINED, 1f)).apply { width = 0 })
            }
        }
    }
}
