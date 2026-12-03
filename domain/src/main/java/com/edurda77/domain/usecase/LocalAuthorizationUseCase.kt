package com.edurda77.domain.usecase

import com.edurda77.domain.model.User
import com.edurda77.domain.repository.DataStoreRepository
import com.edurda77.domain.repository.RemoteRepository
import com.edurda77.domain.utils.DataError
import com.edurda77.domain.utils.ResultWork
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.util.Calendar


class LocalAuthorizationUseCase (
    private val dataStoreRepository: DataStoreRepository,
    private val remoteRepository: RemoteRepository,
) {
    operator fun invoke(): Flow<ResultWork<User, DataError>> {
        return flow {
            val today = Calendar.getInstance()
            today.add(Calendar.DAY_OF_MONTH, -1)
            dataStoreRepository.readAuthorization().collect { collector ->
                when (collector) {
                    is ResultWork.Error -> {
                        emit(ResultWork.Error(collector.error))
                    }

                    is ResultWork.Success -> {
                        if (collector.data.lastAuthorization <= today.timeInMillis) {
                            emit(
                                remoteLogin(
                                    email = collector.data.mail,
                                    password = collector.data.password
                                )
                            )
                        } else {
                            emit(ResultWork.Success(collector.data))
                        }
                    }
                }
            }
        }
    }

    private suspend fun remoteLogin(
        email: String,
        password: String
    ): ResultWork<User, DataError> {
        return when (val result = remoteRepository.onLogin(
            email = email,
            password = password
        )) {
            is ResultWork.Error -> {
                ResultWork.Error(result.error)
            }

            is ResultWork.Success -> {
                if (!result.data.ok) {
                    ResultWork.Error(DataError.UserError.USER_DISABLED)
                } else {
                    dataStoreRepository.setAuthorization(result.data)
                    ResultWork.Success(result.data)
                }
            }
        }
    }
}