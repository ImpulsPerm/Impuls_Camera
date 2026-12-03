package com.edurda77.domain.repository

interface ServiceRepository {
    fun isGooglePlayServicesAvailable(): Boolean
    fun getVersionName(): String?
}