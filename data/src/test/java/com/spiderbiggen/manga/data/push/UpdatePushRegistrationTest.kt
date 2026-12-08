package com.spiderbiggen.manga.data.push

import arrow.core.Either
import arrow.core.right
import com.spiderbiggen.manga.data.source.remote.impl.PushTokenServiceImpl
import com.spiderbiggen.manga.data.source.remote.refreshSession
import com.spiderbiggen.manga.data.usecase.auth.FakeSessionStore
import com.spiderbiggen.manga.data.usecase.auth.SessionEndFlag
import com.spiderbiggen.manga.domain.model.AppError
import com.spiderbiggen.manga.domain.usecase.push.PushNotificationSettings
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.plugins.auth.providers.bearer
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.client.request.header
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

private const val SESSION =
    """{"access_token":{"token":"new-access","expires_at":"2027-01-01T00:00:00Z"},""" +
        """"refresh_token":{"token":"refresh-token","expires_at":"2027-01-01T00:00:00Z"},""" +
        """"token_type":"Bearer"}"""

private class FakeSettings : PushNotificationSettings {
    override val enabled = MutableStateFlow(true)

    override suspend fun setEnabled(enabled: Boolean): Either<AppError, Unit> {
        this.enabled.value = enabled
        return Unit.right()
    }
}

class UpdatePushRegistrationTest {
    private val store = FakeSessionStore()
    private val settings = FakeSettings()
    private val requests = mutableListOf<HttpRequestData>()
    private var pushToken = "push-token"
    private var permitted = true

    @Test
    fun `given a signed in user when updated then the token of the session is registered`() {
        val result = update { noContent() }

        assertTrue(result.isRight())
        assertEquals(
            listOf("""PUT {"installation_id":"push-token","refresh_token":"refresh-token"}"""),
            sent(),
        )
        assertEquals("/api/v2/users/push-registration", requests.single().url.encodedPath)
    }

    @Test
    fun `given the token was rotated when updated then the new one is registered`() {
        pushToken = "rotated"

        val _ = update { noContent() }

        assertEquals(
            listOf("""PUT {"installation_id":"rotated","refresh_token":"refresh-token"}"""),
            sent(),
        )
    }

    @Test
    fun `given signed out when updated then nothing is sent`() {
        store.refreshToken = null

        val result = update { noContent() }

        assertTrue(result.isRight())
        assertEquals(emptyList<String>(), sent())
    }

    @Test
    fun `given notifications are turned off when updated then the token is removed`() {
        settings.enabled.value = false

        val result = update { noContent() }

        assertTrue(result.isRight())
        assertEquals(listOf("""DELETE {"installation_id":"push-token"}"""), sent())
    }

    @Test
    fun `given notifications are turned back on when updated then the token is registered`() {
        settings.enabled.value = false
        val _ = update { noContent() }
        settings.enabled.value = true

        val _ = update { noContent() }

        assertEquals(listOf(HttpMethod.Delete, HttpMethod.Put), requests.map { it.method })
    }

    @Test
    fun `given Android does not allow notifications when updated then the token is removed`() {
        permitted = false

        val result = update { noContent() }

        assertTrue(result.isRight())
        assertEquals(listOf("""DELETE {"installation_id":"push-token"}"""), sent())
    }

    @Test
    fun `given the access token expired when updated then it is renewed and sent again`() {
        val result = update { request ->
            when {
                request.url.encodedPath.endsWith("/auth/refresh") ->
                    respond(SESSION, HttpStatusCode.OK, jsonHeaders)
                request.headers[HttpHeaders.Authorization] == "Bearer new-access" -> noContent()
                else -> respond("", HttpStatusCode.Unauthorized)
            }
        }

        assertTrue(result.isRight())
        assertEquals(
            """PUT {"installation_id":"push-token","refresh_token":"refresh-token"}""",
            sent().last(),
        )
        assertEquals(0, store.clearCount)
    }

    @Test
    fun `given the server lacks the endpoint when updated then the failure is returned`() {
        val result = update { respond("", HttpStatusCode.NotFound) }

        assertTrue(result.leftOrNull() is AppError.Remote.NotFound)
        assertEquals(0, store.clearCount)
    }

    @Test
    fun `given the token is refused when updated then it is a bad request`() {
        val result = update { respond("", HttpStatusCode.BadRequest) }

        assertTrue(result.leftOrNull() is AppError.Remote.BadRequest)
    }

    private fun update(
        handler: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData
    ) = runBlocking {
        val engine = MockEngine { request ->
            requests += request
            handler(request)
        }
        val client =
            HttpClient(engine) {
                expectSuccess = true
                defaultRequest {
                    url("https://example.com/")
                    header(HttpHeaders.ContentType, ContentType.Application.Json)
                }
                // As the app reads responses, which may hold more than it knows.
                install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
                install(Auth) {
                    bearer {
                        loadTokens { BearerTokens("old-access", "refresh-token") }
                        refreshTokens { refreshSession(store, SessionEndFlag()) }
                    }
                }
            }
        UpdatePushRegistration(
                PushTokenServiceImpl(client),
                store,
                settings,
                PushTokenSource { pushToken },
                NotificationPermission { permitted },
            )
            .invoke()
    }

    private val jsonHeaders = headersOf(HttpHeaders.ContentType, "application/json")

    private fun MockRequestHandleScope.noContent() = respond("", HttpStatusCode.NoContent)

    private fun HttpRequestData.text(): String = runBlocking { body.toByteArray().decodeToString() }

    private fun sent() =
        requests
            .filter { it.url.encodedPath.endsWith("push-registration") }
            .map { "${it.method.value} ${it.text()}" }
}
