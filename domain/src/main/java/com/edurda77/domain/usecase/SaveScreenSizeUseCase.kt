package com.edurda77.domain.usecase



import com.edurda77.domain.model.SizeScreen
import com.edurda77.domain.repository.DataStoreRepository


class SaveScreenSizeUseCase (
    private val dataStoreRepository: DataStoreRepository
) {
    suspend operator fun invoke(
        sizeScreen: SizeScreen
    ) {
        dataStoreRepository.setSizeScreen(sizeScreen)
    }
}