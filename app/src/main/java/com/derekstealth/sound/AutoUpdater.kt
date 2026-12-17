package com.derekstealth.sound

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.core.content.FileProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream

object AutoUpdater {
    private val client = OkHttpClient()
    private const val OWNER = "petrishkavomid-hub"
    private const val REPO = "Stealth-Sound"

    fun check(activity: Activity, scope: CoroutineScope) {
        scope.launch(Dispatchers.IO) {
            try {
                val api = "https://api." + "https://github.com"
                val req = Request.Builder().url(api).header("Accept", "application/vnd.github+json").build()
                client.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) return@launch
                    val json = JSONObject(resp.body?.string() ?: return@launch)
                    val tag = json.optString("tag_name", "").removePrefix("v")
                    val notes = json.optString("body", "Улучшение стабильности и звука")
                    val currentVer = activity.packageManager.getPackageInfo(activity.packageName, 0).versionName ?: "1.0"

                    if (tag.isNotEmpty() && tag != currentVer) {
                        val directUrl = "https://" + "https://github.com"
                        withContext(Dispatchers.Main) {
                            showUpdateDialog(activity, scope, tag, notes, directUrl)
                        }
                    }
                }
            } catch (_: Exception) { }
        }
    }

    private fun showUpdateDialog(
        activity: Activity,
        scope: CoroutineScope,
        newVer: String,
        notes: String,
        apkUrl: String
    ) {
        val box = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0D0D0D"))
            setPadding(44, 40, 44, 36)
        }
        val title = TextView(activity).apply {
            text = "ВЫШЛО ОБНОВЛЕНИЕ v$newVer"
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
        }
        val desc = TextView(activity).apply {
            text = notes
            textSize = 13f
            setTextColor(Color.parseColor("#AAAAAA"))
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { topMargin = 12; bottomMargin = 24 }
        }
        val percentTv = TextView(activity).apply {
            text = "Загрузка: 0 / 100%"
            textSize = 13f
            setTextColor(Color.WHITE)
        }
        val bar = ProgressBar(activity, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100
            progress = 0
            layoutParams = LinearLayout.LayoutParams(-1, 16).apply { topMargin = 10 }
        }
        box.addView(title); box.addView(desc); box.addView(percentTv); box.addView(bar)

        val dialog = AlertDialog.Builder(activity)
            .setView(box)
            .setCancelable(false)
            .setPositiveButton("Обновить сейчас", null)
            .setNegativeButton("Позже", null)
            .create()
        dialog.show()

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener { btn ->
            btn.isEnabled = false
            scope.launch(Dispatchers.IO) {
                try {
                    val req = Request.Builder().url(apkUrl).build()
                    client.newCall(req).execute().use { resp ->
                        val body = resp.body ?: return@launch
                        val total = body.contentLength()
                        val outFile = File(activity.cacheDir, "Stealth-Sound-update.apk")
                        body.byteStream().use { input ->
                            FileOutputStream(outFile).use { output ->
                                val buf = ByteArray(8192)
                                var copied = 0L
                                var read: Int
                                while (input.read(buf).also { read = it } != -1) {
                                    output.write(buf, 0, read)
                                    copied += read
                                    if (total > 0) {
                                        val pct = ((copied * 100) / total).toInt()
                                        withContext(Dispatchers.Main) {
                                            bar.progress = pct
                                            percentTv.text = "Загрузка: $pct / 100%"
                                        }
                                    }
                                }
                            }
                        }
                        withContext(Dispatchers.Main) {
                            dialog.dismiss()
                            installApk(activity, outFile)
                        }
                    }
                } catch (_: Exception) {
                    withContext(Dispatchers.Main) {
                        percentTv.text = "Ошибка загрузки, попробуй позже"
                        btn.isEnabled = true
                    }
                }
            }
        }
    }

    private fun installApk(activity: Activity, file: File) {
        val uri = FileProvider.getUriForFile(activity, "${activity.packageName}.provider", file)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        activity.startActivity(intent)
    }
}
