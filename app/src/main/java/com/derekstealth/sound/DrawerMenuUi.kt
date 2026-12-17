package com.derekstealth.sound

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView

object DrawerMenuUi {
    fun build(
        context: Context,
        onClose: () -> Unit,
        onAction: (String) -> Unit
    ): LinearLayout {
        val root = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#050505"))
            setPadding(36, 48, 36, 36)
            elevation = 35f
            visibility = View.GONE
        }

        val header = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val logo = ImageView(context).apply {
            setImageResource(R.drawable.ic_stealth_logo)
            layoutParams = LinearLayout.LayoutParams(72, 72)
        }
        val title = TextView(context).apply {
            text = "STEALTH SOUND"
            setTextColor(Color.WHITE)
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
            layoutParams = LinearLayout.LayoutParams(0, -2, 1f).apply { marginStart = 24 }
        }
        val closeBtn = TextView(context).apply {
            text = "✕"
            setTextColor(Color.WHITE)
            textSize = 18f
            gravity = Gravity.CENTER
            background = cardBg("#141414", "#2A2A2A")
            layoutParams = LinearLayout.LayoutParams(92, 92)
            setOnClickListener { hideAnimated(root, onClose) }
        }
        header.addView(logo)
        header.addView(title)
        header.addView(closeBtn)
        root.addView(header)

        val grid = GridLayout(context).apply {
            columnCount = 3
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { topMargin = 48 }
        }

        val items = listOf(
            Triple("search", "search", "Онлайн поиск"),
            Triple("local", "music", "Моя музыка"),
            Triple("downloads", "download", "Загрузки"),
            Triple("eq", "eq", "Эквалайзер"),
            Triple("bass", "bass", "Усилитель баса"),
            Triple("sleep", "sleep", "Таймер сна"),
            Triple("drive", "drive", "За рулём"),
            Triple("rescan", "rescan", "Обновить"),
            Triple("feedback", "feedback", "Отзывы")
        )

        items.forEachIndexed { index, (key, iconName, label) ->
            val isFirst = index == 0
            val tile = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                background = cardBg("#111111", if (isFirst) "#666666" else "#222222")
                setPadding(12, 34, 12, 34)
                layoutParams = GridLayout.LayoutParams().apply {
                    width = 0
                    height = GridLayout.LayoutParams.WRAP_CONTENT
                    columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                    setMargins(10, 10, 10, 10)
                }
                setOnClickListener {
                    hideAnimated(root, onClose)
                    onAction(key)
                }
            }
            val iv = ImageView(context).apply {
                setImageDrawable(StealthIcons.get(context, iconName, 22, Color.WHITE))
                layoutParams = LinearLayout.LayoutParams(64, 64).apply { bottomMargin = 14 }
            }
            val tv = TextView(context).apply {
                text = label
                gravity = Gravity.CENTER
                textSize = 12f
                setTextColor(Color.WHITE)
            }
            tile.addView(iv)
            tile.addView(tv)
            grid.addView(tile)
        }

        root.addView(grid)
        return root
    }

    fun showAnimated(view: View) {
        view.alpha = 0f
        view.translationY = -40f
        view.visibility = View.VISIBLE
        view.animate().alpha(1f).translationY(0f).setDuration(220).start()
    }

    fun hideAnimated(view: View, onEnd: () -> Unit = {}) {
        view.animate().alpha(0f).translationY(-30f).setDuration(180).withEndAction {
            view.visibility = View.GONE
            onEnd()
        }.start()
    }

    fun cardBg(fillHex: String, strokeHex: String): GradientDrawable {
        return GradientDrawable().apply {
            setColor(Color.parseColor(fillHex))
            setStroke(2, Color.parseColor(strokeHex))
            cornerRadius = 24f
        }
    }
}
