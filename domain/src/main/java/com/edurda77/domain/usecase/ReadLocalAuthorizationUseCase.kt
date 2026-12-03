package com.edurda77.domain.usecase



import com.edurda77.domain.model.Authorization
import com.edurda77.domain.repository.DataStoreRepository
import kotlinx.coroutines.flow.Flow


class ReadLocalAuthorizationUseCase (
    private val dataStoreRepository: DataStoreRepository
) {
    operator fun invoke(
    ): Flow<Authorization> {
        return dataStoreRepository.getLocalAuthorization()
    }
}