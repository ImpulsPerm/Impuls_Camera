package com.edurda77.domain.usecase

import com.edurda77.domain.repository.StorageRepository
import kotlinx.coroutines.flow.Flow


class RecordVideoUseCase (
    private val storageRepository: StorageRepository
) {
    operator fun invoke(
        url: String,
        fileName: String,
      /*  onProgress: (Int) -> Unit,
        onComplete: (Boolean) -> Unit,
        onError: (DataError.LoadFileError) -> Unit,*/
    ): Flow<Boolean>{
        /*storageRepository.saveVideoToDownloadsFolder(
            videoUri = uri,
            fileName = fileName
        )*/
        /*storageRepository.downloadFile(
            url = url,
            fileName = fileName,
            onProgress = onProgress,
            onComplete = onComplete,
            onError = onError
        )*/
        return storageRepository.downloadFileWithTray(
            url = url,
            fileName = fileName
        )
    }
}