package com.edurda77.data.repository

import android.annotation.SuppressLint
import android.app.Application
import android.app.DownloadManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Environment
import androidx.core.app.NotificationCompat
import com.edurda77.domain.repository.StorageRepository
import com.edurda77.domain.utils.DataError
import com.edurda77.domain.utils.MP4
import com.edurda77.splash.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import androidx.core.net.toUri

private const val CHANNEL_ID = "channel_0"
private const val DOWNLOAD = "Загрузка"

class StorageRepositoryImpl (
    private val application: Application
) : StorageRepository {

    private val builder = NotificationCompat.Builder(application, CHANNEL_ID)
        .setSmallIcon(R.drawable.logo)
        .setPriority(NotificationCompat.PRIORITY_HIGH)

    override suspend fun saveVideoToDownloadsFolder(
        videoUri: String,
        fileName: String
    )/*: Flow<ResultWork<ByteArray, DataError.LoadFileError>>*/ {
        return withContext(Dispatchers.IO) {
            try {
                val downloadDir =
                    Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                val outputFile = File(downloadDir, "${fileName}.$MP4")
                val url = URL(videoUri)
                val connection = url.openConnection() as HttpURLConnection
                connection.requestMethod = "GET"
                val length = connection.getHeaderField("Content-Length")
                val inputStream = connection.inputStream
                val outputStream = FileOutputStream(outputFile)
                inputStream.copyTo(outputStream)
                outputStream.flush()
                outputStream.close()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    override fun downloadFile(
        url: String,
        fileName: String,
        onProgress: (Int) -> Unit,
        onComplete: (Boolean) -> Unit,
        onError: (DataError.LoadFileError) -> Unit,
    ) {
        val client = OkHttpClient()
        val request = Request.Builder().url(url).build()
        val downloadDir =
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                onComplete(false)
                onError(DataError.LoadFileError.ERROR_LOAD_FILE)
            }

            override fun onResponse(call: Call, response: Response) {
                response.use { currentResponse ->
                    if (!currentResponse.isSuccessful) {
                        onComplete(false)
                        onError(DataError.LoadFileError.ERROR_LOAD_FILE)
                        return
                    }

                    val totalBytes = currentResponse.body?.contentLength() ?: 0
                    val file = File(downloadDir, "${fileName}.$MP4")

                    file.outputStream().use { outputStream ->
                        val inputStream = currentResponse.body?.byteStream()
                        val buffer = ByteArray(4096)
                        var bytesRead: Int
                        var bytesWritten = 0

                        while (inputStream?.read(buffer).also { bytesRead = it ?: -1 } != -1) {
                            outputStream.write(buffer, 0, bytesRead)
                            bytesWritten += bytesRead
                            val progress = ((bytesWritten / totalBytes.toFloat()) * 100).toInt()
                            onProgress(progress)
                        }
                    }
                    onComplete(false)
                }
            }
        })
    }

    @SuppressLint("Range")
    override fun downloadFileWithTray(
        url: String,
        fileName: String,
    ): Flow<Boolean> {
        return flow {
            val manager = application.getSystemService(DownloadManager::class.java)
            val request = DownloadManager
                .Request(url.toUri())
                .setDestinationInExternalPublicDir(
                    Environment.DIRECTORY_DOWNLOADS,
                    "${fileName}.$MP4"
                )
            request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE)
            val downloadId = manager.enqueue(request)
            while (true) {
                val query = DownloadManager.Query()
                query.setFilterById(downloadId)
                val cursor = manager.query(query)
                if (cursor.moveToFirst()) {
                    /*val totalBytesColumnIndex = cursor.getColumnIndex(DownloadManager.COLUMN_TOTAL_SIZE_BYTES)
                    val total = cursor.getInt(totalBytesColumnIndex)
                    val downloadBytesColumnIndex = cursor.getColumnIndex(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR)
                    val curr = cursor.getInt(downloadBytesColumnIndex)
                    createNotificationManager(
                        content = fileName,
                        progress = curr,
                        total = total
                    )
                        .notify(0, builder.build())*/
                    val status = cursor.getInt(cursor.getColumnIndex(DownloadManager.COLUMN_STATUS))
                    when (status) {
                        DownloadManager.STATUS_SUCCESSFUL -> {
                            emit(false)
                            break
                        }

                        DownloadManager.STATUS_FAILED -> {
                            emit(false)
                            break
                        }

                        DownloadManager.STATUS_PAUSED, DownloadManager.STATUS_PENDING -> {
                            emit(true)
                        }
                    }
                }
                delay(500)
                cursor.close()
            }
        }
    }

    private fun createNotificationManager(
        content: String,
        progress: Int,
        total: Int
    ): NotificationManager {
        builder
            .setContentTitle(DOWNLOAD)
            .setContentText(content)
            //.setSound(null)
            .setProgress(total, progress, false)
        val name = DOWNLOAD
        val importance = NotificationManager.IMPORTANCE_LOW
        val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
            description = content
            //setSound(null, null)
        }

        val notificationManager: NotificationManager =
            application.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.createNotificationChannel(channel)
        return notificationManager
    }

}