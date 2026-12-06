package com.spiderbiggen.manga.data.source.remote

import com.spiderbiggen.manga.data.source.remote.model.user.FavoriteState
import com.spiderbiggen.manga.data.source.remote.model.user.SeriesReadState
import com.spiderbiggen.manga.data.source.remote.model.user.SourceState
import com.spiderbiggen.manga.data.source.remote.model.user.UserEntity
import com.spiderbiggen.manga.domain.model.id.SeriesId
import kotlin.time.Instant

/**
 * The signed in user and their state per series. An update returns the values the server kept
 * instead of the ones that were sent.
 */
interface UserService {
    suspend fun getSelf(): UserEntity

    suspend fun updateImage(avatar: ByteArray)

    suspend fun getFavorites(since: Instant?): Map<SeriesId, FavoriteState>

    suspend fun updateFavorites(updates: Map<SeriesId, FavoriteState>): Map<SeriesId, FavoriteState>

    suspend fun getReads(since: Instant?): List<SeriesReadState>

    suspend fun updateReads(updates: List<SeriesReadState>): List<SeriesReadState>

    suspend fun getSources(since: Instant?): Map<SeriesId, SourceState>

    suspend fun updateSources(updates: Map<SeriesId, SourceState>): Map<SeriesId, SourceState>
}
