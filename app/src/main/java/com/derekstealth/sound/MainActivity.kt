package com.derekstealth.sound

import android.Manifest
import android.content.ComponentName
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.FrameLayout
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.MoreExecutors
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    private lateinit var ui: PlayerUiRefs
    private lateinit var fullUi: FullPlayerRefs
    private lateinit var drawer: View
    private lateinit var adapter: TrackAdapter
    private var controller: MediaController? = null
    private var allLocalTracks = listOf<Track>()
    private var currentList = listOf<Track>()
    private var isOnlineTab = false
    private var speedIndex = 0
    private val speeds = floatArrayOf(1.0f, 1.25f, 1.5f, 0.8f)
    private val handler = Handler(Looper.getMainLooper())
    private var sleepRunnable: Runnable? = null

    private val permLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { loadLocalMusic() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val container = FrameLayout(this)
        ui = PlayerUiBuilder.build(this)
        drawer = DrawerMenuUi.build(this, onClose = {}, onAction = { handleMenuAction(it) })
        fullUi = buildFullPlayer()

        container.addView(ui.root)
        container.addView(drawer)
        container.addView(fullUi.root)
        SplashOverlay.show(container, this)
        setContentView(container)

        setupRecycler()
        setupClicks()
        connectPlayer()
        askAudioPermission()
        AutoUpdater.check(this, lifecycleScope)
        startProgressLoop()
    }

    private fun buildFullPlayer(): FullPlayerRefs = FullPlayerUi.build(
        this,
        onCollapse = { DrawerMenuUi.hideAnimated(fullUi.root) },
        onPrev = { controller?.seekToPreviousMediaItem() },
        onPlayPause = { togglePlayPause() },
        onNext = { controller?.seekToNextMediaItem() },
        onSeekTo = { pos -> controller?.seekTo(pos.toLong()) },
        onRewind10 = { controller?.let { it.seekTo((it.currentPosition - 10000).coerceAtLeast(0)) } },
        onForward10 = { controller?.let { it.seekTo((it.currentPosition + 10000).coerceAtMost(it.duration.coerceAtLeast(0))) } },
        onToggleShuffle = {
            controller?.let {
                it.shuffleModeEnabled = !it.shuffleModeEnabled
                fullUi.btnShuffle.alpha = if (it.shuffleModeEnabled) 1f else 0.45f
                Toast.makeText(this, if (it.shuffleModeEnabled) "Перемешивание вкл" else "Перемешивание выкл", Toast.LENGTH_SHORT).show()
            }
        },
        onToggleRepeat = {
            controller?.let {
                val nextMode = if (it.repeatMode == Player.REPEAT_MODE_ONE) Player.REPEAT_MODE_ALL else Player.REPEAT_MODE_ONE
                it.repeatMode = nextMode
                fullUi.btnRepeat.text = if (nextMode == Player.REPEAT_MODE_ONE) "↻1" else "↻"
            }
        },
        onCycleSpeed = {
            speedIndex = (speedIndex + 1) % speeds.size
            val sp = speeds[speedIndex]
            controller?.playbackParameters = PlaybackParameters(sp)
            fullUi.btnSpeed.text = "${sp}x"
        },
        onOpenEq = { EffectsUi.showEqualizerDialog(this, 0) },
        onOpenBass = { EffectsUi.showEqualizerDialog(this, 0) },
        onOpenSleep = { openSleepTimer() }
    )
        private fun askAudioPermission() {
        val perms = mutableListOf<String>()
        if (Build.VERSION.SDK_INT >= 33) {
            perms.add(Manifest.permission.READ_MEDIA_AUDIO)
            perms.add(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            perms.add(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
        val missing = perms.filter { ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED }
        if (missing.isEmpty()) loadLocalMusic() else permLauncher.launch(missing.toTypedArray())
    }

    private fun loadLocalMusic(onlyDownloads: Boolean = false) {
        allLocalTracks = MusicScanner.getDeviceTracks(this)
        currentList = if (onlyDownloads) allLocalTracks.filter { it.uri.contains("StealthSound", true) } else allLocalTracks
        adapter.submitList(currentList)
        ui.tvStatus.text = if (onlyDownloads) "Скачанные треки: ${currentList.size}" else "Треков на устройстве: ${currentList.size}"
    }

    private fun setupRecycler() {
        adapter = TrackAdapter(
            onPlayClick = { _, index -> playFromList(currentList, index) },
            onDownloadClick = { track ->
                OnlineMusicApi.downloadTrack(this, track)
                Toast.makeText(this, "Скачиваю: ${track.title}", Toast.LENGTH_SHORT).show()
            },
            onMoreClick = { track ->
                EffectsUi.showTrackOptions(
                    this, track,
                    onPlayNext = { t ->
                        val item = MediaItem.Builder().setMediaId(t.id).setUri(t.uri).build()
                        controller?.addMediaItem((controller?.currentMediaItemIndex ?: 0) + 1, item)
                        Toast.makeText(this, "Добавлено следующим", Toast.LENGTH_SHORT).show()
                    },
                    onDeleted = { loadLocalMusic() }
                )
            }
        )
        ui.rvTracks.adapter = adapter
    }

    private fun setupClicks() {
        ui.btnMenu.setOnClickListener { DrawerMenuUi.showAnimated(drawer) }
        ui.tabLocal.setOnClickListener { switchTab(false) }
        ui.tabOnline.setOnClickListener { switchTab(true) }

        ui.btnLocalSearch.setOnClickListener {
            val show = ui.localSearchInput.visibility != View.VISIBLE
            ui.localSearchInput.visibility = if (show) View.VISIBLE else View.GONE
            if (!show) { ui.localSearchInput.setText(""); loadLocalMusic() }
        }

        ui.localSearchInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {
                if (!isOnlineTab) {
                    val q = s.toString().trim()
                    currentList = if (q.isEmpty()) allLocalTracks else allLocalTracks.filter {
                        it.title.contains(q, true) || it.artist.contains(q, true)
                    }
                    adapter.submitList(currentList)
                }
            }
            override fun afterTextChanged(s: Editable?) {}
        })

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
        ui.btnShuffle.setOnClickListener { if (currentList.isNotEmpty()) playFromList(currentList.shuffled(), 0) }
        ui.miniTextArea.setOnClickListener { DrawerMenuUi.showAnimated(fullUi.root) }
        ui.btnMiniPlay.setOnClickListener { togglePlayPause() }
        ui.btnMiniNext.setOnClickListener { controller?.seekToNextMediaItem() }
        ui.btnMiniClose.setOnClickListener {
            controller?.stop()
            ui.miniPlayer.visibility = View.GONE
        }
    }

    private fun togglePlayPause() {
        controller?.let { if (it.isPlaying) it.pause() else it.play() }
    }

    private fun switchTab(online: Boolean) {
        isOnlineTab = online
        ui.searchBox.visibility = if (online) View.VISIBLE else View.GONE
        ui.localControls.visibility = if (online) View.GONE else View.VISIBLE
        ui.tabOnline.background = DrawerMenuUi.cardBg(if (online) "#1E1E1E" else "#0F0F0F", if (online) "#FFFFFF" else "#242424")
        ui.tabLocal.background = DrawerMenuUi.cardBg(if (!online) "#1E1E1E" else "#0F0F0F", if (!online) "#FFFFFF" else "#242424")
        if (!online) loadLocalMusic()
    }

    private fun playFromList(list: List<Track>, startIndex: Int) {
        val c = controller ?: return
        currentList = list
        ui.miniPlayer.visibility = View.VISIBLE
        val items = list.map { MediaItem.Builder().setMediaId(it.id).setUri(it.uri).build() }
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
                    fullUi.tvTitle.text = track.title
                    fullUi.tvArtist.text = track.artist
                    adapter.setActiveTrack(track.id)
                }
                override fun onIsPlayingChanged(isPlaying: Boolean) {
                    val sym = if (isPlaying) "⏸" else "▶"
                    ui.btnMiniPlay.text = sym
                    fullUi.btnPlayPause.text = sym
                }
            })
        }, MoreExecutors.directExecutor())
    }

    private fun startProgressLoop() {
        handler.postDelayed(object : Runnable {
            override fun run() {
                controller?.let { c ->
                    val dur = c.duration.coerceAtLeast(0)
                    val pos = c.currentPosition.coerceAtLeast(0)
                    if (dur > 0) {
                        fullUi.seekBar.max = dur.toInt()
                        fullUi.seekBar.progress = pos.toInt()
                        fullUi.tvCurTime.text = formatMs(pos)
                        fullUi.tvTotTime.text = formatMs(dur)
                    }
                }
                handler.postDelayed(this, 500)
            }
        }, 500)
    }

    private fun formatMs(ms: Long): String {
        val totalSec = ms / 1000
        return "%02d:%02d".format(totalSec / 60, totalSec % 60)
    }

    private fun openSleepTimer() {
        EffectsUi.showSleepTimerDialog(this) { mins ->
            sleepRunnable?.let { handler.removeCallbacks(it) }
            if (mins > 0) {
                sleepRunnable = Runnable { controller?.pause() }
                handler.postDelayed(sleepRunnable!!, mins * 60_000L)
                Toast.makeText(this, "Таймер сна: $mins мин", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Таймер отключён", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun handleMenuAction(key: String) {
        when (key) {
            "search" -> switchTab(true)
            "local" -> switchTab(false)
            "downloads" -> { switchTab(false); loadLocalMusic(onlyDownloads = true) }
            "eq", "bass" -> EffectsUi.showEqualizerDialog(this, 0)
            "sleep" -> openSleepTimer()
            "drive" -> EffectsUi.showDriveModeDialog(
                this,
                ui.tvMiniTitle.text.toString(),
                onPrev = { controller?.seekToPreviousMediaItem() },
                onPlayPause = { togglePlayPause() },
                onNext = { controller?.seekToNextMediaItem() }
            )
            "rescan" -> { switchTab(false); Toast.makeText(this, "Медиатека обновлена", Toast.LENGTH_SHORT).show() }
            "feedback" -> EffectsUi.showFeedbackDialog(this)
        }
    }
}
