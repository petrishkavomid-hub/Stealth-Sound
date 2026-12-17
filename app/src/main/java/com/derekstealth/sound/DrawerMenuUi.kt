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
            visibility = View.GONE
        }

        // Верхняя панель с логотипом и крестиком закрытия
        val header = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val logo = ImageView(context).apply {
            setImageResource(R.drawable.ic_stealth_logo)
            layoutParams = LinearLayout.LayoutParams(76, 76)
        }
        val title = TextView(context).apply {
            text = "STEALTH SOUND"
            setTextColor(Color.WHITE)
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                marginStart = 24
            }
        }
        val closeBtn = TextView(context).apply {
            text = "✕"
            setTextColor(Color.WHITE)
            textSize = 20f
            gravity = Gravity.CENTER
            background = cardBg("#141414", "#2A2A2A")
            layoutParams = LinearLayout.LayoutParams(96, 96)
            setOnClickListener { onClose() }
        }
        header.addView(logo)
        header.addView(title)
        header.addView(closeBtn)
        root.addView(header)

        // Сетка плиток 3x3 на всю ширину экрана
        val grid = GridLayout(context).apply {
            columnCount = 3
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = 48 }
        }

        val items = listOf(
            "search" to "🔍\nОнлайн поиск",
            "local" to "🎵\nМоя музыка",
            "downloads" to "⬇\nЗагрузки",
            "eq" to "🎚\nЭквалайзер",
            "bass" to "🔊\nУсилитель баса",
            "sleep" to "⏱\nТаймер сна",
            "drive" to "🚗\nЗа рулём",
            "rescan" to "🔄\nОбновить",
            "about" to "⚡\nDerek Stealth"
        )

        items.forEachIndexed { index, (key, label) ->
            val isAccent = index == 0
            val tile = TextView(context).apply {
                text = label
                gravity = Gravity.CENTER
                textSize = 13f
                typeface = if (isAccent) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
                setTextColor(if (isAccent) Color.BLACK else Color.WHITE)
                background = cardBg(if (isAccent) "#FFFFFF" else "#111111", "#262626")
                setPadding(12, 36, 12, 36)
                layoutParams = GridLayout.LayoutParams().apply {
                    width = 0
                    height = GridLayout.LayoutParams.WRAP_CONTENT
                    columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                    setMargins(10, 10, 10, 10)
                }
                setOnClickListener {
                    onClose()
                    onAction(key)
                }
            }
            grid.addView(tile)
        }

        root.addView(grid)
        return root
    }

    fun cardBg(fillHex: String, strokeHex: String): GradientDrawable {
        return GradientDrawable().apply {
            setColor(Color.parseColor(fillHex))
            setStroke(2, Color.parseColor(strokeHex))
            cornerRadius = 24f
        }
    }
}
