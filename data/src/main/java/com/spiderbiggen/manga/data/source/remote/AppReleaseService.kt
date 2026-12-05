package com.spiderbiggen.manga.data.source.remote

import com.spiderbiggen.manga.data.source.remote.model.AppReleasesEntity

interface AppReleaseService {
    /**
     * The releases newer than [from], or newer than [installed] without it.
     *
     * [installed] and [from] are semantic versions.
     */
    suspend fun getReleases(installed: String, from: String? = null): AppReleasesEntity
}
