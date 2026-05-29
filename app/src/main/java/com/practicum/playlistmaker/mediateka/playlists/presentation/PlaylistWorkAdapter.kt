package com.practicum.playlistmaker.mediateka.playlists.presentation

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.navigation.findNavController
import androidx.recyclerview.widget.RecyclerView
import com.practicum.playlistmaker.R
import com.practicum.playlistmaker.mediateka.favourites.db.TracksDBFavourites
import com.practicum.playlistmaker.search.domain.entities.Track
import com.practicum.playlistmaker.search.presentation.ui.SearchViewHolder
import com.practicum.playlistmaker.utils.BaseRecyclerAdapter
import com.practicum.playlistmaker.utils.TrackPersistenceManager
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class PlaylistWorkAdapter(
    trackList: List<Track> = emptyList(),
    private val longClickListener: LongClickListener
) :
    BaseRecyclerAdapter<Track, SearchViewHolder>(trackList.toMutableList()),
    KoinComponent {
    
    private val tracksDBFavourites: TracksDBFavourites by inject()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SearchViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.track_item, parent, false)
        return SearchViewHolder(view)
    }

    override fun onBindViewHolder(holder: SearchViewHolder, position: Int) {
        val track = getItem(position)
        holder.bind(track)

        holder.itemView.setOnClickListener {
            // Save track selection using centralized manager
            TrackPersistenceManager.saveTrackSelection(
                holder.itemView.context,
                track,
                tracksDBFavourites
            )
            // Navigate to player fragment
            holder.itemView.findNavController().navigate(R.id.moveToPlayerFragment)
        }

        holder.itemView.setOnLongClickListener {
            longClickListener.trackInPlaylistClick(track.trackId)
            true
        }
    }

    /**
     * Interface for handling long-click events on tracks
     */
    interface LongClickListener {
        fun trackInPlaylistClick(currentTrackId: String)
    }
}