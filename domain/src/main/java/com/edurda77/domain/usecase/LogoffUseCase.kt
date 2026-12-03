package com.edurda77.domain.usecase



import com.edurda77.domain.repository.DataStoreRepository
import com.edurda77.domain.utils.DataError
import com.edurda77.domain.utils.ResultWork


class LogoffUseCase (
    private val dataStoreRepository: DataStoreRepository
) {
    suspend operator fun invoke(): ResultWork<Unit, DataError.DataStore> {
        return dataStoreRepository.deleteAuthorization()
    }
}