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
    val btnLocalSearch: ImageView,
    val localSearchInput: EditText,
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
    val miniPlayer: LinearLayout,
    val miniTextArea: LinearLayout,
    val tvMiniTitle: TextView,
    val tvMiniArtist: TextView,
    val btnMiniPlay: TextView,
    val btnMiniNext: TextView,
    val btnMiniClose: TextView
)

object PlayerUiBuilder {
    fun build(ctx: Context): PlayerUiRefs {
        val root = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.BLACK)
        }

        // Шапка с логотипом и лупой поиска по своим трекам
        val header = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(32, 24, 28, 24)
            setBackgroundColor(Color.parseColor("#050505"))
        }
        val btnMenu = TextView(ctx).apply {
            text = "☰"
            textSize = 22f
            setTextColor(Color.WHITE)
            setPadding(8, 4, 24, 4)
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
            layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
        }
        val btnLocalSearch = ImageView(ctx).apply {
            setImageDrawable(StealthIcons.get(ctx, "search", 22, Color.WHITE))
            setPadding(16, 16, 16, 16)
            layoutParams = LinearLayout.LayoutParams(88, 88)
        }
        header.addView(btnMenu)
        header.addView(logo)
        header.addView(brand)
        header.addView(btnLocalSearch)
        root.addView(header)

        // Строка мгновенного поиска по твоей музыке (открывается по лупе)
        val localSearchInput = makeInput(ctx, "Поиск по моим трекам...").apply {
            visibility = View.GONE
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { setMargins(32, 4, 32, 12) }
        }
        root.addView(localSearchInput)

        // Вкладки без кричащего белого пятна
        val tabs = LinearLayout(ctx).apply { setPadding(24, 8, 24, 8) }
        val tabLocal = makeBtn(ctx, "МОЯ МУЗЫКА", active = true)
        val tabOnline = makeBtn(ctx, "ОНЛАЙН ПОИСК", active = false)
        tabs.addView(tabLocal)
        tabs.addView(tabOnline)
        root.addView(tabs)

        // Бланк онлайн-поиска
        val searchBox = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 8, 32, 12)
            visibility = View.GONE
        }
        val etArtist = makeInput(ctx, "Исполнитель (необязательно)")
        val etTitle = makeInput(ctx, "Название песни")
        val btnSearch = makeBtn(ctx, "Найти в сети", active = true).apply {
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { topMargin = 16 }
        }
        searchBox.addView(etArtist)
        searchBox.addView(etTitle)
        searchBox.addView(btnSearch)
        root.addView(searchBox)

        // Кнопки Играть / Случайно
        val localControls = LinearLayout(ctx).apply { setPadding(24, 8, 24, 8) }
        val btnPlayAll = makeBtn(ctx, "▶  Играть всё", active = false)
        val btnShuffle = makeBtn(ctx, "⇄  Случайно", active = false)
        localControls.addView(btnPlayAll)
        localControls.addView(btnShuffle)
        root.addView(localControls)

        val tvStatus = TextView(ctx).apply {
            text = "Загрузка медиатеки..."
            textSize = 12f
            setTextColor(Color.parseColor("#777777"))
            setPadding(36, 6, 36, 10)
        }
        root.addView(tvStatus)

        val rvTracks = RecyclerView(ctx).apply {
            layoutManager = LinearLayoutManager(ctx)
            layoutParams = LinearLayout.LayoutParams(-1, 0, 1f)
        }
        root.addView(rvTracks)

        // Мини-плеер снизу с кнопкой закрытия ✕
        val miniPlayer = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(28, 20, 20, 20)
            setBackgroundColor(Color.parseColor("#0D0D0D"))
        }
        val miniTextArea = LinearLayout(ctx).apply {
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
            text = "Нажми на трек для запуска"
            textSize = 12f
            setTextColor(Color.parseColor("#888888"))
            maxLines = 1
        }
        miniTextArea.addView(tvMiniTitle)
        miniTextArea.addView(tvMiniArtist)

        val btnMiniPlay = TextView(ctx).apply {
            text = "▶"
            textSize = 20f
            setTextColor(Color.WHITE)
            setPadding(22, 10, 22, 10)
        }
        val btnMiniNext = TextView(ctx).apply {
            text = "⏭"
            textSize = 20f
            setTextColor(Color.WHITE)
            setPadding(18, 10, 18, 10)
        }
        val btnMiniClose = TextView(ctx).apply {
            text = "✕"
            textSize = 18f
            setTextColor(Color.parseColor("#888888"))
            setPadding(20, 10, 16, 10)
        }

        miniPlayer.addView(miniTextArea)
        miniPlayer.addView(btnMiniPlay)
        miniPlayer.addView(btnMiniNext)
        miniPlayer.addView(btnMiniClose)
        root.addView(miniPlayer)

        return PlayerUiRefs(
            root, btnMenu, btnLocalSearch, localSearchInput, tabLocal, tabOnline,
            searchBox, etArtist, etTitle, btnSearch, localControls, btnPlayAll,
            btnShuffle, tvStatus, rvTracks, miniPlayer, miniTextArea, tvMiniTitle,
            tvMiniArtist, btnMiniPlay, btnMiniNext, btnMiniClose
        )
    }

    fun makeBtn(ctx: Context, label: String, active: Boolean): TextView = TextView(ctx).apply {
        text = label
        gravity = Gravity.CENTER
        textSize = 12f
        typeface = if (active) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
        setTextColor(Color.WHITE)
        background = DrawerMenuUi.cardBg(
            if (active) "#1E1E1E" else "#0F0F0F",
            if (active) "#FFFFFF" else "#242424"
        )
        setPadding(18, 22, 18, 22)
        layoutParams = LinearLayout.LayoutParams(0, -2, 1f).apply { setMargins(8, 0, 8, 0) }
    }

    private fun makeInput(ctx: Context, hintText: String): EditText = EditText(ctx).apply {
        hint = hintText
        setHintTextColor(Color.parseColor("#666666"))
        setTextColor(Color.WHITE)
        textSize = 14f
        background = DrawerMenuUi.cardBg("#121212", "#262626")
        setPadding(28, 20, 28, 20)
        layoutParams = LinearLayout.LayoutParams(-1, -2).apply { topMargin = 10 }
    }
}
