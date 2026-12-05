package com.spiderbiggen.manga.data.source.remote.impl

import com.spiderbiggen.manga.data.source.remote.AppReleaseService
import com.spiderbiggen.manga.data.source.remote.model.AppReleasesEntity
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter

class AppReleaseServiceImpl(private val client: HttpClient) : AppReleaseService {

    override suspend fun getReleases(installed: String, from: String?): AppReleasesEntity =
        client
            .get("api/v1/app/releases") {
                parameter("installed", installed)
                parameter("from", from)
            }
            .body()
}
