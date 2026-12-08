package com.spiderbiggen.manga.data.push

/** The ID that push messages to this installation are addressed to. */
fun interface InstallationIdSource {
    suspend fun current(): String
}
