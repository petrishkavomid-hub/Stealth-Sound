package com.derekstealth.sound

data class Track(
    val id: String,
    val title: String,
    val artist: String,
    val uri: String,
    val durationMs: Long = 0L,
    val isOnline: Boolean = false
)
