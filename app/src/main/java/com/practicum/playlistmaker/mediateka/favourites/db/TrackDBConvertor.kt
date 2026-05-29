package com.practicum.playlistmaker.mediateka.favourites.db

import com.practicum.playlistmaker.mediateka.favourites.db.entity.TrackEntity
import com.practicum.playlistmaker.search.domain.entities.Track
import com.practicum.playlistmaker.utils.EntityMapper

/**
 * Convertor class for bidirectional mapping between Track domain model and TrackEntity database model.
 * Implements the EntityMapper interface to provide consistent mapping patterns across the application.
 */
class TrackDBConvertor : EntityMapper<Track, TrackEntity> {

    /**
     * Convert domain Track model to database TrackEntity
     * Adds timestamp for when the track was added to favorites
     */
    override fun toEntity(domain: Track): TrackEntity {
        return TrackEntity(
            trackName = domain.trackName,
            artistName = domain.artistName,
            trackTime = domain.trackTime,
            artworkUrl100 = domain.artworkUrl100,
            artworkUrl60 = domain.artworkUrl60,
            trackId = domain.trackId,
            collectionName = domain.collectionName,
            releaseDate = domain.releaseDate,
            primaryGenreName = domain.primaryGenreName,
            previewUrl = domain.previewUrl,
            country = domain.country,
            timeOfAddition = System.currentTimeMillis().toString(),
        )
    }

    /**
     * Convert database TrackEntity to domain Track model
     * Marks track as being in favorites since it came from the database
     */
    override fun toDomain(entity: TrackEntity): Track {
        return Track(
            trackName = entity.trackName,
            artistName = entity.artistName,
            trackTime = entity.trackTime,
            artworkUrl100 = entity.artworkUrl100,
            artworkUrl60 = entity.artworkUrl60,
            trackId = entity.trackId,
            collectionName = entity.collectionName,
            releaseDate = entity.releaseDate,
            primaryGenreName = entity.primaryGenreName,
            previewUrl = entity.previewUrl,
            country = entity.country,
            inFavourite = true
        )
    }
}