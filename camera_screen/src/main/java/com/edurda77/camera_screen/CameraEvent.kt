package com.edurda77.camera_screen

import com.edurda77.domain.model.SizeScreen

sealed class CameraEvent {
    class SelectPeriod(val typePeriodVideo: com.edurda77.domain.model.TypePeriodVideo) :
        CameraEvent()

    class WatchVideo(val index: Int) : CameraEvent()
    class SaveVideo(
        val url: String,
        val fileName: String
    ) : CameraEvent()

    class OnSetPeriodFrom(val from: Long) : CameraEvent()
    class OnSetPeriodTo(val to: Long) : CameraEvent()
    data object WatchLiveStream : CameraEvent()
    data object Refresh : CameraEvent()
    class SetScreenSize(val sizeScreen: SizeScreen) : CameraEvent()
}