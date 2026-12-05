package com.spiderbiggen.manga.data.source.remote.impl

import com.spiderbiggen.manga.data.source.remote.AuthService
import com.spiderbiggen.manga.data.source.remote.model.auth.ChangePasswordBody
import com.spiderbiggen.manga.data.source.remote.model.auth.LoginBody
import com.spiderbiggen.manga.data.source.remote.model.auth.RefreshTokenBody
import com.spiderbiggen.manga.data.source.remote.model.auth.RegisterBody
import com.spiderbiggen.manga.data.source.remote.model.auth.SessionResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.auth.AuthCircuitBreaker
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse

class AuthServiceImpl(private val client: HttpClient) : AuthService {

    override suspend fun register(body: RegisterBody): SessionResponse =
        post("api/v1/auth/register") { setBody(body) }.body()

    override suspend fun login(body: LoginBody): SessionResponse =
        post("api/v1/auth/login") { setBody(body) }.body()

    override suspend fun refresh(body: RefreshTokenBody): SessionResponse =
        post("api/v1/auth/refresh") { setBody(body) }.body()

    override suspend fun logout(body: RefreshTokenBody) {
        val _ = post("api/v1/auth/logout") { setBody(body) }
    }

    override suspend fun changePassword(body: ChangePasswordBody, accessToken: String) {
        val _ =
            client.patch("api/v1/auth/password") {
                withoutRenewal()
                bearerAuth(accessToken)
                setBody(body)
            }
    }

    private suspend fun post(path: String, block: HttpRequestBuilder.() -> Unit): HttpResponse =
        client.post(path) {
            withoutRenewal()
            block()
        }

    /**
     * Refusals by these endpoints are about what was sent. Renewing the access token and sending it
     * again wouldn't help, and would count a wrong password twice.
     */
    private fun HttpRequestBuilder.withoutRenewal() {
        attributes.put(AuthCircuitBreaker, Unit)
    }
}
