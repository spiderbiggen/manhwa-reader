package com.spiderbiggen.manga.data.source.remote.model

import kotlin.time.Instant
import kotlinx.serialization.Contextual
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AppReleasesEntity(
    val latest: AppReleaseEntity? = null,
    @SerialName("update_available") val updateAvailable: Boolean,
    val releases: List<AppReleaseEntity> = emptyList(),
)

@Serializable
data class AppReleaseEntity(
    val version: String,
    @Contextual @SerialName("published_at") val publishedAt: Instant,
    val url: String,
    @SerialName("apk_url") val apkUrl: String? = null,
    /** Not part of `latest`. */
    val changes: List<ReleaseChangeEntity> = emptyList(),
)

@Serializable data class ReleaseChangeEntity(val kind: String, val summary: String)
