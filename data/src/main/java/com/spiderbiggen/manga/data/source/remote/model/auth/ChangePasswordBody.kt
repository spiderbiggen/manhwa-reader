package com.spiderbiggen.manga.data.source.remote.model.auth

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ChangePasswordBody(
    @SerialName("current_password") val currentPassword: String,
    @SerialName("new_password") val newPassword: String,
    /** The session making the change, which then stays signed in. */
    @SerialName("refresh_token") val refreshToken: String,
)
