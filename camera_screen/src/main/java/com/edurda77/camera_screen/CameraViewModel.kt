package com.edurda77.camera_screen

import android.util.Log
import androidx.annotation.OptIn
import androidx.core.net.toUri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.navigation.toRoute
import com.edurda77.domain.model.navigation.NavigationRoute
import com.edurda77.domain.usecase.GoogleServiceUseCase
import com.edurda77.domain.usecase.LocalAuthorizationUseCase
import com.edurda77.domain.usecase.MonitorVideoUseCase
import com.edurda77.domain.usecase.ReadScreenSizeUseCase
import com.edurda77.domain.usecase.RecordVideoUseCase
import com.edurda77.domain.usecase.SaveScreenSizeUseCase
import com.edurda77.domain.utils.BASE_URL
import com.edurda77.domain.utils.MP4
import com.edurda77.domain.utils.PROTOCOL_MP4
import com.edurda77.domain.utils.ResultWork
import com.edurda77.resources.uikit.asUiText
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CameraViewModel (
    private val savedStateHandle: SavedStateHandle,
    private val localAuthorizationUseCase: LocalAuthorizationUseCase,
    private val monitorVideoUseCase: MonitorVideoUseCase,
    private val recordVideoUseCase: RecordVideoUseCase,
    private val readScreenSizeUseCase: ReadScreenSizeUseCase,
    private val saveScreenSizeUseCase: SaveScreenSizeUseCase,
    private val googleServiceUseCase: GoogleServiceUseCase,
    val player: ExoPlayer,

    ) : ViewModel() {

    val cameraId = savedStateHandle.toRoute<NavigationRoute.Camera>().id
    val cameraName = savedStateHandle.toRoute<NavigationRoute.Camera>().name
    val host = savedStateHandle.toRoute<NavigationRoute.Camera>().host
    val path = savedStateHandle.toRoute<NavigationRoute.Camera>().path
    val port = savedStateHandle.toRoute<NavigationRoute.Camera>().port

    private var _state = MutableStateFlow(CameraState())
    val state = _state
        .onStart {
            loadLocalData()
            loadScreenSize()
            setIsGoogleServices()
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000L),
            CameraState()
        )

    private fun setIsGoogleServices() {
        _state.value.copy(
            isEnableGoogleServices = googleServiceUseCase.invoke()
        )
            .updateState()
    }


    fun onEvent(event: CameraEvent) {
        when (event) {
            is CameraEvent.SelectPeriod -> {
                _state.value.copy(
                    periodVideo = event.typePeriodVideo
                )
                    .updateState()
                viewModelScope.launch {
                    loadVideos()
                }
            }

            CameraEvent.WatchLiveStream -> {
                playLiveStream()
            }

            is CameraEvent.WatchVideo -> {
                playVideo(event.index)
            }

            is CameraEvent.OnSetPeriodFrom -> {
                _state.value.copy(
                    from = event.from
                )
                    .updateState()
            }

            is CameraEvent.OnSetPeriodTo -> {
                _state.value.copy(
                    to = event.to
                )
                    .updateState()
            }

            CameraEvent.Refresh -> {
                viewModelScope.launch {
                    loadVideos()
                }
            }

            is CameraEvent.SaveVideo -> {
                _state.value.copy(
                    progress = 0,
                    isDownloadingFile = true
                )
                    .updateState()
                viewModelScope.launch {
                    recordVideoUseCase.invoke(
                        url = "$BASE_URL${event.url}",
                        fileName = event.fileName,
                    ).collect {
                        _state.value.copy(
                            isDownloadingFile = it
                        )
                            .updateState()
                    }
                }
            }

            is CameraEvent.SetScreenSize -> {
                viewModelScope.launch {
                    saveScreenSizeUseCase.invoke(event.sizeScreen)
                }
            }
        }
    }


    private fun loadLocalData() {
        viewModelScope.launch {

            _state.value.copy(
                cameraId = cameraId,
                cameraName = cameraName,
                cameraHost = host,
                cameraPath = path,
                cameraPort = port
            )
                .updateState()
            delay(1000)
            localAuthorizationUseCase.invoke().collect { collected ->
                when (collected) {
                    is ResultWork.Error -> {
                        _state.value.copy(
                            isLoading = false,
                            message = collected.error.asUiText()
                        )
                            .updateState()
                    }

                    is ResultWork.Success -> {
                        _state.value.copy(
                            isLoading = false,
                            user = collected.data
                        )
                            .updateState()
                        playLiveStream()
                        loadVideos()
                    }
                }
            }
        }
    }

    private fun loadScreenSize() {
        viewModelScope.launch {
            readScreenSizeUseCase.invoke().collect { collector ->
                _state.value.copy(
                    sizeScreen = collector
                )
                    .updateState()
            }
        }
    }

    private suspend fun loadVideos() {
        _state.value.copy(
            isLoading = true,
        )
            .updateState()
        delay(500)
        if (state.value.user != null && state.value.cameraId != null) {
            when (val result = monitorVideoUseCase.invoke(
                group = state.value.user!!.ke,
                monitor = state.value.cameraId!!,
                periodVideo = state.value.periodVideo,
                token = state.value.user!!.authToken
            )) {
                is ResultWork.Error -> {
                    _state.value.copy(
                        isLoading = false,
                        message = result.error.asUiText()
                    )
                        .updateState()
                }

                is ResultWork.Success -> {
                    _state.value.copy(
                        isLoading = false,
                        monitorVideos = result.data
                    )
                        .updateState()
                }
            }
        }
    }

    @OptIn(UnstableApi::class)
    private fun playLiveStream() {
        viewModelScope.launch {
            val uri =
                "$BASE_URL${state.value.user?.authToken}/$MP4/${state.value.user?.ke}/${state.value.cameraId}/$PROTOCOL_MP4".toUri()
            _state.value.copy(
                typePlayerState = TypePlayerState.LIVE
            )
                .updateState()
            Log.d("TEST PLAY VIDEO", "live uri $uri")
            player.apply {
                setMediaItem(MediaItem.fromUri(uri))
                prepare()
                playWhenReady = true
            }
        }
    }

    @OptIn(UnstableApi::class)
    private fun playVideo(index: Int) {
        player.clearMediaItems()
        state.value.monitorVideos.forEach {
            player.addMediaItem(MediaItem.fromUri("$BASE_URL${it.actionUrl}"))
        }
        _state.value.copy(
            typePlayerState = TypePlayerState.HISTORY
        )
            .updateState()
        viewModelScope.launch {
            player.apply {
                seekTo(index, 0)
                prepare()
                playWhenReady = true
            }
        }
    }


    private fun CameraState.updateState() {
        _state.update {
            this
        }
    }

    private fun pollCurrentDuration() = flow {
        val odd = 1000
        while (player.currentPosition + 1000 <= player.duration) {
            emit(player.currentPosition + 1000)
            delay(1000)
        }
    }.conflate()

    override fun onCleared() {
        super.onCleared()
        //player.release()
    }
}