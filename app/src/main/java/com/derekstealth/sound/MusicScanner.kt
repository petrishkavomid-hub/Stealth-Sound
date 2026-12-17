package com.derekstealth.sound

import android.content.ContentUris
import android.content.Context
import android.provider.MediaStore

object MusicScanner {
    fun getDeviceTracks(context: Context): List<Track> {
        val list = mutableListOf<Track>()
        val uri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.DURATION
        )
        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0"
        val sortOrder = "${MediaStore.Audio.Media.DATE_ADDED} DESC"

        context.contentResolver.query(uri, projection, selection, null, sortOrder)?.use { cursor ->
            val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val durCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)

            while (cursor.moveToNext()) {
                val id = cursor.getLong(idCol)
                val trackUri = ContentUris.withAppendedId(uri, id).toString()
                val title = cursor.getString(titleCol) ?: "Неизвестный трек"
                val artist = cursor.getString(artistCol)?.takeIf { it != "<unknown>" } ?: "Derek Stealth Audio"
                val duration = cursor.getLong(durCol)

                list.add(Track(id.toString(), title, artist, trackUri, duration, false))
            }
        }
        return list
    }
}
