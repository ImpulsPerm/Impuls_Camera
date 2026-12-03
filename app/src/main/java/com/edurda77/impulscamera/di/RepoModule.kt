package com.edurda77.impulscamera.di

import com.edurda77.data.repository.DataStoreRepositoryImpl
import com.edurda77.data.repository.RemoteRepositoryImpl
import com.edurda77.data.repository.ServiceRepositoryImpl
import com.edurda77.data.repository.StorageRepositoryImpl
import com.edurda77.data.repository.WebSocketRepositoryImpl
import com.edurda77.domain.repository.DataStoreRepository
import com.edurda77.domain.repository.RemoteRepository
import com.edurda77.domain.repository.ServiceRepository
import com.edurda77.domain.repository.StorageRepository
import com.edurda77.domain.repository.WebSocketRepository
import com.edurda77.domain.usecase.GoogleServiceUseCase
import com.edurda77.domain.usecase.LocalAuthorizationUseCase
import com.edurda77.domain.usecase.LocalSessionUseCase
import com.edurda77.domain.usecase.LoginUseCase
import com.edurda77.domain.usecase.LogoffUseCase
import com.edurda77.domain.usecase.MonitorVideoUseCase
import com.edurda77.domain.usecase.MonitorsUseCase
import com.edurda77.domain.usecase.ReadLocalAuthorizationUseCase
import com.edurda77.domain.usecase.ReadScreenSizeUseCase
import com.edurda77.domain.usecase.RecordVideoUseCase
import com.edurda77.domain.usecase.SaveLocalAuthorizationUseCase
import com.edurda77.domain.usecase.SaveScreenSizeUseCase
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module


val repoModule = module {
    singleOf(::DataStoreRepositoryImpl) { bind<DataStoreRepository>() }
    singleOf(::RemoteRepositoryImpl) { bind<RemoteRepository>() }
    singleOf(::StorageRepositoryImpl) { bind<StorageRepository>() }
    singleOf(::ServiceRepositoryImpl) { bind<ServiceRepository>() }
    singleOf(::WebSocketRepositoryImpl) { bind<WebSocketRepository>() }

    singleOf(::LoginUseCase) { bind<LoginUseCase>() }
    singleOf(::MonitorsUseCase) { bind<MonitorsUseCase>() }
    singleOf(::LocalSessionUseCase) { bind<LocalSessionUseCase>() }
    singleOf(::MonitorVideoUseCase) { bind<MonitorVideoUseCase>() }
    singleOf(::LogoffUseCase) { bind<LogoffUseCase>() }
    singleOf(::LocalAuthorizationUseCase) { bind<LocalAuthorizationUseCase>() }
    singleOf(::ReadLocalAuthorizationUseCase) { bind<ReadLocalAuthorizationUseCase>() }
    singleOf(::SaveLocalAuthorizationUseCase) { bind<SaveLocalAuthorizationUseCase>() }
    singleOf(::RecordVideoUseCase) { bind<RecordVideoUseCase>() }
    singleOf(::ReadScreenSizeUseCase) { bind<ReadScreenSizeUseCase>() }
    singleOf(::SaveScreenSizeUseCase) { bind<SaveScreenSizeUseCase>() }
    singleOf(::GoogleServiceUseCase) { bind<GoogleServiceUseCase>() }


}