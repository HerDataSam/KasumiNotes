package com.github.malitsplus.shizurunotes.ui.base

import android.graphics.drawable.Drawable
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.ImageSpan
import android.text.style.LeadingMarginSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.Space
import androidx.annotation.DimenRes
import androidx.appcompat.content.res.AppCompatResources
import androidx.appcompat.view.ContextThemeWrapper
import androidx.appcompat.widget.TooltipCompat
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import com.bumptech.glide.Glide
import com.bumptech.glide.request.target.DrawableImageViewTarget
import com.bumptech.glide.request.transition.Transition
import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.utils.Utils
import com.github.malitsplus.shizurunotes.common.I18N
import com.github.malitsplus.shizurunotes.data.ContentLink
import com.github.malitsplus.shizurunotes.data.Enemy
import com.github.malitsplus.shizurunotes.data.EnemyWave
import com.github.malitsplus.shizurunotes.data.Picture
import com.github.malitsplus.shizurunotes.data.PictureGrid
import com.github.malitsplus.shizurunotes.data.PointReward
import com.github.malitsplus.shizurunotes.data.Relic
import com.github.malitsplus.shizurunotes.data.RewardTotal
import com.github.malitsplus.shizurunotes.data.roundNumber
import com.github.malitsplus.shizurunotes.data.shortNumber
import com.github.malitsplus.shizurunotes.databinding.ItemEnemyRowBinding
import com.github.malitsplus.shizurunotes.databinding.ItemEnemyWaveBinding
import com.github.malitsplus.shizurunotes.databinding.ItemPictureBinding
import com.github.malitsplus.shizurunotes.databinding.ItemPictureGridBinding
import com.github.malitsplus.shizurunotes.databinding.ItemPointRewardBinding
import com.github.malitsplus.shizurunotes.databinding.ItemRelicBinding
import com.github.malitsplus.shizurunotes.databinding.ItemRewardTotalBinding
import com.github.malitsplus.shizurunotes.db.UnitBasic
import com.google.android.material.dialog.MaterialAlertDialogBuilder

private const val PICTURES_PER_ROW = 6
private const val COLLAPSED_ROWS = 2
private const val GRID_COLUMNS = 5
private val RELIC_FRAMES = listOf(R.drawable.shape_relic_1, R.drawable.shape_relic_2, R.drawable.shape_relic_3)

/** The name is shown after a long press */
fun ViewGroup.addPicture(picture: Picture): ItemPictureBinding =
    ItemPictureBinding.inflate(LayoutInflater.from(context), this, true).apply {
        Glide.with(pictureImage).load(picture.url).placeholder(R.drawable.mic_chara_icon_place_holder)
            .error(R.drawable.mic_chara_icon_error).into(pictureImage)
        pictureCaption.text = picture.caption
        pictureCaption.isVisible = picture.caption.isNotEmpty()
        root.contentDescription = picture.name + " " + picture.caption
        if (picture.isMarked) root.setBackgroundResource(R.drawable.shape_text_border)
        TooltipCompat.setTooltipText(root, picture.name)
    }

private fun LinearLayout.addPictureRows(rows: List<List<Picture>>, columns: Int = PICTURES_PER_ROW, onClick: ((ContentLink) -> Unit)? = null) = rows.forEach { pictures ->
    val row = LinearLayout(context)
    pictures.forEach { picture ->
        val view = row.addPicture(picture).root
        view.layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        picture.link?.let { link -> view.setOnClickListener { onClick?.invoke(link) } }
    }
    // Same width in every row
    if (pictures.size < columns) row.addView(Space(context), LinearLayout.LayoutParams(0, 0, (columns - pictures.size).toFloat()))
    addView(row, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
        topMargin = resources.getDimensionPixelSize(R.dimen.picture_row_margin)
    })
}

fun ItemPictureGridBinding.bind(grid: PictureGrid, onClick: (ContentLink) -> Unit) {
    pictureGridTitle.text = grid.title
    pictureGridTitle.isVisible = grid.title.isNotEmpty()
    pictureGridArrow.isVisible = grid.link != null
    setScheduleState(pictureGridState, grid.state)
    pictureGridNote.text = grid.note
    pictureGridImage.isVisible = grid.imageRes != 0
    pictureGridImage.setImageResource(grid.imageRes)
    pictureGridRows.removeAllViews()
    pictureGridRows.addPictureRows(grid.pictures.chunked(GRID_COLUMNS), GRID_COLUMNS, onClick)
    root.setOnClickListener(grid.link?.let { link -> View.OnClickListener { onClick(link) } })
    root.isClickable = grid.link != null
}

/** The name is shown as long as there is no picture */
fun ItemRelicBinding.bind(relic: Relic) {
    // The picture has its own frame, name and stars
    fun showFrame(isVisible: Boolean) = listOf(relicName, relicStars).forEach { it.isVisible = isVisible }
    showFrame(true)
    relicFrame.setBackgroundResource(RELIC_FRAMES[(relic.rarity - 1).coerceIn(RELIC_FRAMES.indices)])
    relicName.text = relic.name
    relicStars.text = withStars(relic.stars, R.dimen.star_inline_small)
    relicBadge.text = relic.badge
    relicBadge.isVisible = relic.markId != 0
    Glide.with(relicImage).load(relic.iconUrl).into(object : DrawableImageViewTarget(relicImage) {
        override fun onResourceReady(resource: Drawable, transition: Transition<in Drawable>?) {
            super.onResourceReady(resource, transition)
            relicFrame.background = null
            showFrame(false)
        }
    })
    root.contentDescription = listOf(relic.name, relic.stars, relic.badge).joinToString(" ")
}

fun ItemPointRewardBinding.bind(reward: PointReward) {
    pointPicture.removeAllViews()
    pointPicture.addPicture(reward.picture)
    pointNumber.text = shortNumber(reward.points)
    root.alpha = if (reward.isReached) 0.4f else 1f
    root.setBackgroundResource(if (reward.isNext) R.drawable.shape_item_hint_text_background else 0)
}

fun ItemRewardTotalBinding.bind(total: RewardTotal) {
    val rows = total.pictures.chunked(PICTURES_PER_ROW)
    rewardTotalNote.text = total.note
    rewardTotalPictures.removeAllViews()
    rewardTotalPictures.addPictureRows(if (total.isExpanded) rows else rows.take(COLLAPSED_ROWS))
    rewardTotalMore.isVisible = rows.size > COLLAPSED_ROWS
    rewardTotalMore.setText(if (total.isExpanded) R.string.reward_total_less else R.string.reward_total_more)
    rewardTotalMore.setCompoundDrawablesRelativeWithIntrinsicBounds(
        0, 0, if (total.isExpanded) R.drawable.mic_expand_less else R.drawable.mic_expand_more, 0
    )
    rewardTotalMore.setOnClickListener {
        total.isExpanded = !total.isExpanded
        bind(total)
    }
    root.setOnClickListener { showSources(total) }
}

private fun ItemRewardTotalBinding.showSources(total: RewardTotal) {
    val context = root.context
    val list = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
    total.sources.forEach { (title, pictures) ->
        val group = LayoutInflater.from(context).inflate(R.layout.item_reward_source, list, false) as LinearLayout
        group.findViewById<android.widget.TextView>(R.id.reward_source_title).text = title
        group.addPictureRows(pictures.chunked(PICTURES_PER_ROW))
        list.addView(group)
    }
    MaterialAlertDialogBuilder(context)
        .setTitle(R.string.reward_total)
        .setView(androidx.core.widget.NestedScrollView(context).apply { addView(list) })
        .setPositiveButton(android.R.string.ok, null)
        .show()
}

/** One row for equal enemies, ×n is the number of separate enemies */
fun ItemEnemyWaveBinding.bind(wave: EnemyWave) {
    enemyWaveTitle.text = wave.title
    enemyWaveTitle.isVisible = wave.title.isNotEmpty()
    enemyWaveRows.removeAllViews()
    wave.waveGroup.enemyList.groupBy { listOf(it.unitId, it.level, it.property.hp, it.property.def, it.property.magicDef) }.values.forEach { same ->
        val enemy = same.first()
        with(ItemEnemyRowBinding.inflate(LayoutInflater.from(root.context), enemyWaveRows, true)) {
            loadImage(enemyRowIcon, enemy.iconUrl, R.drawable.mic_chara_icon_place_holder, R.drawable.mic_chara_icon_error)
            enemyRowLevel.text = I18N.getString(R.string.enemy_level_badge_d, enemy.level)
            enemyRowName.text = withTalents(enemy.name + if (same.size > 1) " ×${same.size}" else "", enemy.weakTalents)
            // The parts have the defence of a boss with parts
            val targets = enemy.children.ifEmpty { listOf(enemy) }
            enemyRowStats.text = enemyStats(
                enemy.property.hp.toLong(), targets.map { it.property.def.toInt() }, targets.map { it.property.magicDef.toInt() }
            )
            val parts = partNames(enemy)
            enemyRowParts.isVisible = parts.isNotEmpty()
            parts.forEach { part ->
                val chip = LayoutInflater.from(root.context).inflate(R.layout.view_enemy_part, enemyRowParts, false) as android.widget.TextView
                enemyRowParts.addView(chip.apply { text = part })
            }
        }
    }
}

/** Number of targets of a boss with several, and the names of the parts that have their own */
private fun partNames(enemy: Enemy) = if (enemy.children.isEmpty()) emptyList() else
    listOf(I18N.getString(R.string.enemy_multi_target_d, enemy.children.size)) + enemy.children.map { it.name }.distinct().filter { it != enemy.name }

fun enemyStats(hp: Long, defences: List<Int>, magicDefences: List<Int>): String =
    I18N.getString(R.string.enemy_stats, roundNumber(hp), range(defences), range(magicDefences))

private fun range(values: List<Int>) = listOf(values.min(), values.max()).distinct().joinToString("~") { roundNumber(it.toLong()) }

/** Shows each ★ as the star of the character rarity, further lines start after the first star */
fun withStars(text: CharSequence, @DimenRes sizeRes: Int = R.dimen.star_inline): CharSequence {
    if ('★' !in text) return text
    val context = Utils.getApp()
    val size = context.resources.getDimensionPixelSize(sizeRes)
    // The fill color of the star comes from the theme
    val icon = AppCompatResources.getDrawable(ContextThemeWrapper(context, R.style.AppTheme), R.drawable.mic_star_filled)?.mutate() ?: return text
    icon.setTint(ContextCompat.getColor(context, R.color.yellow_700))
    icon.setBounds(0, 0, size, size)
    return SpannableStringBuilder(text).apply {
        text.forEachIndexed { index, char ->
            if (char == '★') setSpan(ImageSpan(icon), index, index + 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
        if (text.startsWith("★ ")) setSpan(LeadingMarginSpan.Standard(0, size * 5 / 4), 0, length, Spanned.SPAN_INCLUSIVE_INCLUSIVE)
    }
}

/** Adds the icons of the talents an enemy is weak to */
fun withTalents(name: String, talentIds: List<Int>): CharSequence {
    if (talentIds.isEmpty()) return name
    val context = Utils.getApp()
    val size = context.resources.getDimensionPixelSize(R.dimen.talent_icon_inline)
    return SpannableStringBuilder(name).apply {
        talentIds.forEach { talentId ->
            val icon = AppCompatResources.getDrawable(context, UnitBasic.TALENT_ICONS[talentId]) ?: return@forEach
            icon.setBounds(0, 0, size, size)
            append(" ")
            // Read aloud instead of the icon
            append(I18N.getString(R.string.enemy_weakness_s, UnitBasic.talentName(talentId)), ImageSpan(icon), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
    }
}
