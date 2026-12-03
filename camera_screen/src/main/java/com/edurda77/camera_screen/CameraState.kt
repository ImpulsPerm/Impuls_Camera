package com.edurda77.camera_screen

import android.net.Uri
import com.edurda77.domain.model.SizeScreen
import com.edurda77.domain.model.TypePeriodVideo
import com.edurda77.domain.model.User
import com.edurda77.domain.model.Video
import com.edurda77.resources.uikit.UiText
import java.util.Calendar

data class CameraState (
    val uri: Uri? = null,
    val typePlayerState: TypePlayerState = TypePlayerState.LIVE,
    val message : UiText? = null,
    val isLoading: Boolean = false,
    val user: User? = null,
    val cameraId: String? = null,
    val cameraHost: String = "",
    val cameraPath: String = "",
    val cameraPort: Int = 0,
    val cameraName: String = "",
    val periodVideo: TypePeriodVideo = TypePeriodVideo.HourAgo,
    val monitorVideos: List<Video> = emptyList(),
    val from: Long = Calendar.getInstance().timeInMillis,
    val to: Long = Calendar.getInstance().timeInMillis,
    val progress: Int = 0,
    val isDownloadingFile: Boolean = false,
    val sizeScreen: SizeScreen = SizeScreen.FULL,
    val isEnableGoogleServices: Boolean = true,
)