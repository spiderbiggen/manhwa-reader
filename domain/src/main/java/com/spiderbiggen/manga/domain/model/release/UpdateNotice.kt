package com.spiderbiggen.manga.domain.model.release

/** What the app tells the user about its own version. */
sealed interface UpdateNotice {
    /** A newer version than the installed one can be downloaded. */
    data class Available(val version: String, val url: String, val apkUrl: String?) : UpdateNotice

    /** The installed version is newer than the one the user last looked at. */
    data class Updated(val version: String) : UpdateNotice
}
