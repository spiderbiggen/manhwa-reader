package com.spiderbiggen.manga.domain.usecase.home

import com.spiderbiggen.manga.domain.model.home.HomeShelves
import kotlinx.coroutines.flow.Flow

fun interface GetHomeShelves {
    operator fun invoke(): Flow<HomeShelves>
}
