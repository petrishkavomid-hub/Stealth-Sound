package com.derekstealth.sound

import android.animation.ObjectAnimator
import android.content.Context
import android.graphics.Color
import android.graphics.Outline
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewOutlineProvider
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import java.util.Calendar

object SplashOverlay {
    private fun getGreeting(): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val phrases = when (hour) {
            in 5..11 -> listOf(
                "Доброе утро! Отличного старта дня",
                "С добрым утром! Заряжайся правильным звуком",
                "Бодрого утра и крутого настроения"
            )
            in 12..17 -> listOf(
                "Хорошего дня и чистого звука",
                "Продуктивного дня на волне Stealth-Sound",
                "Отличного дня! Включай любимый бит"
            )
            in 18..22 -> listOf(
                "Приятного вечера и хорошего отдыха",
                "Уютного вечера под любимые треки",
                "Отличного вечера! Расслабься под музыку"
            )
            else -> listOf(
                "Доброй ночи и глубокого атмосферного вайба",
                "Ночной режим активирован. Приятного прослушивания",
                "Спокойной ночи и чистейшего ночного звука"
            )
        }
        return phrases.random()
    }

    fun show(root: FrameLayout, ctx: Context) {
        val splash = FrameLayout(ctx).apply {
            setBackgroundColor(Color.parseColor("#030303"))
            elevation = 60f
        }

        val centerBox = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(48, 0, 48, 0)
            layoutParams = FrameLayout.LayoutParams(-1, -2, Gravity.CENTER)
        }

        val ring = FrameLayout(ctx).apply {
            layoutParams = LinearLayout.LayoutParams(240, 240)
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.parseColor("#080808"))
                setStroke(4, Color.WHITE)
            }
            setPadding(16, 16, 16, 16)
        }

        val logo = ImageView(ctx).apply {
            setImageResource(R.drawable.ic_stealth_logo)
            scaleType = ImageView.ScaleType.CENTER_CROP
            outlineProvider = object : ViewOutlineProvider() {
                override fun getOutline(v: View, o: Outline) { o.setOval(0, 0, v.width, v.height) }
            }
            clipToOutline = true
        }
        ring.addView(logo)

        val title = TextView(ctx).apply {
            text = "STEALTH SOUND"
            setTextColor(Color.WHITE)
            textSize = 20f
            typeface = Typeface.DEFAULT_BOLD
            letterSpacing = 0.12f
            layoutParams = LinearLayout.LayoutParams(-2, -2).apply { topMargin = 40 }
        }

        val greeting = TextView(ctx).apply {
            text = getGreeting()
            setTextColor(Color.parseColor("#999999"))
            textSize = 14f
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(-2, -2).apply { topMargin = 16 }
        }

        centerBox.addView(ring)
        centerBox.addView(title)
        centerBox.addView(greeting)
        splash.addView(centerBox)

        val bar = ProgressBar(ctx, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100
            progressDrawable = GradientDrawable().apply {
                setColor(Color.WHITE)
                cornerRadius = 8f
            }
            layoutParams = FrameLayout.LayoutParams(420, 8, Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL).apply {
                bottomMargin = 140
            }
        }
        splash.addView(bar)
        root.addView(splash)

        ObjectAnimator.ofInt(bar, "progress", 0, 100).setDuration(1500).start()
        splash.postDelayed({
            splash.animate().alpha(0f).setDuration(350).withEndAction {
                root.removeView(splash)
            }.start()
        }, 1550)
    }
}
