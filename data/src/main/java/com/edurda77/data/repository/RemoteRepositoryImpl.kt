package com.edurda77.data.repository

import com.edurda77.data.handler.handleResponse
import com.edurda77.data.mapper.convertToMonitors
import com.edurda77.data.mapper.convertToUser
import com.edurda77.data.mapper.convertToVideos
import com.edurda77.data.remote.api.ApiCamera
import com.edurda77.domain.model.Monitor
import com.edurda77.domain.model.User
import com.edurda77.domain.model.Video
import com.edurda77.domain.repository.RemoteRepository
import com.edurda77.domain.utils.DataError
import com.edurda77.domain.utils.ResultWork
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class RemoteRepositoryImpl (
    private val apiCamera: ApiCamera
) : RemoteRepository {

    override suspend fun onLogin(
        email: String,
        password: String
    ): ResultWork<User, DataError.Network> {
        return withContext(Dispatchers.IO) {
            handleResponse {
                val result = apiCamera.onLogin(
                    email = email,
                    password = password
                )
                result.convertToUser(password = password)
            }
        }
    }

    override suspend fun getMonitors(
        token: String,
        group: String
    ): ResultWork<List<Monitor>, DataError.Network> {
        return withContext(Dispatchers.IO) {
            handleResponse {
                val result = apiCamera.getMonitors(
                    token = token,
                    group = group
                )
                result.convertToMonitors()
            }
        }
    }

    override suspend fun getMonitorVideosByDate(
        token: String,
        group: String,
        monitor: String,
        start: String,
        end: String,
    ): ResultWork<List<Video>, DataError.Network> {
        return withContext(Dispatchers.IO) {
            handleResponse {
                val result = apiCamera.getMonitorVideosByDate(
                    token = token,
                    group = group,
                    monitor = monitor,
                    start = start,
                    end = end
                )
                result.convertToVideos()
            }
        }
    }
}