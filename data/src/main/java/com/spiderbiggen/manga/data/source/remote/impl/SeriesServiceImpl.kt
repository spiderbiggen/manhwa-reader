package com.spiderbiggen.manga.data.source.remote.impl

import com.spiderbiggen.manga.data.source.remote.SeriesService
import com.spiderbiggen.manga.data.source.remote.model.LegacyIdsEntity
import com.spiderbiggen.manga.data.source.remote.model.SeriesChapterEntity
import com.spiderbiggen.manga.data.source.remote.model.SeriesEntity
import com.spiderbiggen.manga.domain.model.id.SeriesId
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.timeout
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import kotlin.time.Instant

private const val LEGACY_IDS_TIMEOUT_MILLIS = 120_000L

class SeriesServiceImpl(private val client: HttpClient) : SeriesService {

    override suspend fun getAllSeries(since: Instant?, skipCache: Boolean): List<SeriesEntity> =
        client
            .get("api/v2/series") {
                parameter("since", since)
                if (skipCache) header("Cache-Control", "max-age=0")
            }
            .body()

    override suspend fun getSeriesChapters(
        id: SeriesId,
        since: Instant?,
        skipCache: Boolean,
    ): List<SeriesChapterEntity> =
        client
            .get("api/v2/series/${id.value}/chapters") {
                parameter("since", since)
                if (skipCache) header("Cache-Control", "max-age=0")
            }
            .body()

    override suspend fun getLegacyIds(): LegacyIdsEntity =
        client
            .get("api/v2/legacy-ids") {
                // Lists every chapter there is, which takes a while on a slow connection.
                timeout { requestTimeoutMillis = LEGACY_IDS_TIMEOUT_MILLIS }
            }
            .body()
}
