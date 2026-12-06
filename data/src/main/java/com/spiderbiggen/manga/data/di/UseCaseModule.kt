package com.spiderbiggen.manga.data.di

import com.spiderbiggen.manga.data.source.remote.usecase.BearerTokenResetter
import com.spiderbiggen.manga.data.source.remote.usecase.CurrentUserFetcher
import com.spiderbiggen.manga.data.source.remote.usecase.FetchCurrentUser
import com.spiderbiggen.manga.data.source.remote.usecase.GetRemoteSeries
import com.spiderbiggen.manga.data.source.remote.usecase.GetRemoteSeriesChapters
import com.spiderbiggen.manga.data.source.remote.usecase.ResetBearerToken
import com.spiderbiggen.manga.data.usecase.auth.ChangePasswordImpl
import com.spiderbiggen.manga.data.usecase.auth.LoginImpl
import com.spiderbiggen.manga.data.usecase.auth.LogoutImpl
import com.spiderbiggen.manga.data.usecase.auth.RefreshAccessToken
import com.spiderbiggen.manga.data.usecase.auth.RegisterImpl
import com.spiderbiggen.manga.data.usecase.chapter.GetChapterImagesImpl
import com.spiderbiggen.manga.data.usecase.chapter.GetChapterImpl
import com.spiderbiggen.manga.data.usecase.chapter.GetOverviewChaptersImpl
import com.spiderbiggen.manga.data.usecase.chapter.GetSurroundingChaptersImpl
import com.spiderbiggen.manga.data.usecase.chapter.UpdateChaptersFromRemoteImpl
import com.spiderbiggen.manga.data.usecase.chapter.mapper.ToDomainChapter
import com.spiderbiggen.manga.data.usecase.chapter.mapper.ToLocalChapter
import com.spiderbiggen.manga.data.usecase.favorite.IsFavoriteFlowImpl
import com.spiderbiggen.manga.data.usecase.favorite.ToggleFavoriteImpl
import com.spiderbiggen.manga.data.usecase.home.GetHomeShelvesImpl
import com.spiderbiggen.manga.data.usecase.image.DecodeAvatarBitmap
import com.spiderbiggen.manga.data.usecase.image.EncodeBitmap
import com.spiderbiggen.manga.data.usecase.read.IsReadImpl
import com.spiderbiggen.manga.data.usecase.read.SetReadImpl
import com.spiderbiggen.manga.data.usecase.read.SetReadUpToChapterImpl
import com.spiderbiggen.manga.data.usecase.read.ToggleReadImpl
import com.spiderbiggen.manga.data.usecase.release.AppUpdatesImpl
import com.spiderbiggen.manga.data.usecase.release.GetChangelogImpl
import com.spiderbiggen.manga.data.usecase.remote.MigrateLegacyState
import com.spiderbiggen.manga.data.usecase.remote.UpdateStateFromRemoteImpl
import com.spiderbiggen.manga.data.usecase.series.GetOverviewSeriesImpl
import com.spiderbiggen.manga.data.usecase.series.GetSeriesImpl
import com.spiderbiggen.manga.data.usecase.series.UpdateSeriesFromRemoteImpl
import com.spiderbiggen.manga.data.usecase.series.mapper.ToDomainSeries
import com.spiderbiggen.manga.data.usecase.series.mapper.ToHomeCandidate
import com.spiderbiggen.manga.data.usecase.series.mapper.ToLocalSeries
import com.spiderbiggen.manga.data.usecase.user.GetLastSynchronizationTimeImpl
import com.spiderbiggen.manga.data.usecase.user.GetUserImpl
import com.spiderbiggen.manga.data.usecase.user.MapUserEntity
import com.spiderbiggen.manga.data.usecase.user.SynchronizeState
import com.spiderbiggen.manga.data.usecase.user.SynchronizeWithRemoteImpl
import com.spiderbiggen.manga.data.usecase.user.profile.UpdateAvatarImpl
import com.spiderbiggen.manga.domain.usecase.auth.ChangePassword
import com.spiderbiggen.manga.domain.usecase.auth.Login
import com.spiderbiggen.manga.domain.usecase.auth.Logout
import com.spiderbiggen.manga.domain.usecase.auth.Register
import com.spiderbiggen.manga.domain.usecase.chapter.GetChapter
import com.spiderbiggen.manga.domain.usecase.chapter.GetChapterImages
import com.spiderbiggen.manga.domain.usecase.chapter.GetOverviewChapters
import com.spiderbiggen.manga.domain.usecase.chapter.GetSurroundingChapters
import com.spiderbiggen.manga.domain.usecase.favorite.IsFavoriteFlow
import com.spiderbiggen.manga.domain.usecase.favorite.ToggleFavorite
import com.spiderbiggen.manga.domain.usecase.home.BuildHomeShelves
import com.spiderbiggen.manga.domain.usecase.home.BuildHomeShelvesImpl
import com.spiderbiggen.manga.domain.usecase.home.GetHomeShelves
import com.spiderbiggen.manga.domain.usecase.read.IsReadFlow
import com.spiderbiggen.manga.domain.usecase.read.SetRead
import com.spiderbiggen.manga.domain.usecase.read.SetReadUpToChapter
import com.spiderbiggen.manga.domain.usecase.read.ToggleRead
import com.spiderbiggen.manga.domain.usecase.release.AppUpdates
import com.spiderbiggen.manga.domain.usecase.release.GetChangelog
import com.spiderbiggen.manga.domain.usecase.remote.UpdateChaptersFromRemote
import com.spiderbiggen.manga.domain.usecase.remote.UpdateSeriesFromRemote
import com.spiderbiggen.manga.domain.usecase.remote.UpdateStateFromRemote
import com.spiderbiggen.manga.domain.usecase.series.GetOverviewSeries
import com.spiderbiggen.manga.domain.usecase.series.GetSeries
import com.spiderbiggen.manga.domain.usecase.user.GetLastSynchronizationTime
import com.spiderbiggen.manga.domain.usecase.user.GetUser
import com.spiderbiggen.manga.domain.usecase.user.SynchronizeWithRemote
import com.spiderbiggen.manga.domain.usecase.user.profile.UpdateAvatar
import kotlin.time.Clock
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.qualifier.named
import org.koin.dsl.bind
import org.koin.dsl.module

val useCaseModule = module {
    // UseCases
    singleOf(::LoginImpl) { bind<Login>() }
    singleOf(::RegisterImpl) { bind<Register>() }
    singleOf(::LogoutImpl) { bind<Logout>() }
    singleOf(::ChangePasswordImpl) { bind<ChangePassword>() }
    singleOf(::GetLastSynchronizationTimeImpl) { bind<GetLastSynchronizationTime>() }
    singleOf(::GetUserImpl) { bind<GetUser>() }
    singleOf(::SynchronizeWithRemoteImpl) { bind<SynchronizeWithRemote>() }
    singleOf(::UpdateAvatarImpl) { bind<UpdateAvatar>() }
    singleOf(::GetOverviewSeriesImpl) { bind<GetOverviewSeries>() }
    singleOf(::GetSeriesImpl) { bind<GetSeries>() }
    single<Clock> { Clock.System }
    singleOf(::BuildHomeShelvesImpl) { bind<BuildHomeShelves>() }
    singleOf(::GetHomeShelvesImpl) { bind<GetHomeShelves>() }
    singleOf(::GetChapterImpl) { bind<GetChapter>() }
    singleOf(::GetSurroundingChaptersImpl) { bind<GetSurroundingChapters>() }
    singleOf(::GetOverviewChaptersImpl) { bind<GetOverviewChapters>() }
    singleOf(::IsFavoriteFlowImpl) { bind<IsFavoriteFlow>() }
    singleOf(::GetChapterImagesImpl) { bind<GetChapterImages>() }
    singleOf(::ToggleFavoriteImpl) { bind<ToggleFavorite>() }
    singleOf(::IsReadImpl) { bind<IsReadFlow>() }
    singleOf(::SetReadImpl) { bind<SetRead>() }
    singleOf(::ToggleReadImpl) { bind<ToggleRead>() }
    singleOf(::SetReadUpToChapterImpl) { bind<SetReadUpToChapter>() }
    singleOf(::UpdateStateFromRemoteImpl) { bind<UpdateStateFromRemote>() }
    singleOf(::UpdateSeriesFromRemoteImpl) { bind<UpdateSeriesFromRemote>() }
    singleOf(::UpdateChaptersFromRemoteImpl) { bind<UpdateChaptersFromRemote>() }
    single { AppUpdatesImpl(get(), get(), get(named<InstalledVersion>())) } bind AppUpdates::class
    single { GetChangelogImpl(get(), get(named<InstalledVersion>())) } bind GetChangelog::class

    factoryOf(::FetchCurrentUser) { bind<CurrentUserFetcher>() }
    factoryOf(::ResetBearerToken) { bind<BearerTokenResetter>() }
    factory { MapUserEntity(get(named<BaseUrl>())) }
    factoryOf(::RefreshAccessToken)
    singleOf(::MigrateLegacyState)
    factoryOf(::SynchronizeState)
    factoryOf(::GetRemoteSeriesChapters)
    factoryOf(::GetRemoteSeries)
    factoryOf(::ToLocalChapter)
    factoryOf(::ToDomainChapter)
    factoryOf(::ToLocalSeries)
    factoryOf(::ToDomainSeries)
    factoryOf(::ToHomeCandidate)
    factoryOf(::DecodeAvatarBitmap)
    factoryOf(::EncodeBitmap)
}
