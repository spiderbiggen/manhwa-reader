package com.spiderbiggen.manga.data.usecase.auth

import arrow.core.Either
import com.spiderbiggen.manga.data.source.remote.impl.AuthServiceImpl
import com.spiderbiggen.manga.data.source.remote.refreshSession
import com.spiderbiggen.manga.domain.model.AppError
import com.spiderbiggen.manga.domain.model.AppError.Auth.ValidationError
import com.spiderbiggen.manga.domain.usecase.user.SynchronizeWithRemote
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.plugins.auth.providers.bearer
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

private const val SESSION =
    """{"access_token":{"token":"new-access","expires_at":"2027-01-01T00:00:00Z"},""" +
        """"refresh_token":{"token":"new-refresh","expires_at":"2027-01-01T00:00:00Z"},""" +
        """"token_type":"Bearer"}"""

/** Runs the authentication use cases against responses shaped like the server's. */
class AuthApiTest {
    private val store = FakeAuthenticationStore()
    private val resetter = FakeBearerTokenResetter()
    private val sessionEnd = SessionEndFlag()
    private val requests = mutableListOf<HttpRequestData>()

    @Test
    fun `given each reason for refusing a new password when registering then it is named`() {
        val reasons =
            mapOf(
                """{"code":"length","message":null,"params":{"min":12}}""" to
                    ValidationError.Length(12, null),
                """{"code":"context","message":"based on you","params":{}}""" to
                    ValidationError.Context,
                """{"code":"pattern"}""" to ValidationError.Pattern,
                """{"code":"breached"}""" to ValidationError.Breached,
                """{"code":"unchanged"}""" to ValidationError.Unchanged,
                """{"code":"something_new","params":{"min":"?"}}""" to
                    ValidationError.Unknown("something_new"),
            )

        for ((json, expected) in reasons) {
            val error = register { refuse(HttpStatusCode.BadRequest, password(json)) }

            assertEquals(listOf(expected), (error as AppError.Auth.Invalid).password)
        }
    }

    @Test
    fun `given reasons for other fields when registering then they are kept apart`() {
        val error = register {
            refuse(
                HttpStatusCode.BadRequest,
                """{"errors":{"username":[{"code":"length","params":{"min":3,"max":20}}],""" +
                    """"email":[{"code":"email"}]}}""",
            )
        }

        error as AppError.Auth.Invalid
        assertEquals(listOf(ValidationError.Length(3, 20)), error.username)
        assertEquals(listOf(ValidationError.Unknown("email")), error.email)
        assertEquals(emptyList<ValidationError>(), error.password)
    }

    @Test
    fun `given an unreadable refusal when registering then it is only a bad request`() {
        for (body in listOf("", "nonsense", "[]", """{"errors":{}}""")) {
            val error = register { refuse(HttpStatusCode.BadRequest, body) }

            assertTrue(body, error is AppError.Remote.BadRequest)
        }
    }

    @Test
    fun `given a wait time when refused for trying too often then it is passed on`() {
        val error = login {
            respond("", HttpStatusCode.TooManyRequests, headersOf(HttpHeaders.RetryAfter, "30"))
        }

        assertEquals(30.seconds, (error as AppError.Remote.TooManyRequests).retryAfter)
    }

    @Test
    fun `given no usable wait time when refused for trying too often then there is none`() {
        for (headers in listOf(headersOf(), headersOf(HttpHeaders.RetryAfter, "soon"))) {
            val error = register { respond("", HttpStatusCode.TooManyRequests, headers) }

            assertNull((error as AppError.Remote.TooManyRequests).retryAfter)
        }
    }

    @Test
    fun `given a password that has to change when signing in then a new one signs in`() {
        store.refreshToken = null
        val handler: Handler = { request ->
            if ("new_password" in request.json()) answer(SESSION)
            else
                refuse(
                    HttpStatusCode.Forbidden,
                    password("""{"code":"change_required"}"""),
                )
        }

        val refused = login(handler = handler)
        val accepted = loginResult(newPassword = " a new passphrase ", handler = handler)

        assertTrue(refused is AppError.Auth.PasswordChangeRequired)
        assertTrue(accepted.isRight())
        assertEquals("new-refresh", store.refreshToken?.token)
        val sent = requests.last().json()
        assertEquals(" a new passphrase ", sent.text("new_password"))
        assertEquals("old password", sent.text("password"))
        assertTrue("new_password" !in requests.first().json())
    }

    @Test
    fun `given any other refusal as forbidden when signing in then it stays forbidden`() {
        val error = login { refuse(HttpStatusCode.Forbidden, "") }

        assertTrue(error is AppError.Auth.Forbidden)
    }

    @Test
    fun `given a signed in user when changing the password then this session is named`() {
        val result = changePassword { request ->
            if (request.url.encodedPath.endsWith("refresh")) answer(SESSION)
            else respond("", HttpStatusCode.NoContent)
        }

        assertTrue(result.isRight())
        assertEquals(1, resetter.resetCount)
        val sent = requests.last()
        assertEquals(HttpMethod.Patch, sent.method)
        assertEquals("Bearer new-access", sent.headers[HttpHeaders.Authorization])
        assertEquals("new-refresh", sent.json().text("refresh_token"))
        assertEquals("old password", sent.json().text("current_password"))
        assertEquals("e\u0301 new passphrase ", sent.json().text("new_password"))
    }

    @Test
    fun `given a wrong current password when changing it then it is sent once and stays signed in`() {
        val result = changePassword { request ->
            if (request.url.encodedPath.endsWith("refresh")) answer(SESSION)
            else refuse(HttpStatusCode.Unauthorized, "")
        }

        assertTrue(result.leftOrNull() is AppError.Auth.WrongPassword)
        assertEquals(listOf("refresh", "password"), requests.map { it.lastSegment() })
        assertEquals(0, store.clearCount)
    }

    @Test
    fun `given too many attempts when changing the password then the wait is passed on`() {
        val result = changePassword { request ->
            if (request.url.encodedPath.endsWith("refresh")) answer(SESSION)
            else
                respond("", HttpStatusCode.TooManyRequests, headersOf(HttpHeaders.RetryAfter, "60"))
        }

        assertEquals(
            60.seconds,
            (result.leftOrNull() as AppError.Remote.TooManyRequests).retryAfter,
        )
    }

    @Test
    fun `given an ended session when changing the password then the user is signed out`() {
        val result = changePassword { refuse(HttpStatusCode.Unauthorized, "") }

        assertTrue(result.leftOrNull() is AppError.Auth.SessionExpired)
        assertEquals(listOf("refresh"), requests.map { it.lastSegment() })
        assertEquals(1, store.clearCount)
        assertEquals(1, resetter.resetCount)
        assertTrue(sessionEnd.isPending.value)
    }

    @Test
    fun `given the server is failing when refreshing then the user stays signed in`() {
        val result = changePassword { refuse(HttpStatusCode.InternalServerError, "") }

        assertTrue(result.isLeft())
        assertEquals(0, store.clearCount)
        assertFalse(sessionEnd.isPending.value)
    }

    @Test
    fun `given an ended session when any request is refused then the user is signed out`() =
        runBlocking {
            val client = client { refuse(HttpStatusCode.Unauthorized, "") }

            val failure = runCatching { client.get("api/v1/user") }

            assertTrue(failure.exceptionOrNull() is ClientRequestException)
            assertNull(store.refreshToken)
            assertEquals(1, store.clearCount)
            assertTrue(sessionEnd.isPending.value)
        }

    @Test
    fun `given a session renewed elsewhere when refused then the newer tokens are used`() =
        runBlocking {
            val client = client { request ->
                when {
                    request.url.encodedPath.endsWith("refresh") -> {
                        store.refreshToken =
                            testSession.refreshToken.copy(token = "renewed-elsewhere")
                        refuse(HttpStatusCode.Unauthorized, "")
                    }
                    request.headers[HttpHeaders.Authorization] == "Bearer stored-access" ->
                        answer("{}")
                    else -> refuse(HttpStatusCode.Unauthorized, "")
                }
            }

            val response = client.get("api/v1/user")

            assertEquals(HttpStatusCode.OK, response.status)
            assertEquals(0, store.clearCount)
            assertFalse(sessionEnd.isPending.value)
        }

    private fun password(reason: String) = """{"errors":{"password":[$reason]}}"""

    private fun register(handler: Handler): AppError? = runBlocking {
        val register =
            RegisterImpl(
                AuthServiceImpl(client(handler)),
                store,
                FakeCurrentUserFetcher(),
                resetter,
            )
        register("reader", null, "password").leftOrNull()
    }

    private fun login(handler: Handler): AppError? =
        loginResult(newPassword = null, handler = handler).leftOrNull()

    private fun loginResult(newPassword: String?, handler: Handler) = runBlocking {
        val login =
            LoginImpl(
                AuthServiceImpl(client(handler)),
                store,
                FakeCurrentUserFetcher(),
                SynchronizeWithRemote { Either.Right(Unit) },
                resetter,
            )
        login("reader", "old password", newPassword)
    }

    private fun changePassword(handler: Handler) = runBlocking {
        val service = AuthServiceImpl(client(handler))
        val change =
            ChangePasswordImpl(
                service,
                store,
                RefreshAccessToken(service, store, resetter, sessionEnd),
            )
        change("old password", "e\u0301 new passphrase ")
    }

    private fun client(handler: Handler): HttpClient {
        val engine = MockEngine { request ->
            requests += request
            handler(request)
        }
        return HttpClient(engine) {
            expectSuccess = true
            defaultRequest {
                url("https://example.com/")
                header(HttpHeaders.ContentType, ContentType.Application.Json)
            }
            install(ContentNegotiation) {
                json(
                    Json {
                        ignoreUnknownKeys = true
                        explicitNulls = false
                    }
                )
            }
            install(Auth) {
                bearer {
                    loadTokens { BearerTokens("old-access", "refresh-token") }
                    refreshTokens { refreshSession(store, sessionEnd) }
                }
            }
        }
    }

    private fun MockRequestHandleScope.answer(body: String) =
        respond(body, HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "application/json"))

    private fun MockRequestHandleScope.refuse(status: HttpStatusCode, body: String) =
        respond(body, status, headersOf(HttpHeaders.ContentType, "application/json"))

    private fun HttpRequestData.json(): JsonObject = runBlocking {
        Json.parseToJsonElement(body.toByteArray().decodeToString()).jsonObject
    }

    private fun JsonObject.text(key: String) = getValue(key).jsonPrimitive.content

    private fun HttpRequestData.lastSegment() = url.encodedPath.substringAfterLast('/')
}

private typealias Handler = suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData
