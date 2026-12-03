package com.edurda77.login_screen

import android.content.res.Configuration
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.flow.collectLatest
import org.koin.androidx.compose.koinViewModel

@Composable
fun LoginScreen(
    onGoToListCameras: () -> Unit,
    viewModel: LoginViewModel = koinViewModel(),
    configuration: Configuration
) {
    val state = viewModel.state.collectAsState()
    val onEvent = viewModel::onEvent
    val snakeBarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    var isShowPassword by remember { mutableStateOf(false) }

    LaunchedEffect(key1 = true) {
        viewModel.eventFlow.collectLatest { event ->
            when (event) {
                is UiLoginEvents.SnackbarEvent -> {
                    if (event.message != null) {
                        snakeBarHostState.showSnackbar(
                            message = event.message.asString(context),
                            duration = SnackbarDuration.Short
                        )
                    }
                }

                is UiLoginEvents.NavigateEvent -> {
                    onGoToListCameras()
                }
            }
        }
    }
    when (configuration.orientation) {
        Configuration.ORIENTATION_LANDSCAPE -> {
            LandscapeLoginScreen(
                snakeBarHostState = snakeBarHostState,
                isShowPassword = isShowPassword,
                isLoading = state.value.isLoading,
                email = state.value.email,
                password = state.value.password,
                enableUpdate = state.value.enableUpdate,
                currentVersion = state.value.currentVersion,
                isUpdating = state.value.isUpdating,
                percentUpdate = state.value.percentUpdate,
                releaseVersion = state.value.release?.lastVersion,
                onEvent = onEvent,
                onClickShowPassword = {
                    isShowPassword = !isShowPassword
                }
            )
        }

        else -> {
            PortraitLoginScreen(
                snakeBarHostState = snakeBarHostState,
                isShowPassword = isShowPassword,
                isLoading = state.value.isLoading,
                email = state.value.email,
                password = state.value.password,
                enableUpdate = state.value.enableUpdate,
                currentVersion = state.value.currentVersion,
                isUpdating = state.value.isUpdating,
                percentUpdate = state.value.percentUpdate,
                releaseVersion = state.value.release?.lastVersion,
                onEvent = onEvent,
                onClickShowPassword = {
                    isShowPassword = !isShowPassword
                }
            )
        }
    }
}