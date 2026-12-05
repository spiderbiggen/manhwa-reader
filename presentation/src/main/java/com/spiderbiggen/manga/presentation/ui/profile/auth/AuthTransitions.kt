package com.spiderbiggen.manga.presentation.ui.profile.auth

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith

internal const val SWITCH_ANIMATION_MILLIS = 300
private const val FADE_OUT_MILLIS = 90

/** The old content is gone before the new one appears, so that their texts never overlap. */
internal fun fadeThrough(): ContentTransform =
    fadeIn(tween(SWITCH_ANIMATION_MILLIS - FADE_OUT_MILLIS, delayMillis = FADE_OUT_MILLIS))
        .togetherWith(fadeOut(tween(FADE_OUT_MILLIS)))
