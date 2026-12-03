package com.edurda77.impulscamera.di


import com.edurda77.camera_screen.CameraViewModel
import com.edurda77.list_camers_screen.MonitorsViewModel
import com.edurda77.login_screen.LoginViewModel
import com.edurda77.splash.SplashViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val viewModelModule = module {
    viewModelOf(::CameraViewModel)
    viewModelOf(::MonitorsViewModel)
    viewModelOf(::LoginViewModel)
    viewModelOf(::SplashViewModel)
}