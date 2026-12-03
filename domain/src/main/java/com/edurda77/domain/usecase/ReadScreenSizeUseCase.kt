package com.edurda77.domain.usecase



import com.edurda77.domain.model.SizeScreen
import com.edurda77.domain.repository.DataStoreRepository
import kotlinx.coroutines.flow.Flow


class ReadScreenSizeUseCase (
    private val dataStoreRepository: DataStoreRepository
) {
    operator fun invoke(
    ): Flow<SizeScreen> {
        return dataStoreRepository.getSizeScreen()
    }
}