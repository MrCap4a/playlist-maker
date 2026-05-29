package com.practicum.playlistmaker.mediateka.playlists.data.db

import com.practicum.playlistmaker.mediateka.playlists.data.db.entity.PlaylistEntity
import com.practicum.playlistmaker.mediateka.playlists.data.db.entity.TracksInPlaylistsEntity
import com.practicum.playlistmaker.mediateka.playlists.domain.entities.Playlist
import com.practicum.playlistmaker.search.domain.entities.Track
import com.practicum.playlistmaker.utils.EntityMapper

/**
 * Centralized convertor for playlist-related entities.
 * Provides bidirectional mapping between domain and database models.
 * Uses composition pattern to handle multiple type conversions.
 */
class PlaylistDBConvertor : EntityMapper<Playlist, PlaylistEntity> {

    /**
     * Convert Playlist domain model to database entity
     */
    override fun toEntity(domain: Playlist): PlaylistEntity {
        return PlaylistEntity(
            playlistId = domain.playlistId,
            playlistName = domain.playlistName,
            playlistDescription = domain.playlistDescription,
            playlistCover = domain.playlistCover,
            listOfTracksId = domain.listOfTracksId,
            countOfTracks = domain.countOfTracks
        )
    }

    /**
     * Convert PlaylistEntity database model to domain Playlist
     */
    override fun toDomain(entity: PlaylistEntity): Playlist {
        return Playlist(
            playlistId = entity.playlistId,
            playlistName = entity.playlistName,
            playlistDescription = entity.playlistDescription,
            playlistCover = entity.playlistCover,
            listOfTracksId = entity.listOfTracksId,
            countOfTracks = entity.countOfTracks
        )
    }

    /**
     * Convert Track domain model to TracksInPlaylistsEntity for database storage
     * Adds timestamp for when track was added to playlist
     */
    fun trackToPlaylistEntity(track: Track): TracksInPlaylistsEntity {
        return TracksInPlaylistsEntity(
            trackId = track.trackId,
            trackName = track.trackName,
            artistName = track.artistName,
            trackTime = track.trackTime,
            artworkUrl100 = track.artworkUrl100,
            artworkUrl60 = track.artworkUrl60,
            collectionName = track.collectionName,
            releaseDate = track.releaseDate,
            primaryGenreName = track.primaryGenreName,
            country = track.country,
            previewUrl = track.previewUrl,
            timeOfAddition = System.currentTimeMillis().toString()
        )
    }

    /**
     * Convert TracksInPlaylistsEntity database model to Track domain model
     */
    fun playlistEntityToTrack(entity: TracksInPlaylistsEntity): Track {
        return Track(
            trackId = entity.trackId,
            trackName = entity.trackName,
            artistName = entity.artistName,
            trackTime = entity.trackTime,
            artworkUrl100 = entity.artworkUrl100,
            artworkUrl60 = entity.artworkUrl60,
            collectionName = entity.collectionName,
            releaseDate = entity.releaseDate,
            primaryGenreName = entity.primaryGenreName,
            country = entity.country,
            previewUrl = entity.previewUrl,
        )
    }

    /**
     * Legacy map methods for backward compatibility during refactoring
     */
    @Deprecated("Use toEntity/toDomain methods from EntityMapper interface instead")
    fun map(playlist: PlaylistEntity): Playlist = toDomain(playlist)

    @Deprecated("Use toEntity/toDomain methods from EntityMapper interface instead")
    fun map(playlist: Playlist): PlaylistEntity = toEntity(playlist)

    @Deprecated("Use trackToPlaylistEntity method instead")
    fun map(track: Track): TracksInPlaylistsEntity = trackToPlaylistEntity(track)

    @Deprecated("Use playlistEntityToTrack method instead")
    fun map(track: TracksInPlaylistsEntity): Track = playlistEntityToTrack(track)
}