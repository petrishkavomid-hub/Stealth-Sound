package com.derekstealth.sound

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder

object OnlineMusicApi {
    private val client = OkHttpClient()

    suspend fun searchTracks(artistQuery: String, titleQuery: String): List<Track> = withContext(Dispatchers.IO) {
        val results = mutableListOf<Track>()
        val combined = listOf(artistQuery.trim(), titleQuery.trim()).filter { it.isNotEmpty() }.joinToString(" ")
        if (combined.isBlank()) return@withContext results
        val encoded = URLEncoder.encode(combined, "UTF-8")

        // 1. Поиск по глобальной базе с поддержкой кириллицы (Мияги и любые русские/зарубежные треки)
        try {
            val url = "https://apple.com"
            val req = Request.Builder().url(url).build()
            client.newCall(req).execute().use { resp ->
                val body = resp.body?.string() ?: ""
                val arr = JSONObject(body).optJSONArray("results")
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        val item = arr.getJSONObject(i)
                        val id = item.optLong("trackId", i.toLong()).toString()
                        val title = item.optString("trackName", "Без названия")
                        val artist = item.optString("artistName", "Неизвестен")
                        val audioUrl = item.optString("previewUrl", "")
                        val durMs = item.optLong("trackTimeMillis", 0L)
                        if (audioUrl.isNotEmpty()) {
                            results.add(Track("it_$id", title, artist, audioUrl, durMs, true))
                        }
                    }
                }
            }
        } catch (_: Exception) { }

        // 2. Поиск по открытой сети Audius (полные треки и ремиксы)
        try {
            val host = "discoveryprovider.audius.co"
            val url = "https://$host/v1/tracks/search?query=$encoded&app_name=StealthSound"
            val req = Request.Builder().url(url).build()
            client.newCall(req).execute().use { resp ->
                val body = resp.body?.string() ?: ""
                val data = JSONObject(body).optJSONArray("data")
                if (data != null) {
                    for (i in 0 until data.length()) {
                        val item = data.getJSONObject(i)
                        val id = item.optString("id")
                        val title = item.optString("title", "Без названия")
                        val artist = item.optJSONObject("user")?.optString("name") ?: "Неизвестен"
                        val durSec = item.optLong("duration", 0L)
                        val streamUrl = "https://$host/v1/tracks/$id/stream?app_name=StealthSound"
                        if (id.isNotEmpty()) {
                            results.add(Track("au_$id", title, artist, streamUrl, durSec * 1000L, true))
                        }
                    }
                }
            }
        } catch (_: Exception) { }

        results
    }

    fun downloadTrack(context: Context, track: Track) {
        val cleanName = "${track.artist} - ${track.title}".replace(Regex("[\\\\/:*?\"<>|]"), "_") + ".mp3"
        val request = DownloadManager.Request(Uri.parse(track.uri))
            .setTitle(track.title)
            .setDescription("Загрузка в Stealth-Sound")
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setDestinationInExternalPublicDir(Environment.DIRECTORY_MUSIC, "StealthSound/$cleanName")
        val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        dm.enqueue(request)
    }
}
