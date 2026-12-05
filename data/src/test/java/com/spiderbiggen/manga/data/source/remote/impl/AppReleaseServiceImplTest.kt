package com.spiderbiggen.manga.data.source.remote.impl

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.HttpRequestData
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

private const val BODY =
    """{"latest":{"version":"1.35.0","published_at":"2026-12-04T10:00:00Z",""" +
        """"url":"https://example.com/r","apk_url":"https://example.com/a.apk"},""" +
        """"update_available":true,"releases":[{"version":"1.35.0",""" +
        """"published_at":"2026-12-04T10:00:00Z","url":"https://example.com/r",""" +
        """"changes":[{"kind":"fix","summary":"Fixed it"}]}]}"""

class AppReleaseServiceImplTest {
    private val requests = mutableListOf<HttpRequestData>()
    private val service =
        AppReleaseServiceImpl(
            HttpClient(
                MockEngine { request ->
                    requests += request
                    respond(
                        BODY,
                        headers =
                            headersOf(
                                HttpHeaders.ContentType,
                                ContentType.Application.Json.toString(),
                            ),
                    )
                }
            ) {
                install(ContentNegotiation) {
                    json(
                        Json {
                            ignoreUnknownKeys = true
                            explicitNulls = false
                        }
                    )
                }
                defaultRequest { url("https://example.com/") }
            }
        )

    @Test
    fun `given a response when requested then it is decoded`() = runBlocking {
        val releases = service.getReleases("1.34.0")

        assertTrue(releases.updateAvailable)
        assertEquals("https://example.com/a.apk", releases.latest?.apkUrl)
        assertEquals("fix", releases.releases.single().changes.single().kind)
    }

    @Test
    fun `given only the installed version when requested then no from is sent`() = runBlocking {
        val _ = service.getReleases("1.34.0")

        val url = requests.single().url
        assertEquals("/api/v1/app/releases", url.encodedPath)
        assertEquals("1.34.0", url.parameters["installed"])
        assertNull(url.parameters["from"])
    }

    @Test
    fun `given a from version when requested then it is sent`() = runBlocking {
        val _ = service.getReleases("1.34.0", from = "0.0.0")

        assertEquals("0.0.0", requests.single().url.parameters["from"])
    }
}
