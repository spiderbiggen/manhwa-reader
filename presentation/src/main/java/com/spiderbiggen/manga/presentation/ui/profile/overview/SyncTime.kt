package com.spiderbiggen.manga.presentation.ui.profile.overview

import kotlin.time.Instant
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.format
import kotlinx.datetime.format.DayOfWeekNames
import kotlinx.datetime.format.MonthNames
import kotlinx.datetime.format.Padding
import kotlinx.datetime.format.char
import kotlinx.datetime.toLocalDateTime

private val timeFormat = LocalDateTime.Format {
    hour()
    char(':')
    minute()
}

private val dateTimeFormat = LocalDateTime.Format {
    dayOfWeek(DayOfWeekNames.ENGLISH_ABBREVIATED)
    chars(", ")
    monthName(MonthNames.ENGLISH_FULL)
    char(' ')
    day(Padding.NONE)
    chars(", ")
    year(Padding.NONE)
    char(' ')
    hour()
    char(':')
    minute()
}

/** When something happened, leaving out the date if that is today. */
internal fun formatSyncTime(time: Instant, now: Instant, zone: TimeZone): String {
    val local = time.toLocalDateTime(zone)
    return if (local.date == now.toLocalDateTime(zone).date) {
        "today at ${local.format(timeFormat)}"
    } else {
        local.format(dateTimeFormat)
    }
}
