package com.github.malitsplus.shizurunotes.ui.menu

import androidx.annotation.DrawableRes
import androidx.annotation.IdRes
import androidx.annotation.StringRes
import com.github.malitsplus.shizurunotes.ui.base.OnItemActionListener

data class MenuEntry(
    @StringRes val title: Int,
    @DrawableRes val icon: Int,
    @IdRes val navAction: Int,
    val enabled: Boolean = true,
    val badge: String? = null
)

interface OnMenuEntryClickListener : OnItemActionListener {
    fun onMenuEntryClicked(entry: MenuEntry)
}
