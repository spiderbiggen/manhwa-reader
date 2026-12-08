package com.spiderbiggen.manga.data.source.remote.model.user

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RegisterPushTokenBody(
    val token: String,
    @SerialName("refresh_token") val refreshToken: String,
)

@Serializable data class RemovePushTokenBody(val token: String)
