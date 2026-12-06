package com.spiderbiggen.manga.presentation.ui.series.chapter.list

import com.spiderbiggen.manga.domain.model.chapter.ChapterForOverview
import com.spiderbiggen.manga.presentation.ui.series.chapter.list.model.ChapterRowData
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.format
import kotlinx.datetime.format.DateTimeFormat
import kotlinx.datetime.format.MonthNames
import kotlinx.datetime.format.Padding
import kotlinx.datetime.format.char
import kotlinx.datetime.toLocalDateTime

class MapChapterRowData {
    operator fun invoke(value: ChapterForOverview): ChapterRowData =
        with(value) {
            // TODO: Update domain model with optional release date
            val formattedDate =
                chapter.date?.format(dateFormat)
                    ?: chapter.updatedAt
                        .toLocalDateTime(TimeZone.currentSystemDefault())
                        .date
                        .format(dateFormat)
            ChapterRowData(
                id = chapter.id,
                index = chapter.index,
                subIndex = chapter.subIndex,
                title = chapter.title,
                date = formattedDate,
                isRead = isRead,
            )
        }

    private companion object {
        private val dateFormat: DateTimeFormat<LocalDate> = LocalDate.Format {
            monthName(MonthNames.ENGLISH_FULL)
            char(' ')
            day(Padding.NONE)
            char(' ')
            year(Padding.NONE)
        }
    }
}
