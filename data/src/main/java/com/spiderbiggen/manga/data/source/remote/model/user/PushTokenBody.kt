package com.spiderbiggen.manga.data.source.remote.model.user

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RegisterPushTokenBody(
    @SerialName("installation_id") val installationId: String,
    @SerialName("refresh_token") val refreshToken: String,
)

@Serializable
data class RemovePushTokenBody(@SerialName("installation_id") val installationId: String)
