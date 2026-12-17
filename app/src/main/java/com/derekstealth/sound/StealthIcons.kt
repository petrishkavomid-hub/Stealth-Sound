package com.derekstealth.sound

import android.content.Context
import android.graphics.*
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable

object StealthIcons {
    fun get(ctx: Context, name: String, sizeDp: Int = 22, color: Int = Color.WHITE): Drawable {
        val px = (sizeDp * ctx.resources.displayMetrics.density).toInt().coerceAtLeast(24)
        val bmp = Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            style = Paint.Style.STROKE
            strokeWidth = px * 0.085f
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        val w = px.toFloat()
        val h = px.toFloat()
        when (name) {
            "search" -> {
                c.drawCircle(w * 0.44f, h * 0.44f, w * 0.26f, p)
                c.drawLine(w * 0.64f, h * 0.64f, w * 0.86f, h * 0.86f, p)
            }
            "music" -> {
                c.drawLine(w * 0.36f, h * 0.72f, w * 0.36f, h * 0.24f, p)
                c.drawLine(w * 0.72f, h * 0.64f, w * 0.72f, h * 0.18f, p)
                c.drawLine(w * 0.36f, h * 0.24f, w * 0.72f, h * 0.18f, p)
                p.style = Paint.Style.FILL
                c.drawCircle(w * 0.28f, h * 0.74f, w * 0.11f, p)
                c.drawCircle(w * 0.64f, h * 0.66f, w * 0.11f, p)
            }
            "download" -> {
                c.drawLine(w * 0.5f, h * 0.18f, w * 0.5f, h * 0.68f, p)
                c.drawLine(w * 0.3f, h * 0.48f, w * 0.5f, h * 0.68f, p)
                c.drawLine(w * 0.7f, h * 0.48f, w * 0.5f, h * 0.68f, p)
                c.drawLine(w * 0.22f, h * 0.84f, w * 0.78f, h * 0.84f, p)
            }
            "eq" -> {
                listOf(0.25f to 0.35f, 0.5f to 0.65f, 0.75f to 0.42f).forEach { (x, y) ->
                    c.drawLine(w * x, h * 0.2f, w * x, h * 0.8f, p)
                    p.style = Paint.Style.FILL
                    c.drawCircle(w * x, h * y, w * 0.08f, p)
                    p.style = Paint.Style.STROKE
                }
            }
            "bass" -> {
                c.drawCircle(w * 0.5f, h * 0.5f, w * 0.34f, p)
                c.drawCircle(w * 0.5f, h * 0.5f, w * 0.14f, p)
            }
            "sleep" -> {
                c.drawCircle(w * 0.5f, h * 0.54f, w * 0.32f, p)
                c.drawLine(w * 0.5f, h * 0.54f, w * 0.5f, h * 0.34f, p)
                c.drawLine(w * 0.5f, h * 0.54f, w * 0.64f, h * 0.54f, p)
            }
            "drive" -> {
                c.drawCircle(w * 0.5f, h * 0.5f, w * 0.36f, p)
                c.drawCircle(w * 0.5f, h * 0.5f, w * 0.1f, p)
                c.drawLine(w * 0.16f, h * 0.5f, w * 0.4f, h * 0.5f, p)
                c.drawLine(w * 0.6f, h * 0.5f, w * 0.84f, h * 0.5f, p)
                c.drawLine(w * 0.5f, h * 0.6f, w * 0.5f, h * 0.84f, p)
            }
            "rescan" -> {
                val rect = RectF(w * 0.22f, h * 0.22f, w * 0.78f, h * 0.78f)
                c.drawArc(rect, 30f, 300f, false, p)
                c.drawLine(w * 0.72f, h * 0.2f, w * 0.78f, h * 0.36f, p)
                c.drawLine(w * 0.62f, h * 0.34f, w * 0.78f, h * 0.36f, p)
            }
            "feedback" -> {
                val rect = RectF(w * 0.2f, h * 0.24f, w * 0.8f, h * 0.68f)
                c.drawRoundRect(rect, w * 0.12f, w * 0.12f, p)
                c.drawLine(w * 0.36f, h * 0.68f, w * 0.28f, h * 0.82f, p)
                c.drawLine(w * 0.5f, h * 0.68f, w * 0.28f, h * 0.82f, p)
            }
        }
        return BitmapDrawable(ctx.resources, bmp)
    }
}
