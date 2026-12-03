package com.edurda77.data.repository

import android.app.Application
import android.content.pm.PackageManager
import com.edurda77.domain.repository.ServiceRepository
import com.edurda77.domain.utils.GOOGLE_SERVICES

class ServiceRepositoryImpl (
    private val application: Application
) : ServiceRepository {
    override fun isGooglePlayServicesAvailable(): Boolean {
        return try {
            application.packageManager.getPackageInfo(GOOGLE_SERVICES, 0)
            true
        } catch (e: PackageManager.NameNotFoundException) {
            false
        }
    }

    override fun getVersionName(): String? {
        // val a = application.externalCacheDir?.absolutePath
        return application.packageManager.getPackageInfo(
            application.packageName,
            0
        ).versionName
    }
}