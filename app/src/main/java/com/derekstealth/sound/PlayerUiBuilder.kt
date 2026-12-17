package com.derekstealth.sound

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class PlayerUiRefs(
    val root: LinearLayout,
    val btnMenu: TextView,
    val tabLocal: TextView,
    val tabOnline: TextView,
    val searchBox: LinearLayout,
    val etArtist: EditText,
    val etTitle: EditText,
    val btnSearch: TextView,
    val localControls: LinearLayout,
    val btnPlayAll: TextView,
    val btnShuffle: TextView,
    val tvStatus: TextView,
    val rvTracks: RecyclerView,
    val tvMiniTitle: TextView,
    val tvMiniArtist: TextView,
    val btnMiniPlay: TextView,
    val btnMiniNext: TextView
)

object PlayerUiBuilder {
    fun build(ctx: Context): PlayerUiRefs {
        val root = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.BLACK)
        }

        // Шапка с логотипом
        val header = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(32, 24, 32, 24)
            setBackgroundColor(Color.parseColor("#050505"))
        }
        val btnMenu = TextView(ctx).apply {
            text = "☰"
            textSize = 22f
            setTextColor(Color.WHITE)
            setPadding(12, 4, 24, 4)
        }
        val logo = ImageView(ctx).apply {
            setImageResource(R.drawable.ic_stealth_logo)
            layoutParams = LinearLayout.LayoutParams(68, 68)
        }
        val brand = TextView(ctx).apply {
            text = "  STEALTH SOUND"
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
        }
        header.addView(btnMenu)
        header.addView(logo)
        header.addView(brand)
        root.addView(header)

        // Вкладки
        val tabs = LinearLayout(ctx).apply { setPadding(32, 12, 32, 12) }
        val tabLocal = makeBtn(ctx, "МОЯ МУЗЫКА", true)
        val tabOnline = makeBtn(ctx, "ОНЛАЙН ПОИСК", false)
        tabs.addView(tabLocal)
        tabs.addView(tabOnline)
        root.addView(tabs)

        // Бланк поиска (Исполнитель + Песня)
        val searchBox = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 8, 32, 12)
            visibility = View.GONE
        }
        val etArtist = makeInput(ctx, "Исполнитель (необязательно)")
        val etTitle = makeInput(ctx, "Название песни")
        val btnSearch = makeBtn(ctx, "🔍 Найти в сети", true).apply {
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { topMargin = 16 }
        }
        searchBox.addView(etArtist)
        searchBox.addView(etTitle)
        searchBox.addView(btnSearch)
        root.addView(searchBox)

        // Кнопки Играть / Случайно
        val localControls = LinearLayout(ctx).apply { setPadding(32, 12, 32, 12) }
        val btnPlayAll = makeBtn(ctx, "▶ Играть всё", true)
        val btnShuffle = makeBtn(ctx, "⇄ Случайно", false)
        localControls.addView(btnPlayAll)
        localControls.addView(btnShuffle)
        root.addView(localControls)

        val tvStatus = TextView(ctx).apply {
            text = "Загрузка медиатеки..."
            textSize = 12f
            setTextColor(Color.parseColor("#777777"))
            setPadding(36, 4, 36, 12)
        }
        root.addView(tvStatus)

        val rvTracks = RecyclerView(ctx).apply {
            layoutManager = LinearLayoutManager(ctx)
            layoutParams = LinearLayout.LayoutParams(-1, 0, 1f)
        }
        root.addView(rvTracks)

        // Мини-плеер снизу
        val mini = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(32, 22, 32, 22)
            setBackgroundColor(Color.parseColor("#0D0D0D"))
        }
        val miniText = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
        }
        val tvMiniTitle = TextView(ctx).apply {
            text = "Stealth-Sound"
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            maxLines = 1
        }
        val tvMiniArtist = TextView(ctx).apply {
            text = "Выбери трек"
            textSize = 12f
            setTextColor(Color.parseColor("#888888"))
            maxLines = 1
        }
        miniText.addView(tvMiniTitle)
        miniText.addView(tvMiniArtist)

        val btnMiniPlay = TextView(ctx).apply {
            text = "▶"
            textSize = 20f
            setTextColor(Color.WHITE)
            setPadding(24, 8, 24, 8)
        }
        val btnMiniNext = TextView(ctx).apply {
            text = "⏭"
            textSize = 20f
            setTextColor(Color.WHITE)
            setPadding(16, 8, 12, 8)
        }
        mini.addView(miniText)
        mini.addView(btnMiniPlay)
        mini.addView(btnMiniNext)
        root.addView(mini)

        return PlayerUiRefs(
            root, btnMenu, tabLocal, tabOnline, searchBox, etArtist, etTitle,
            btnSearch, localControls, btnPlayAll, btnShuffle, tvStatus, rvTracks,
            tvMiniTitle, tvMiniArtist, btnMiniPlay, btnMiniNext
        )
    }

    fun makeBtn(ctx: Context, label: String, accent: Boolean): TextView = TextView(ctx).apply {
        text = label
        gravity = Gravity.CENTER
        textSize = 13f
        typeface = Typeface.DEFAULT_BOLD
        setTextColor(if (accent) Color.BLACK else Color.WHITE)
        background = DrawerMenuUi.cardBg(if (accent) "#FFFFFF" else "#141414", "#2A2A2A")
        setPadding(20, 24, 20, 24)
        layoutParams = LinearLayout.LayoutParams(0, -2, 1f).apply { setMargins(8, 0, 8, 0) }
    }

    private fun makeInput(ctx: Context, hintText: String): EditText = EditText(ctx).apply {
        hint = hintText
        setHintTextColor(Color.parseColor("#666666"))
        setTextColor(Color.WHITE)
        textSize = 14f
        background = DrawerMenuUi.cardBg("#121212", "#262626")
        setPadding(28, 22, 28, 22)
        layoutParams = LinearLayout.LayoutParams(-1, -2).apply { topMargin = 12 }
    }
}
