package com.spiderbiggen.manga.data.source.local.room.model.series

import androidx.room3.ColumnInfo
import androidx.room3.Embedded

data class LocalSeriesWithFavoriteStatus(
    @Embedded val series: LocalSeriesEntity,
    @ColumnInfo("is_favorite") val isFavorite: Boolean,
)
