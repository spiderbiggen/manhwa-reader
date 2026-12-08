package com.spiderbiggen.manga.data.source.remote.impl

import com.spiderbiggen.manga.data.source.remote.PushRegistrationService
import com.spiderbiggen.manga.data.source.remote.model.user.RegisterPushBody
import com.spiderbiggen.manga.data.source.remote.model.user.RemovePushBody
import io.ktor.client.HttpClient
import io.ktor.client.request.delete
import io.ktor.client.request.put
import io.ktor.client.request.setBody

private const val PATH = "api/v2/users/push-registration"

class PushRegistrationServiceImpl(private val client: HttpClient) : PushRegistrationService {

    override suspend fun register(installationId: String, refreshToken: String) {
        val _ = client.put(PATH) { setBody(RegisterPushBody(installationId, refreshToken)) }
    }

    override suspend fun remove(installationId: String) {
        val _ = client.delete(PATH) { setBody(RemovePushBody(installationId)) }
    }
}
