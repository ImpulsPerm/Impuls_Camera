package com.edurda77.list_camers_screen

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.edurda77.domain.model.Message
import com.edurda77.domain.repository.DataStoreRepository
import com.edurda77.domain.repository.ServiceRepository
import com.edurda77.domain.repository.WebSocketRepository
import com.edurda77.domain.usecase.LocalAuthorizationUseCase
import com.edurda77.domain.usecase.LogoffUseCase
import com.edurda77.domain.usecase.MonitorsUseCase
import com.edurda77.domain.utils.DOWNLOAD_FILE_URL
import com.edurda77.domain.utils.DOWNLOAD_VERSION_URL
import com.edurda77.domain.utils.ResultWork
import com.edurda77.domain.utils.handleMonitorUpdate
import com.edurda77.domain.utils.removeMonitor
import com.edurda77.domain.utils.updateMonitorStatus
import com.edurda77.download_install.refresher.Refresher
import com.edurda77.download_install.utils.APK_EXT
import com.edurda77.download_install.utils.DownloadStatus
import com.edurda77.download_install.utils.ResultDownloadWork
import com.edurda77.download_install.utils.asUiResultText
import com.edurda77.resources.uikit.asUiText
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.text.toDoubleOrNull


class MonitorsViewModel(
    private val monitorsUseCase: MonitorsUseCase,
    private val localAuthorizationUseCase: LocalAuthorizationUseCase,
    private val logoffUseCase: LogoffUseCase,
    private val refresher: Refresher,
    private val dataStoreRepository: DataStoreRepository,
    private val serviceRepository: ServiceRepository,
    private val webSocketRepository: WebSocketRepository
) : ViewModel() {
    private var _state = MutableStateFlow(MonitorsState())
    val state = _state
        .onStart {
            loadLocalData()
            checkEnableUpdates()
            getIsRow()
            getLastGroupName()
            getLiveUpdateMonitors()
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000L),
            MonitorsState()
        )


    fun onEvent(event: MonitorsEvent) {
        when (event) {
            MonitorsEvent.Refresh -> {
                viewModelScope.launch {
                    delay(1000)
                    loadMonitors()
                }
            }

            is MonitorsEvent.OnSearch -> {
                viewModelScope.launch {
                    _state.value.copy(
                        query = event.query
                    )
                        .updateState()
                }
            }

            is MonitorsEvent.SelectGroup -> {
                viewModelScope.launch {
                    /* _state.value.copy(
                         //indexSelectedGroup = event.index
                         lastGroupName = event.name
                     )
                         .updateState()*/
                    //loadMonitors(false)
                    dataStoreRepository.setLastGroup(event.name)
                }
            }

            MonitorsEvent.Logoff -> {
                viewModelScope.launch {
                    dataStoreRepository.removeLastGroup()
                    logoffUseCase.invoke()
                }
            }

            MonitorsEvent.SetIsRow -> {
                setIsRow()
            }

            MonitorsEvent.UpdateApp -> {
                if (state.value.isUpdating) {
                    viewModelScope.launch {
                        refresher.stoppedBackgroundUpdate()
                        _state.value.copy(
                            isUpdating = false
                        )
                            .updateState()
                    }
                } else {
                    updateApk()
                }
            }

            MonitorsEvent.CloseAllGroups -> {
                viewModelScope.launch {
                    dataStoreRepository.removeLastGroup()
                }
            }
        }
    }

    private fun loadLocalData() {
        viewModelScope.launch {
            delay(500)
            localAuthorizationUseCase.invoke().collect { collected ->
                when (collected) {
                    is ResultWork.Error -> {
                        _state.value.copy(
                            message = collected.error.asUiText()
                        )
                            .updateState()
                    }

                    is ResultWork.Success -> {
                        _state.value.copy(
                            user = collected.data
                        )
                            .updateState()
                        loadMonitors()
                    }
                }
            }
        }
    }

    private suspend fun loadMonitors() {
        _state.value.copy(
            isLoading = true,
        )
            .updateState()
        if (state.value.user != null) {
            val result = monitorsUseCase.invoke(
                token = state.value.user!!.authToken,
                group = state.value.user!!.ke,
            )
            when (result) {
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
                        baseMonitors = result.data,
                    )
                        .updateState()
                    /*_state.value.copy(
                        indexSelectedGroup = result.data.keys.size/2
                    )
                        .updateState()*/
                }
            }
        }
    }

    private fun getLiveUpdateMonitors() {
        viewModelScope.launch {
            val user = dataStoreRepository.readStateAuthorization()
            webSocketRepository.getLiveData(
                auth = user.authToken,
                ke = user.ke,
                uid = user.uid
            ).collect { collector ->
                when (collector) {
                    is ResultWork.Error -> {
                        _state.value.copy(
                            message = collector.error.asUiText()
                        )
                            .updateState()
                    }

                    is ResultWork.Success -> {
                        when (val result = collector.data) {
                            is Message.Status -> {
                                _state.value.copy(
                                    baseMonitors = updateMonitorStatus(
                                        monitors = state.value.baseMonitors,
                                        statusMessage = result.monitorStatusMessage
                                    )
                                )
                                    .updateState()
                            }

                            is Message.RemoveMonitor -> {
                                _state.value.copy(
                                    baseMonitors = removeMonitor(
                                        monitors = state.value.baseMonitors,
                                        removeMessage = result.monitorDeleteMessage
                                    )
                                )
                                    .updateState()
                            }

                            is Message.UpdateMonitor -> {
                                _state.value.copy(
                                    baseMonitors = handleMonitorUpdate(
                                        monitors = state.value.baseMonitors,
                                        monitorUpdateMessage = result.monitorUpdateMessage
                                    )
                                )
                                    .updateState()
                            }
                        }
                    }
                }
            }
        }
    }

    private fun checkEnableUpdates() {
        viewModelScope.launch {
            when (val result =
                refresher.getLastVersion(DOWNLOAD_VERSION_URL)) {
                is ResultDownloadWork.Error -> {
                    Log.d(
                        "TEST IMPULS CAMERA",
                        "error check update ${result.error.asUiResultText()}"
                    )
                }

                is ResultDownloadWork.Success -> {
                    val currentVersion = serviceRepository.getVersionName()
                    _state.value.copy(
                        release = result.data,
                        currentVersion = currentVersion
                    )
                        .updateState()
                    currentVersion?.let {
                        currentVersion.toDoubleOrNull()?.let { it1 ->
                            _state.value.copy(
                                enableUpdate = it1 < result.data.lastVersion
                            )
                                .updateState()
                        }

                    }
                }
            }
        }
    }

    private fun updateApk() {
        viewModelScope.launch {
            state.value.release?.let { release ->
                refresher.updateInBackground(
                    url = DOWNLOAD_FILE_URL,
                    downloadedFileName = "${release.name}-${release.lastVersion}.$APK_EXT"
                ).collect { collector ->
                    when (collector) {
                        is DownloadStatus.Error -> {
                            Log.d(
                                "TEST IMPULS CAMERA",
                                "error update ${collector.error.asUiResultText()}"
                            )
                        }

                        is DownloadStatus.InProgress -> {
                            _state.value.copy(
                                percentUpdate = collector.percentage
                            )
                                .updateState()
                        }

                        DownloadStatus.Started -> {
                            _state.value.copy(
                                isUpdating = true
                            )
                                .updateState()
                        }

                        DownloadStatus.Success -> {
                            _state.value.copy(
                                isUpdating = false
                            )
                                .updateState()
                        }
                    }
                }
            }
        }
    }

    private fun getIsRow() {
        viewModelScope.launch {
            dataStoreRepository.getIsRow().collect {
                _state.value.copy(
                    isRow = it
                )
                    .updateState()
            }
        }
    }

    private fun getLastGroupName() {
        viewModelScope.launch {
            dataStoreRepository.getLastGroup().collect {
                _state.value.copy(
                    lastGroupName = it
                )
                    .updateState()
            }
        }
    }

    private fun setIsRow() {
        viewModelScope.launch {
            dataStoreRepository.setIsRow(!state.value.isRow)
        }
    }


    private fun MonitorsState.updateState() {
        _state.update {
            this
        }
    }


}