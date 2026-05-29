package com.practicum.playlistmaker.utils

import android.content.Context
import android.content.SharedPreferences
import com.practicum.playlistmaker.mediateka.favourites.db.TracksDBFavourites
import com.practicum.playlistmaker.search.data.storage.SearchStorageImpl
import com.practicum.playlistmaker.search.domain.entities.Track
import com.practicum.playlistmaker.utils.Constants.Companion.PLAYLISTMAKER_SHAREDPREFS
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Utility class for managing track persistence operations.
 * Centralizes track saving logic that was previously duplicated across multiple adapters.
 *
 * This class handles:
 * - Saving track selection to shared preferences
 * - Managing track history
 * - Coordinating with favorites database
 */
object TrackPersistenceManager {

    /**
     * Save selected track to persistence layer
     * @param context The Android context
     * @param track The track to save
     * @param tracksDatabase The favorites database instance
     */
    fun saveTrackSelection(
        context: Context,
        track: Track,
        tracksDatabase: TracksDBFavourites
    ) {
        val sharedPrefs: SharedPreferences = context.getSharedPreferences(
            PLAYLISTMAKER_SHAREDPREFS,
            Context.MODE_PRIVATE
        )
        
        CoroutineScope(Dispatchers.IO).launch {
            SearchStorageImpl(sharedPrefs, tracksDatabase).saveData(track)
        }
    }

    /**
     * Asynchronously save track to the database
     * @param context The Android context
     * @param track The track to save
     * @param tracksDatabase The favorites database instance
     * @param onComplete Optional callback when save is complete
     */
    fun saveTrackAsync(
        context: Context,
        track: Track,
        tracksDatabase: TracksDBFavourites,
        onComplete: (() -> Unit)? = null
    ) {
        CoroutineScope(Dispatchers.IO).launch {
            SearchStorageImpl(
                context.getSharedPreferences(PLAYLISTMAKER_SHAREDPREFS, Context.MODE_PRIVATE),
                tracksDatabase
            ).saveData(track)
            onComplete?.invoke()
        }
    }
}
