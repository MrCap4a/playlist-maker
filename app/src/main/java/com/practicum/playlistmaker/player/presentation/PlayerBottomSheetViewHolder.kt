package com.practicum.playlistmaker.player.presentation

import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.practicum.playlistmaker.R
import com.practicum.playlistmaker.mediateka.playlists.domain.entities.Playlist

class PlayerBottomSheetViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
    private val image: ImageView = itemView.findViewById(R.id.bottom_sheet_recyclerview_image_cover)
    private val playlistName: TextView = itemView.findViewById(R.id.bottom_sheet_recyclerview_playlist_name)
    private val tracksCount: TextView = itemView.findViewById(R.id.bottom_sheet_recyclerview_track_count)

    fun bind(playlist: Playlist) {
        playlistName.text = playlist.playlistName
        val count = playlist.countOfTracks
        tracksCount.text = itemView.resources.getQuantityString(R.plurals.tracks, count, count)

        Glide.with(image)
            .load(playlist.playlistCover)
            .placeholder(R.drawable.placeholder_album_cover)
            .centerCrop()
            .transform(RoundedCorners(itemView.resources.getDimensionPixelSize(R.dimen.dp4)))
            .into(image)
    }
}
