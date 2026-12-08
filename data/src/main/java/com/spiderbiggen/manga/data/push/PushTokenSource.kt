package com.spiderbiggen.manga.data.push

/** The token that push messages to this installation are addressed to. */
fun interface PushTokenSource {
    suspend fun current(): String
}
