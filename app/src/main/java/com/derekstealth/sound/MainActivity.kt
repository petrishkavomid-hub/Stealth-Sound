package com.derekstealth.sound

import android.Manifest
import android.content.ComponentName
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.FrameLayout
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.MoreExecutors
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    private lateinit var ui: PlayerUiRefs
    private lateinit var drawer: View
    private lateinit var adapter: TrackAdapter
    private var controller: MediaController? = null
    private var currentList = listOf<Track>()

    private val permLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { loadLocalMusic() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val container = FrameLayout(this)
        ui = PlayerUiBuilder.build(this)
        drawer = DrawerMenuUi.build(this,
            onClose = { drawer.visibility = View.GONE },
            onAction = { handleMenuAction(it) }
        )
        container.addView(ui.root)
        container.addView(drawer)
        setContentView(container)

        setupRecycler()
        setupClicks()
        connectPlayer()
        askAudioPermission()
    }

    private fun askAudioPermission() {
        val perms = mutableListOf<String>()
        if (Build.VERSION.SDK_INT >= 33) {
            perms.add(Manifest.permission.READ_MEDIA_AUDIO)
            perms.add(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            perms.add(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
        val missing = perms.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }
        if (missing.isEmpty()) loadLocalMusic() else permLauncher.launch(missing.toTypedArray())
    }

    private fun loadLocalMusic() {
        currentList = MusicScanner.getDeviceTracks(this)
        adapter.submitList(currentList)
        ui.tvStatus.text = "Найдено треков на телефоне: ${currentList.size}"
    }

    private fun setupRecycler() {
        adapter = TrackAdapter(
            onPlayClick = { _, index -> playFromList(currentList, index) },
            onDownloadClick = { track ->
                OnlineMusicApi.downloadTrack(this, track)
                Toast.makeText(this, "Скачиваю: ${track.title}", Toast.LENGTH_SHORT).show()
            }
        )
        ui.rvTracks.adapter = adapter
    }

    private fun setupClicks() {
        ui.btnMenu.setOnClickListener { drawer.visibility = View.VISIBLE }
        ui.tabLocal.setOnClickListener { switchTab(false) }
        ui.tabOnline.setOnClickListener { switchTab(true) }

        ui.btnSearch.setOnClickListener {
            val artist = ui.etArtist.text.toString()
            val title = ui.etTitle.text.toString()
            ui.tvStatus.text = "Ищу в сети..."
            lifecycleScope.launch {
                currentList = OnlineMusicApi.searchTracks(artist, title)
                adapter.submitList(currentList)
                ui.tvStatus.text = "Найдено в сети: ${currentList.size}"
            }
        }

        ui.btnPlayAll.setOnClickListener { if (currentList.isNotEmpty()) playFromList(currentList, 0) }
        ui.btnShuffle.setOnClickListener {
            if (currentList.isNotEmpty()) playFromList(currentList.shuffled(), 0)
        }
        ui.btnMiniPlay.setOnClickListener {
            controller?.let { if (it.isPlaying) it.pause() else it.play() }
        }
        ui.btnMiniNext.setOnClickListener { controller?.seekToNextMediaItem() }
    }

    private fun switchTab(online: Boolean) {
        ui.searchBox.visibility = if (online) View.VISIBLE else View.GONE
        ui.localControls.visibility = if (online) View.GONE else View.VISIBLE
        ui.tabOnline.background = DrawerMenuUi.cardBg(if (online) "#FFFFFF" else "#141414", "#2A2A2A")
        ui.tabOnline.setTextColor(if (online) Color.BLACK else Color.WHITE)
        ui.tabLocal.background = DrawerMenuUi.cardBg(if (!online) "#FFFFFF" else "#141414", "#2A2A2A")
        ui.tabLocal.setTextColor(if (!online) Color.BLACK else Color.WHITE)
        if (!online) loadLocalMusic()
    }

    private fun playFromList(list: List<Track>, startIndex: Int) {
        val c = controller ?: return
        currentList = list
        val items = list.map {
            MediaItem.Builder().setMediaId(it.id).setUri(it.uri).build()
        }
        c.setMediaItems(items, startIndex, 0L)
        c.prepare()
        c.play()
    }

    private fun connectPlayer() {
        val token = SessionToken(this, ComponentName(this, MusicService::class.java))
        val future = MediaController.Builder(this, token).buildAsync()
        future.addListener({
            controller = future.get()
            controller?.addListener(object : Player.Listener {
                override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                    val track = currentList.find { it.id == mediaItem?.mediaId } ?: return
                    ui.tvMiniTitle.text = track.title
                    ui.tvMiniArtist.text = track.artist
                    adapter.setActiveTrack(track.id)
                }
                override fun onIsPlayingChanged(isPlaying: Boolean) {
                    ui.btnMiniPlay.text = if (isPlaying) "⏸" else "▶"
                }
            })
        }, MoreExecutors.directExecutor())
    }

    private fun handleMenuAction(key: String) {
        when (key) {
            "search" -> switchTab(true)
            "local", "downloads" -> switchTab(false)
            "rescan" -> { switchTab(false); Toast.makeText(this, "Список обновлён", Toast.LENGTH_SHORT).show() }
            "about" -> Toast.makeText(this, "Stealth-Sound by Derek Stealth", Toast.LENGTH_LONG).show()
            else -> Toast.makeText(this, "Модуль в разработке", Toast.LENGTH_SHORT).show()
        }
    }
}
