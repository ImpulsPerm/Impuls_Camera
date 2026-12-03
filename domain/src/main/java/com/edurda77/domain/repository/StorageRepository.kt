package com.edurda77.domain.repository

import com.edurda77.domain.utils.DataError
import kotlinx.coroutines.flow.Flow

interface StorageRepository {

    suspend fun saveVideoToDownloadsFolder(
        videoUri: String,
        fileName: String)/*: Flow<ResultWork<ByteArray, DataError.LoadFileError>>*/

    fun downloadFile(
        url: String,
        fileName: String,
        onProgress: (Int) -> Unit,
        onComplete: (Boolean) -> Unit,
        onError: (DataError.LoadFileError) -> Unit,
    )

    fun downloadFileWithTray(
        url: String,
        fileName: String,): Flow <Boolean>
}