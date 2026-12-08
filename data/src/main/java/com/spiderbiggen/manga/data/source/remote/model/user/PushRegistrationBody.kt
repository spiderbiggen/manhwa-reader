package com.spiderbiggen.manga.data.source.remote.model.user

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RegisterPushBody(
    @SerialName("installation_id") val installationId: String,
    @SerialName("refresh_token") val refreshToken: String,
)

@Serializable data class RemovePushBody(@SerialName("installation_id") val installationId: String)
