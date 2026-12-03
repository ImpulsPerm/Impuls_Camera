package com.edurda77.impulscamera

import android.app.Application
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.graphics.Color
import com.edurda77.domain.utils.PRIMARY_CHANNEL
import com.edurda77.download_install.utils.DOWNLOAD_UPDATE_CHANNEL
import com.edurda77.impulscamera.di.baseModule
import com.edurda77.impulscamera.di.downloadUpdateModule
import com.edurda77.impulscamera.di.repoModule
import com.edurda77.impulscamera.di.viewModelModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.androidx.workmanager.koin.workManagerFactory
import org.koin.core.context.startKoin

class App: Application() {
    override fun onCreate() {
        super.onCreate()
        registerChannel2()
        startKoin {
            androidLogger()
            androidContext(this@App)
            modules(
                baseModule, repoModule, viewModelModule, downloadUpdateModule
            )
            workManagerFactory()
        }
        //setupWorkManagerFactory()
    }

    private fun registerChannel2() {
        val channel = NotificationChannel(
            PRIMARY_CHANNEL, DOWNLOAD_UPDATE_CHANNEL, NotificationManager.IMPORTANCE_LOW
        )
        channel.lightColor = Color.BLUE
        channel.lockscreenVisibility = Notification.VISIBILITY_SECRET
        (getSystemService(NOTIFICATION_SERVICE) as NotificationManager).createNotificationChannel(channel)
    }
}