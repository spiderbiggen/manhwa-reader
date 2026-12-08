package com.spiderbiggen.manga.data.source.remote.impl

import com.spiderbiggen.manga.data.source.remote.PushTokenService
import com.spiderbiggen.manga.data.source.remote.model.user.RegisterPushTokenBody
import com.spiderbiggen.manga.data.source.remote.model.user.RemovePushTokenBody
import io.ktor.client.HttpClient
import io.ktor.client.request.delete
import io.ktor.client.request.put
import io.ktor.client.request.setBody

private const val PATH = "api/v2/users/push-registration"

class PushTokenServiceImpl(private val client: HttpClient) : PushTokenService {

    override suspend fun register(token: String, refreshToken: String) {
        val _ = client.put(PATH) { setBody(RegisterPushTokenBody(token, refreshToken)) }
    }

    override suspend fun remove(token: String) {
        val _ = client.delete(PATH) { setBody(RemovePushTokenBody(token)) }
    }
}
