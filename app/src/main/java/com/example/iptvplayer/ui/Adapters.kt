package com.example.iptvplayer.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.iptvplayer.data.Entry
import com.example.iptvplayer.data.Playlist
import com.example.iptvplayer.databinding.ItemRowBinding

class RowHolder(val b: ItemRowBinding) : RecyclerView.ViewHolder(b.root)

class PlaylistAdapter(
    private val onClick: (Playlist) -> Unit,
    private val onLongClick: (Playlist) -> Unit
) : ListAdapter<Playlist, RowHolder>(Diff) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RowHolder =
        RowHolder(ItemRowBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: RowHolder, position: Int) {
        val p = getItem(position)
        holder.b.title.text = p.name
        holder.b.subtitle.text = "${p.itemCount} itens"
        holder.b.logo.visibility = View.GONE
        holder.b.root.setOnClickListener { onClick(p) }
        holder.b.root.setOnLongClickListener { onLongClick(p); true }
    }

    object Diff : DiffUtil.ItemCallback<Playlist>() {
        override fun areItemsTheSame(a: Playlist, b: Playlist) = a.id == b.id
        override fun areContentsTheSame(a: Playlist, b: Playlist) = a == b
    }
}

class EntryAdapter(
    private val onClick: (Entry) -> Unit
) : ListAdapter<Entry, RowHolder>(Diff) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RowHolder =
        RowHolder(ItemRowBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: RowHolder, position: Int) {
        val e = getItem(position)
        holder.b.title.text = e.name
        holder.b.subtitle.text = e.groupTitle ?: ""
        holder.b.logo.visibility = View.VISIBLE
        if (e.logo.isNullOrBlank()) {
            holder.b.logo.setImageDrawable(null)
        } else {
            holder.b.logo.load(e.logo) { crossfade(true) }
        }
        holder.b.root.setOnClickListener { onClick(e) }
    }

    object Diff : DiffUtil.ItemCallback<Entry>() {
        override fun areItemsTheSame(a: Entry, b: Entry) = a.id == b.id
        override fun areContentsTheSame(a: Entry, b: Entry) = a == b
    }
}
