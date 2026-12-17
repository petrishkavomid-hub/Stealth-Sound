package com.derekstealth.sound

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.net.Uri
import android.view.Gravity
import android.widget.*

object EffectsUi {
    private var equalizer: Equalizer? = null
    private var bassBoost: BassBoost? = null

    fun showEqualizerDialog(ctx: Context, sessionId: Int) {
        val box = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0D0D0D"))
            setPadding(44, 40, 44, 40)
        }
        val title = TextView(ctx).apply {
            text = "ЭКВАЛАЙЗЕР И БАС"
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 24 }
        }
        box.addView(title)

        try {
            if (equalizer == null && sessionId != 0) {
                equalizer = Equalizer(0, sessionId).apply { enabled = true }
            }
            if (bassBoost == null && sessionId != 0) {
                bassBoost = BassBoost(0, sessionId).apply { enabled = true }
            }
        } catch (_: Exception) { }

        val eq = equalizer
        if (eq != null) {
            val bands = eq.numberOfBands.toInt()
            val minLvl = eq.bandLevelRange[0]
            val maxLvl = eq.bandLevelRange[1]
            for (i in 0 until bands) {
                val freqHz = eq.getCenterFreq(i.toShort()) / 1000
                val lbl = TextView(ctx).apply {
                    text = if (freqHz >= 1000) "${freqHz / 1000} kHz" else "$freqHz Hz"
                    textSize = 12f
                    setTextColor(Color.parseColor("#AAAAAA"))
                }
                val sb = SeekBar(ctx).apply {
                    max = maxLvl - minLvl
                    progress = eq.getBandLevel(i.toShort()) - minLvl
                    setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                        override fun onProgressChanged(s: SeekBar?, p: Int, u: Boolean) {
                            if (u) eq.setBandLevel(i.toShort(), (p + minLvl).toShort())
                        }
                        override fun onStartTrackingTouch(s: SeekBar?) {}
                        override fun onStopTrackingTouch(s: SeekBar?) {}
                    })
                }
                box.addView(lbl)
                box.addView(sb)
            }
        }

        val bassLbl = TextView(ctx).apply {
            text = "Усиление низких частот (Bass Boost)"
            textSize = 13f
            setTextColor(Color.WHITE)
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { topMargin = 20 }
        }
        val bassSb = SeekBar(ctx).apply {
            max = 1000
            progress = bassBoost?.roundedStrength?.toInt() ?: 0
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(s: SeekBar?, p: Int, u: Boolean) {
                    if (u) try { bassBoost?.setStrength(p.toShort()) } catch (_: Exception) { }
                }
                override fun onStartTrackingTouch(s: SeekBar?) {}
                override fun onStopTrackingTouch(s: SeekBar?) {}
            })
        }
        box.addView(bassLbl)
        box.addView(bassSb)

        AlertDialog.Builder(ctx).setView(box).setPositiveButton("Готово", null).show()
    }

    fun showSleepTimerDialog(ctx: Context, onSetMinutes: (Int) -> Unit) {
        val options = arrayOf("15 минут", "30 минут", "45 минут", "60 минут", "Отключить таймер")
        val mins = intArrayOf(15, 30, 45, 60, 0)
        AlertDialog.Builder(ctx)
            .setTitle("Таймер сна")
            .setItems(options) { _, which -> onSetMinutes(mins[which]) }
            .show()
    }

    fun showDriveModeDialog(
        ctx: Context,
        trackTitle: String,
        onPrev: () -> Unit,
        onPlayPause: () -> Unit,
        onNext: () -> Unit
    ) {
        val box = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.BLACK)
            setPadding(40, 60, 40, 60)
        }
        val head = TextView(ctx).apply {
            text = "РЕЖИМ ЗА РУЛЁМ"
            textSize = 12f
            setTextColor(Color.parseColor("#888888"))
        }
        val title = TextView(ctx).apply {
            text = trackTitle
            textSize = 20f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { topMargin = 24; bottomMargin = 48 }
        }
        val row = LinearLayout(ctx).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
        val bPrev = bigDriveBtn(ctx, "⏮") { onPrev() }
        val bPlay = bigDriveBtn(ctx, "⏯") { onPlayPause() }
        val bNext = bigDriveBtn(ctx, "⏭") { onNext() }
        row.addView(bPrev); row.addView(bPlay); row.addView(bNext)
        box.addView(head); box.addView(title); box.addView(row)

        AlertDialog.Builder(ctx).setView(box).setNegativeButton("Закрыть", null).show()
    }

    private fun bigDriveBtn(ctx: Context, label: String, onClick: () -> Unit): TextView = TextView(ctx).apply {
        text = label; textSize = 28f; setTextColor(Color.BLACK); gravity = Gravity.CENTER
        background = DrawerMenuUi.cardBg("#FFFFFF", "#FFFFFF")
        layoutParams = LinearLayout.LayoutParams(180, 180).apply { setMargins(16, 0, 16, 0) }
        setOnClickListener { onClick() }
    }

    fun showTrackOptions(
        ctx: Context,
        track: Track,
        onPlayNext: (Track) -> Unit,
        onDeleted: (Track) -> Unit
    ) {
        val actions = if (track.isOnline) {
            arrayOf("Играть следующим", "Информация о треке")
        } else {
            arrayOf("Играть следующим", "Поделиться файлом", "Информация о треке", "Удалить с устройства")
        }
        AlertDialog.Builder(ctx)
            .setTitle(track.title)
            .setItems(actions) { _, which ->
                when (actions[which]) {
                    "Играть следующим" -> onPlayNext(track)
                    "Поделиться файлом" -> {
                        val share = Intent(Intent.ACTION_SEND).apply {
                            type = "audio/*"
                            putExtra(Intent.EXTRA_STREAM, Uri.parse(track.uri))
                        }
                        ctx.startActivity(Intent.createChooser(share, "Отправить трек"))
                    }
                    "Информация о треке" -> {
                        val sec = (track.durationMs / 1000) % 60
                        val min = (track.durationMs / 1000) / 60
                        AlertDialog.Builder(ctx)
                            .setTitle("О треке")
                            .setMessage("Название: ${track.title}\nИсполнитель: ${track.artist}\nДлительность: %02d:%02d".format(min, sec))
                            .setPositiveButton("ОК", null).show()
                    }
                    "Удалить с устройства" -> {
                        try {
                            ctx.contentResolver.delete(Uri.parse(track.uri), null, null)
                            onDeleted(track)
                            Toast.makeText(ctx, "Трек удалён", Toast.LENGTH_SHORT).show()
                        } catch (_: Exception) {
                            Toast.makeText(ctx, "Нет доступа на удаление", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }.show()
    }

    fun showFeedbackDialog(ctx: Context) {
        val box = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0D0D0D"))
            setPadding(40, 36, 40, 24)
        }
        val input = EditText(ctx).apply {
            hint = "Напиши отзыв или идею для Derek Stealth..."
            setHintTextColor(Color.parseColor("#666666"))
            setTextColor(Color.WHITE)
            minLines = 3
            background = DrawerMenuUi.cardBg("#161616", "#2A2A2A")
            setPadding(24, 20, 24, 20)
        }
        box.addView(input)
        AlertDialog.Builder(ctx)
            .setTitle("Отзывы и предложения")
            .setView(box)
            .setPositiveButton("Отправить") { _, _ ->
                val msg = input.text.toString().trim()
                if (msg.isNotEmpty()) {
                    Toast.makeText(ctx, "Спасибо! Сообщение подготовлено для отправки", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }
}
