package com.edurda77.login_screen

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.edurda77.domain.repository.ServiceRepository
import com.edurda77.domain.usecase.LoginUseCase
import com.edurda77.domain.usecase.ReadLocalAuthorizationUseCase
import com.edurda77.domain.usecase.SaveLocalAuthorizationUseCase
import com.edurda77.domain.utils.DOWNLOAD_FILE_URL
import com.edurda77.domain.utils.DOWNLOAD_VERSION_URL
import com.edurda77.domain.utils.ResultWork
import com.edurda77.download_install.refresher.Refresher
import com.edurda77.download_install.utils.APK_EXT
import com.edurda77.download_install.utils.DownloadStatus
import com.edurda77.download_install.utils.ResultDownloadWork
import com.edurda77.download_install.utils.asUiResultText
import com.edurda77.login_screen.UiLoginEvents.*
import com.edurda77.resources.uikit.asUiText
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.text.toDoubleOrNull


class LoginViewModel (
    private val loginUseCase: LoginUseCase,
    private val readLocalAuthorizationUseCase: ReadLocalAuthorizationUseCase,
    private val saveLocalAuthorizationUseCase: SaveLocalAuthorizationUseCase,
    private val refresher: Refresher,
    private val serviceRepository: ServiceRepository,
) : ViewModel() {
    private var _state = MutableStateFlow(LoginState())
    val state = _state.asStateFlow()

    private val _eventFlow = MutableSharedFlow<UiLoginEvents>()
    val eventFlow = _eventFlow.asSharedFlow()

    init {
        loadLocalAuthorization()
        checkEnableUpdates()
    }

    private fun loadLocalAuthorization() {
        viewModelScope.launch {
            readLocalAuthorizationUseCase.invoke().collect { collector ->
                _state.value.copy(
                    email = collector.email,
                    password = collector.password
                )
                    .updateState()
            }
        }
    }

    fun onEvent(event: LoginEvent) {
        when (event) {
            LoginEvent.OnLogin -> {
                _state.value.copy(
                    isLoading = true
                )
                    .updateState()
                viewModelScope.launch {
                    saveLocalAuthorizationUseCase.invoke(
                        email = state.value.email,
                        password = state.value.password
                    )
                }
                viewModelScope.launch {
                    val result = loginUseCase.invoke(
                        email = _state.value.email,
                        password = _state.value.password
                    )
                    when (result) {
                        is ResultWork.Error -> {
                            val errorMessage = result.error.asUiText()
                            _eventFlow.emit(
                                SnackbarEvent(errorMessage)
                            )
                        }

                        is ResultWork.Success -> {
                            _eventFlow.emit(
                                NavigateEvent
                            )
                        }
                    }
                    _state.value.copy(
                        isLoading = false
                    )
                        .updateState()
                }
            }

            is LoginEvent.SetEmail -> {
                _state.value.copy(
                    email = event.email
                )
                    .updateState()
            }

            is LoginEvent.SetPassword -> {
                _state.value.copy(
                    password = event.password
                )
                    .updateState()
            }

            LoginEvent.OnUpdateApp -> {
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
    private fun LoginState.updateState() {
        _state.update {
            this
        }
    }


}