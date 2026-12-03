package com.edurda77.domain.usecase


import com.edurda77.domain.model.LocalAuthResult
import com.edurda77.domain.repository.DataStoreRepository
import com.edurda77.domain.utils.ResultWork
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.util.Calendar


class LocalSessionUseCase (
    private val dataStoreRepository: DataStoreRepository
) {
    suspend operator fun invoke(): Flow<LocalAuthResult> {
        return flow {
            val today = Calendar.getInstance()
            today.add(Calendar.DAY_OF_MONTH, -1)
            dataStoreRepository.readAuthorization().collect { collector ->
                when (collector) {
                    is ResultWork.Error -> {
                        emit(LocalAuthResult.LocalNotSession)
                    }

                    is ResultWork.Success -> {
                        if (collector.data.authToken.isBlank() || collector.data.ke.isBlank() || collector.data.lastAuthorization <= today.timeInMillis) {
                            emit(LocalAuthResult.LocalNotSession)
                        } else {
                            emit(LocalAuthResult.LocalSession(collector.data))
                        }
                    }
                }
            }
        }
    }
}