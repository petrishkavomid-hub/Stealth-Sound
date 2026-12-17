package com.derekstealth.sound

import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class TrackAdapter(
    private val onPlayClick: (Track, Int) -> Unit,
    private val onDownloadClick: (Track) -> Unit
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

    class VH(val root: LinearLayout, val title: TextView, val artist: TextView, val btnDown: TextView) :
        RecyclerView.ViewHolder(root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val ctx = parent.context
        val row = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(36, 26, 36, 26)
            layoutParams = RecyclerView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        val textCol = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }
        val titleTv = TextView(ctx).apply {
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            maxLines = 1
        }
        val artistTv = TextView(ctx).apply {
            textSize = 12f
            setTextColor(Color.parseColor("#888888"))
            maxLines = 1
        }
        textCol.addView(titleTv)
        textCol.addView(artistTv)

        val downloadBtn = TextView(ctx).apply {
            text = "⬇ Скачать"
            textSize = 12f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.BLACK)
            background = DrawerMenuUi.cardBg("#FFFFFF", "#FFFFFF")
            setPadding(24, 14, 24, 14)
        }

        row.addView(textCol)
        row.addView(downloadBtn)
        return VH(row, titleTv, artistTv, downloadBtn)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val track = items[position]
        val isPlaying = track.id == activeId
        holder.title.text = if (isPlaying) "▶  ${track.title}" else track.title
        holder.title.setTextColor(if (isPlaying) Color.WHITE else Color.parseColor("#E0E0E0"))
        holder.artist.text = track.artist
        holder.root.setBackgroundColor(if (isPlaying) Color.parseColor("#141414") else Color.BLACK)

        holder.btnDown.visibility = if (track.isOnline) View.VISIBLE else View.GONE
        holder.root.setOnClickListener { onPlayClick(track, position) }
        holder.btnDown.setOnClickListener { onDownloadClick(track) }
    }

    override fun getItemCount(): Int = items.size
}
