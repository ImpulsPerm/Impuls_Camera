package com.edurda77.domain.usecase



import com.edurda77.domain.model.Authorization
import com.edurda77.domain.repository.DataStoreRepository


class SaveLocalAuthorizationUseCase (
    private val dataStoreRepository: DataStoreRepository
) {
    suspend operator fun invoke(
        email: String,
        password: String
    ) {
        dataStoreRepository.setLocalAuthorization(
            Authorization(
                email = email,
                password = password,
            )
        )
    }
}