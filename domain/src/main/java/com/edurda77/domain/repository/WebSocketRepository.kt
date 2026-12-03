package com.edurda77.domain.repository

import com.edurda77.domain.model.Message
import com.edurda77.domain.utils.DataError
import com.edurda77.domain.utils.ResultWork
import kotlinx.coroutines.flow.Flow

interface WebSocketRepository {
    fun closeWebSocket()
    suspend fun getLiveData(
        auth: String,
        ke: String,
        uid:String,
    ): Flow<ResultWork<Message, DataError.Network>>
}