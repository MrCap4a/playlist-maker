package com.practicum.playlistmaker.mediateka.playlists.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.practicum.playlistmaker.mediateka.playlists.data.db.entity.PlaylistEntity

@Dao
interface PlaylistsDAO {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun putPlaylist(playlist: PlaylistEntity)

    @Query("SELECT * FROM playlists ORDER BY playlistId DESC")
    suspend fun getPlaylists(): List<PlaylistEntity>

    @Query("SELECT * FROM playlists WHERE playlistId = :playlistId")
    suspend fun getPlaylist(playlistId: Long): PlaylistEntity

    @Query("DELETE FROM playlists WHERE playlistId = :playlistId")
    suspend fun delPlaylist(playlistId: Long)
}