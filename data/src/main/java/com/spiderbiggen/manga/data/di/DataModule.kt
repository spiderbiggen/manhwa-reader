package com.spiderbiggen.manga.data.di

import androidx.work.WorkManager
import coil3.SingletonImageLoader
import com.spiderbiggen.manga.data.push.PushRegistrationWorker
import com.spiderbiggen.manga.data.push.ShouldShowPushImpl
import com.spiderbiggen.manga.data.push.UpdatePushRegistration
import com.spiderbiggen.manga.data.push.WorkManagerPushRegistration
import com.spiderbiggen.manga.data.sync.SyncFailures
import com.spiderbiggen.manga.data.sync.SyncWorker
import com.spiderbiggen.manga.data.sync.WorkManagerRemoteSync
import com.spiderbiggen.manga.domain.usecase.push.SchedulePushRegistration
import com.spiderbiggen.manga.domain.usecase.push.ShouldShowPush
import com.spiderbiggen.manga.domain.usecase.remote.RemoteSync
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.workmanager.dsl.workerOf
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val dataModule = module {
    includes(networkModule, databaseModule, repositoryModule, useCaseModule)

    single { SingletonImageLoader.get(androidContext()) }
    factory { androidContext().contentResolver }

    // Remote sync
    single { WorkManager.getInstance(androidContext()) }
    singleOf(::SyncFailures)
    workerOf(::SyncWorker)
    singleOf(::WorkManagerRemoteSync) { bind<RemoteSync>() }

    // Push notifications
    factoryOf(::UpdatePushRegistration)
    factoryOf(::ShouldShowPushImpl) { bind<ShouldShowPush>() }
    workerOf(::PushRegistrationWorker)
    singleOf(::WorkManagerPushRegistration) { bind<SchedulePushRegistration>() }
}
