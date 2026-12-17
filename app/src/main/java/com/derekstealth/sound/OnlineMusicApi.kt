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
    private const val HOST = "discoveryprovider.audius.co"

    suspend fun searchTracks(artistQuery: String, titleQuery: String): List<Track> = withContext(Dispatchers.IO) {
        val results = mutableListOf<Track>()
        val combined = listOf(artistQuery.trim(), titleQuery.trim()).filter { it.isNotEmpty() }.joinToString(" ")
        if (combined.isBlank()) return@withContext results
        try {
            val encoded = URLEncoder.encode(combined, "UTF-8")
            val apiUrl = "https://$HOST/v1/tracks/search?query=$encoded&app_name=StealthSound"
            val req = Request.Builder().url(apiUrl).build()
            client.newCall(req).execute().use { resp ->
                val body = resp.body?.string() ?: return@withContext results
                val data = JSONObject(body).optJSONArray("data") ?: return@withContext results
                for (i in 0 until data.length()) {
                    val item = data.getJSONObject(i)
                    val id = item.optString("id")
                    val title = item.optString("title", "Без названия")
                    val artist = item.optJSONObject("user")?.optString("name") ?: "Неизвестен"
                    val durSec = item.optLong("duration", 0L)
                    val streamUrl = "https://$HOST/v1/tracks/$id/stream?app_name=StealthSound"
                    if (id.isNotEmpty()) {
                        results.add(Track(id, title, artist, streamUrl, durSec * 1000L, true))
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
