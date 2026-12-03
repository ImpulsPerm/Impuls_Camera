package com.edurda77.domain.repository

import com.edurda77.domain.model.Authorization
import com.edurda77.domain.model.SizeScreen
import com.edurda77.domain.model.User
import com.edurda77.domain.utils.DataError
import com.edurda77.domain.utils.ResultWork
import kotlinx.coroutines.flow.Flow

interface DataStoreRepository {
    suspend fun setAuthorization(user: User)
    fun readAuthorization(): Flow<ResultWork<User, DataError.DataStore>>
    suspend fun deleteAuthorization():ResultWork<Unit, DataError.DataStore>
    suspend fun setLocalAuthorization(authorization: Authorization)
    fun getLocalAuthorization(): Flow<Authorization>
    suspend fun setSizeScreen(sizeScreen: SizeScreen)
    fun getSizeScreen(): Flow<SizeScreen>
    suspend fun setIsRow(isRow: Boolean)
    fun getIsRow(): Flow<Boolean>
    suspend fun setLastGroup(groupName: String)
    fun getLastGroup(): Flow<String>
    suspend fun removeLastGroup()
    suspend fun readStateAuthorization(): User
}