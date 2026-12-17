package com.derekstealth.sound

import android.content.Context
import android.graphics.Color
import android.graphics.Outline
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewOutlineProvider
import android.widget.*

class FullPlayerRefs(
    val root: LinearLayout,
    val tvTitle: TextView,
    val tvArtist: TextView,
    val seekBar: SeekBar,
    val tvCurTime: TextView,
    val tvTotTime: TextView,
    val btnPlayPause: TextView,
    val btnSpeed: TextView,
    val btnRepeat: TextView,
    val btnShuffle: TextView
)

object FullPlayerUi {
    fun build(
        ctx: Context,
        onCollapse: () -> Unit,
        onPrev: () -> Unit,
        onPlayPause: () -> Unit,
        onNext: () -> Unit,
        onSeekTo: (Int) -> Unit,
        onRewind10: () -> Unit,
        onForward10: () -> Unit,
        onToggleShuffle: () -> Unit,
        onToggleRepeat: () -> Unit,
        onCycleSpeed: () -> Unit,
        onOpenEq: () -> Unit,
        onOpenBass: () -> Unit,
        onOpenSleep: () -> Unit
    ): FullPlayerRefs {
        val root = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#050505"))
            setPadding(40, 44, 40, 44)
            elevation = 45f
            visibility = View.GONE
        }

        val top = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val btnDown = TextView(ctx).apply {
            text = "⌄"
            textSize = 26f
            setTextColor(Color.WHITE)
            setPadding(16, 4, 24, 12)
            setOnClickListener { onCollapse() }
        }
        val topLabel = TextView(ctx).apply {
            text = "СЕЙЧАС ИГРАЕТ"
            textSize = 12f
            letterSpacing = 0.12f
            setTextColor(Color.parseColor("#888888"))
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
        }
        top.addView(btnDown)
        top.addView(topLabel)
        top.addView(View(ctx).apply { layoutParams = LinearLayout.LayoutParams(48, 1) })
        root.addView(top)

        val discWrap = FrameLayout(ctx).apply {
            layoutParams = LinearLayout.LayoutParams(520, 520).apply {
                gravity = Gravity.CENTER_HORIZONTAL
                topMargin = 44
                bottomMargin = 44
            }
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.parseColor("#111111"))
                setStroke(3, Color.parseColor("#2A2A2A"))
            }
            setPadding(85, 85, 85, 85)
        }
        val art = ImageView(ctx).apply {
            setImageResource(R.drawable.ic_stealth_logo)
            scaleType = ImageView.ScaleType.CENTER_CROP
            outlineProvider = object : ViewOutlineProvider() {
                override fun getOutline(v: View, o: Outline) { o.setOval(0, 0, v.width, v.height) }
            }
            clipToOutline = true
        }
        discWrap.addView(art)
        root.addView(discWrap)

        val tvTitle = TextView(ctx).apply {
            text = "Трек не выбран"
            textSize = 20f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            maxLines = 1
        }
        val tvArtist = TextView(ctx).apply {
            text = "Stealth-Sound"
            textSize = 14f
            setTextColor(Color.parseColor("#888888"))
            maxLines = 1
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { topMargin = 8; bottomMargin = 28 }
        }
        root.addView(tvTitle)
        root.addView(tvArtist)

        val seekRow = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val btnBack10 = smallPill(ctx, "-10с") { onRewind10() }
        val seekBar = SeekBar(ctx).apply {
            layoutParams = LinearLayout.LayoutParams(0, -2, 1f).apply { setMargins(12, 0, 12, 0) }
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, p: Int, fromUser: Boolean) {
                    if (fromUser) onSeekTo(p)
                }
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar?) {}
            })
        }
        val btnFwd10 = smallPill(ctx, "+10с") { onForward10() }
        seekRow.addView(btnBack10)
        seekRow.addView(seekBar)
        seekRow.addView(btnFwd10)
        root.addView(seekRow)

        val timeRow = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { topMargin = 6; bottomMargin = 32 }
        }
        val tvCurTime = TextView(ctx).apply {
            text = "00:00"; textSize = 12f; setTextColor(Color.parseColor("#888888"))
            layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
        }
        val tvTotTime = TextView(ctx).apply {
            text = "00:00"; textSize = 12f; setTextColor(Color.parseColor("#888888"))
            gravity = Gravity.END
        }
        timeRow.addView(tvCurTime)
        timeRow.addView(tvTotTime)
        root.addView(timeRow)

        val controls = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 40 }
        }
        val btnShuffle = ctrlBtn(ctx, "⇄", 18f) { onToggleShuffle() }
        val btnPrev = ctrlBtn(ctx, "⏮", 22f) { onPrev() }
        val btnPlayPause = TextView(ctx).apply {
            text = "▶"
            textSize = 26f
            setTextColor(Color.BLACK)
            gravity = Gravity.CENTER
            background = GradientDrawable().apply { shape = GradientDrawable.OVAL; setColor(Color.WHITE) }
            layoutParams = LinearLayout.LayoutParams(148, 148).apply { setMargins(24, 0, 24, 0) }
            setOnClickListener { onPlayPause() }
        }
        val btnNext = ctrlBtn(ctx, "⏭", 22f) { onNext() }
        val btnRepeat = ctrlBtn(ctx, "↻", 18f) { onToggleRepeat() }

        controls.addView(btnShuffle)
        controls.addView(btnPrev)
        controls.addView(btnPlayPause)
        controls.addView(btnNext)
        controls.addView(btnRepeat)
        root.addView(controls)

        val bottomRow = LinearLayout(ctx).apply { orientation = LinearLayout.HORIZONTAL }
        val btnSpeed = bottomTool(ctx, "1.0x") { onCycleSpeed() }
        val btnEq = bottomTool(ctx, "Эквалайзер") { onOpenEq() }
        val btnBass = bottomTool(ctx, "Бас") { onOpenBass() }
        val btnSleep = bottomTool(ctx, "Таймер") { onOpenSleep() }
        bottomRow.addView(btnSpeed)
        bottomRow.addView(btnEq)
        bottomRow.addView(btnBass)
        bottomRow.addView(btnSleep)
        root.addView(bottomRow)

        return FullPlayerRefs(root, tvTitle, tvArtist, seekBar, tvCurTime, tvTotTime, btnPlayPause, btnSpeed, btnRepeat, btnShuffle)
    }

    private fun smallPill(ctx: Context, label: String, onClick: () -> Unit): TextView = TextView(ctx).apply {
        text = label; textSize = 11f; setTextColor(Color.WHITE)
        background = DrawerMenuUi.cardBg("#141414", "#2A2A2A")
        setPadding(18, 10, 18, 10)
        setOnClickListener { onClick() }
    }

    private fun ctrlBtn(ctx: Context, symbol: String, size: Float, onClick: () -> Unit): TextView = TextView(ctx).apply {
        text = symbol; textSize = size; setTextColor(Color.WHITE); gravity = Gravity.CENTER
        layoutParams = LinearLayout.LayoutParams(100, 100).apply { setMargins(10, 0, 10, 0) }
        setOnClickListener { onClick() }
    }

    private fun bottomTool(ctx: Context, label: String, onClick: () -> Unit): TextView = TextView(ctx).apply {
        text = label; textSize = 12f; setTextColor(Color.WHITE); gravity = Gravity.CENTER
        background = DrawerMenuUi.cardBg("#111111", "#222222")
        setPadding(8, 22, 8, 22)
        layoutParams = LinearLayout.LayoutParams(0, -2, 1f).apply { setMargins(6, 0, 6, 0) }
        setOnClickListener { onClick() }
    }
}
