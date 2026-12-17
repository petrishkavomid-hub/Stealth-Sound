package com.derekstealth.sound

import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class TrackAdapter(
    private val onPlayClick: (Track, Int) -> Unit,
    private val onDownloadClick: (Track) -> Unit,
    private val onMoreClick: (Track) -> Unit
) : RecyclerView.Adapter<TrackAdapter.VH>() {

    private val items = mutableListOf<Track>()
    private var activeId: String? = null

    fun submitList(newItems: List<Track>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    fun setActiveTrack(id: String?) {
        activeId = id
        notifyDataSetChanged()
    }

    class VH(
        val root: LinearLayout,
        val iconBox: ImageView,
        val title: TextView,
        val artist: TextView,
        val btnDown: TextView,
        val btnMore: TextView
    ) : RecyclerView.ViewHolder(root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val ctx = parent.context
        val row = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(32, 22, 24, 22)
            layoutParams = RecyclerView.LayoutParams(-1, -2)
        }

        val iconBox = ImageView(ctx).apply {
            setImageDrawable(StealthIcons.get(ctx, "music", 20, Color.WHITE))
            background = DrawerMenuUi.cardBg("#121212", "#222222")
            setPadding(22, 22, 22, 22)
            layoutParams = LinearLayout.LayoutParams(96, 96).apply { marginEnd = 24 }
        }

        val textCol = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
        }
        val titleTv = TextView(ctx).apply {
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
            maxLines = 1
        }
        val artistTv = TextView(ctx).apply {
            textSize = 12f
            setTextColor(Color.parseColor("#888888"))
            maxLines = 1
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { topMargin = 4 }
        }
        textCol.addView(titleTv)
        textCol.addView(artistTv)

        val downloadBtn = TextView(ctx).apply {
            text = "Скачать"
            textSize = 12f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.BLACK)
            background = DrawerMenuUi.cardBg("#FFFFFF", "#FFFFFF")
            setPadding(24, 14, 24, 14)
        }

        val moreBtn = TextView(ctx).apply {
            text = "⋮"
            textSize = 22f
            setTextColor(Color.parseColor("#AAAAAA"))
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(84, 84)
        }

        row.addView(iconBox)
        row.addView(textCol)
        row.addView(downloadBtn)
        row.addView(moreBtn)
        return VH(row, iconBox, titleTv, artistTv, downloadBtn, moreBtn)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val track = items[position]
        val isPlaying = track.id == activeId
        holder.title.text = track.title
        holder.title.setTextColor(if (isPlaying) Color.WHITE else Color.parseColor("#E0E0E0"))
        holder.artist.text = track.artist
        holder.root.setBackgroundColor(if (isPlaying) Color.parseColor("#141414") else Color.BLACK)
        holder.iconBox.background = DrawerMenuUi.cardBg(
            if (isPlaying) "#242424" else "#121212",
            if (isPlaying) "#FFFFFF" else "#222222"
        )

        holder.btnDown.visibility = if (track.isOnline) View.VISIBLE else View.GONE
        holder.btnMore.visibility = if (track.isOnline) View.GONE else View.VISIBLE

        holder.root.setOnClickListener { onPlayClick(track, position) }
        holder.btnDown.setOnClickListener { onDownloadClick(track) }
        holder.btnMore.setOnClickListener { onMoreClick(track) }
    }

    override fun getItemCount(): Int = items.size
}
