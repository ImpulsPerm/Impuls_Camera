package com.edurda77.domain.repository

import com.edurda77.domain.model.Monitor
import com.edurda77.domain.model.User
import com.edurda77.domain.model.Video
import com.edurda77.domain.utils.DataError
import com.edurda77.domain.utils.ResultWork


interface RemoteRepository {
    suspend fun onLogin(email: String, password: String): ResultWork<User, DataError.Network>
    suspend fun getMonitors(
        token: String,
        group: String
    ): ResultWork<List<Monitor>, DataError.Network>

    suspend fun getMonitorVideosByDate(
        token: String,
        group: String,
        monitor: String,
        start: String,
        end: String
    ): ResultWork<List<Video>, DataError.Network>
}