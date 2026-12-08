package com.spiderbiggen.manga.presentation.ui.series.chapter.reader

import android.util.Log
import androidx.lifecycle.ViewModel
import arrow.core.Either
import com.spiderbiggen.manga.domain.model.chapter.SurroundingChapters
import com.spiderbiggen.manga.domain.usecase.chapter.GetChapter
import com.spiderbiggen.manga.domain.usecase.chapter.GetChapterImages
import com.spiderbiggen.manga.domain.usecase.chapter.GetSurroundingChapters
import com.spiderbiggen.manga.domain.usecase.favorite.IsFavoriteFlow
import com.spiderbiggen.manga.domain.usecase.favorite.ToggleFavorite
import com.spiderbiggen.manga.domain.usecase.read.SetRead
import com.spiderbiggen.manga.domain.usecase.read.SetReadUpToChapter
import com.spiderbiggen.manga.presentation.extensions.defaultScope
import com.spiderbiggen.manga.presentation.extensions.launchDefault
import com.spiderbiggen.manga.presentation.extensions.suspended
import com.spiderbiggen.manga.presentation.ui.series.chapter.reader.navigation.SeriesChapterReaderRoute
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn

private const val TAG = "SeriesChapterReaderViewModel"
private const val UNKNOWN_ERROR_MESSAGE = "Unknown error"

class SeriesChapterReaderViewModel(
    navKey: SeriesChapterReaderRoute,
    private val getChapter: GetChapter,
    private val getSurroundingChapters: GetSurroundingChapters,
    private val getChapterImages: GetChapterImages,
    private val isFavorite: IsFavoriteFlow,
    private val toggleFavorite: ToggleFavorite,
    private val setRead: SetRead,
    private val setReadUpToChapter: SetReadUpToChapter,
) : ViewModel() {

    private val seriesId = navKey.seriesId
    private val chapterId = navKey.chapterId

    private val surroundingChapters = MutableStateFlow(SurroundingChapters())
    private val chapterImages = MutableStateFlow<ImmutableList<String>>(persistentListOf())
    private val chapterImagesError = MutableStateFlow<String?>(null)

    val state: StateFlow<SeriesChapterReaderScreenState> =
        screenStateFlow()
            .onStart { onStart() }
            .stateIn(
                defaultScope,
                started = SharingStarted.WhileSubscribed(500),
                initialValue = SeriesChapterReaderScreenState.Loading(null),
            )

    private suspend fun onStart() {
        launchDefault {
            when (val images = getChapterImages(chapterId)) {
                is Either.Right -> {
                    chapterImagesError.emit(null)
                    chapterImages.emit(images.value)
                }
                is Either.Left -> {
                    chapterImagesError.emit(images.value.message ?: UNKNOWN_ERROR_MESSAGE)
                }
            }
        }
        launchDefault {
            when (val surrounding = getSurroundingChapters(chapterId)) {
                is Either.Right -> surroundingChapters.emit(surrounding.value)
                is Either.Left -> Log.e(TAG, "failed to get surrounding chapters")
            }
        }
    }

    private fun getChapterState(): Flow<Pair<String, Boolean>?> =
        getChapter(chapterId).map { chapterState ->
            chapterState?.let { chapterState.chapter.displayTitle() to chapterState.isRead }
        }

    private fun screenStateFlow() =
        combine(
            getChapterState(),
            isFavorite(seriesId),
            surroundingChapters,
            chapterImages,
            chapterImagesError,
        ) { chapterState, isFavorite, surrounding, images, imageError ->
            imageError?.let {
                return@combine SeriesChapterReaderScreenState.Error(it)
            }
            val (title, isRead) =
                chapterState ?: return@combine SeriesChapterReaderScreenState.Loading(null)
            return@combine when {
                images.isEmpty() -> SeriesChapterReaderScreenState.Loading(title)

                else ->
                    SeriesChapterReaderScreenState.Ready(
                        title = title,
                        surrounding = surrounding,
                        isFavorite = isFavorite,
                        images = images,
                        isRead = isRead,
                    )
            }
        }

    fun toggleFavorite() = suspended {
        val _ = toggleFavorite(seriesId)
    }

    fun updateReadState() = suspended {
        val _ = setRead(chapterId, true)
    }

    fun setReadUpToHere() = suspended {
        val _ = setReadUpToChapter(chapterId)
    }
}
