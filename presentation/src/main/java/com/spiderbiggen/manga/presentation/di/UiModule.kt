package com.spiderbiggen.manga.presentation.di

import com.spiderbiggen.manga.presentation.image.ChapterImageLoaderQualifier
import com.spiderbiggen.manga.presentation.image.createChapterImageLoader
import com.spiderbiggen.manga.presentation.ui.series.chapter.list.MapChapterRowData
import com.spiderbiggen.manga.presentation.ui.series.list.MapSeriesListViewData
import com.spiderbiggen.manga.presentation.usecases.FormatAppError
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

val uiModule = module {
    factoryOf(::MapSeriesListViewData)
    factoryOf(::MapChapterRowData)
    factoryOf(::FormatAppError)
    single(ChapterImageLoaderQualifier) { createChapterImageLoader(androidContext()) }
}
