package com.edurda77.camera_screen

import android.Manifest
import android.app.Activity
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Context.CLIPBOARD_SERVICE
import android.content.ContextWrapper
import android.content.res.Configuration
import android.os.Build
import android.view.View
import android.view.WindowManager
import android.widget.ImageView
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.edurda77.domain.model.SizeScreen
import com.edurda77.domain.model.TypePeriodVideo
import com.edurda77.domain.utils.convertDateFileFormat
import com.edurda77.domain.utils.uiDateTimeFormat
import com.edurda77.resources.R
import com.edurda77.resources.theme.Typography
import com.edurda77.resources.uikit.ItemVideo
import com.edurda77.resources.uikit.UiBaseScaffold
import com.edurda77.resources.uikit.UiIconButton
import com.edurda77.resources.uikit.UiLazyContent
import com.edurda77.resources.uikit.asUiTextTp
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.PermissionState
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import org.koin.androidx.compose.koinViewModel
import java.util.Calendar

@androidx.annotation.OptIn(UnstableApi::class)
@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun CameraScreen(
    modifier: Modifier = Modifier,
    viewModel: CameraViewModel = koinViewModel(),
    configuration: Configuration
) {
    val state = viewModel.state.collectAsState()
    val onEvent = viewModel::onEvent
    val context = LocalContext.current
    val permissions = if (Build.VERSION.SDK_INT >= 33) {
        listOf(
            Manifest.permission.POST_NOTIFICATIONS
        )
    } else if (Build.VERSION.SDK_INT < 28) {
        listOf(
            Manifest.permission.WRITE_EXTERNAL_STORAGE
        )
    } else emptyList()
    val permissionState = rememberMultiplePermissionsState(
        permissions
    )
    val screenWidth = configuration.screenWidthDp.dp
    val screenHeight = configuration.screenHeightDp.dp
    val isShowAccessDialog = remember { mutableStateOf(false) }
    val playedUrl = remember { mutableStateOf("") }
    val fileName = remember { mutableStateOf("") }
    val beginDatePickerDialog = customDatePickerDialog(
        context = context,
        dateTime = state.value.from,
        onClick = {
            onEvent(CameraEvent.OnSetPeriodFrom(it))
        }
    )
    val endDatePickerDialog = customDatePickerDialog(
        context = context,
        dateTime = state.value.to,
        onClick = {
            onEvent(CameraEvent.OnSetPeriodTo(it))
        }
    )

    val playbackSpeed = remember { mutableFloatStateOf(1f) }

    val expanded = remember {
        mutableStateOf(false)
    }
    val expandedDate = remember {
        mutableStateOf(false)
    }

    val expandedSettingMenu = remember {
        mutableStateOf(false)
    }

    val expandedSpeedMenu = remember {
        mutableStateOf(false)
    }
    val visibilityIconSettings = remember {
        mutableStateOf(false)
    }
    val lifecycle = remember {
        mutableStateOf(Lifecycle.Event.ON_CREATE)
    }
    val lifecycleOwner = LocalLifecycleOwner.current

    val controllerVisibilityLisneter = PlayerView.ControllerVisibilityListener {
        visibilityIconSettings.value = it == View.VISIBLE
    }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            lifecycle.value = event
        }
        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }
    val activity = context as Activity



    DisposableEffect(Unit) {
        activity.window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose {
            activity.window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    LaunchedEffect(playbackSpeed.floatValue) {
        viewModel.player.playbackParameters =
            PlaybackParameters(playbackSpeed.floatValue)
    }
    if (isShowAccessDialog.value) {
        Dialog(onDismissRequest = {
            isShowAccessDialog.value = false
        }) {
            Column(
                modifier = modifier
                    .fillMaxWidth()
                    .background(color = MaterialTheme.colorScheme.onSecondary)
                    .padding(15.dp),
                verticalArrangement = Arrangement.Center
            ) {
                val message =
                    if (permissions.contains(Manifest.permission.POST_NOTIFICATIONS)) stringResource(
                        R.string.access_notification
                    ) else if (permissions.contains(Manifest.permission.WRITE_EXTERNAL_STORAGE)) stringResource(
                        R.string.access_record
                    ) else ""
                val textPerm = getTextToShowGivenPermissions(
                    permissions = permissionState.revokedPermissions,
                    shouldShowRationale = permissionState.shouldShowRationale,
                    context = context,
                    message = message
                )
                Text(
                    modifier = modifier.fillMaxWidth(),
                    text = textPerm,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.secondary
                )
                Spacer(modifier = modifier.height(10.dp))
                Button(
                    modifier = modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(15.dp),
                    contentPadding = PaddingValues(vertical = 10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary
                    ),
                    onClick = {
                        permissionState.launchMultiplePermissionRequest()
                        isShowAccessDialog.value = false
                    }) {
                    Text(
                        text = stringResource(R.string.get_access),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSecondary
                    )
                }
            }
        }
    }
    UiBaseScaffold(
        message = state.value.message,
        topBarContent = {
            if (configuration.orientation != Configuration.ORIENTATION_LANDSCAPE) {
                Column(
                    modifier = modifier
                        .statusBarsPadding()
                        .padding(
                            start = 15.dp, end = 15.dp
                        )
                        .fillMaxWidth(),
                ) {
                    Row(
                        modifier = modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = modifier,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                modifier = modifier.clickable {
                                    expanded.value = !expanded.value
                                },
                                text = state.value.periodVideo.asUiTextTp().asString(),
                                color = MaterialTheme.colorScheme.onSurface,
                                style = Typography.labelSmall,
                            )
                            DropdownMenu(
                                modifier = modifier,
                                expanded = expanded.value,
                                onDismissRequest = {
                                    expanded.value = false
                                    expandedDate.value = false
                                }) {
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = TypePeriodVideo.HourAgo.asUiTextTp().asString(),
                                            style = Typography.labelSmall,
                                        )
                                    }, onClick = {
                                        expanded.value = false
                                        expandedDate.value = false
                                        onEvent(CameraEvent.SelectPeriod(TypePeriodVideo.HourAgo))
                                    })
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = TypePeriodVideo.DayAgo.asUiTextTp().asString(),
                                            style = Typography.labelSmall,
                                        )
                                    }, onClick = {
                                        expanded.value = false
                                        expandedDate.value = false
                                        onEvent(CameraEvent.SelectPeriod(TypePeriodVideo.DayAgo))
                                    })
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = TypePeriodVideo.ThreeDayAgo.asUiTextTp()
                                                .asString(),
                                            style = Typography.labelSmall,
                                        )
                                    }, onClick = {
                                        expanded.value = false
                                        expandedDate.value = false
                                        onEvent(CameraEvent.SelectPeriod(TypePeriodVideo.ThreeDayAgo))
                                    })
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = TypePeriodVideo.WeekAgo.asUiTextTp().asString(),
                                            style = Typography.labelSmall,
                                        )
                                    }, onClick = {
                                        expanded.value = false
                                        expandedDate.value = false
                                        onEvent(CameraEvent.SelectPeriod(TypePeriodVideo.WeekAgo))
                                    })
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = TypePeriodVideo.MonthAgo.asUiTextTp().asString(),
                                            style = Typography.labelSmall,
                                        )
                                    }, onClick = {
                                        expanded.value = false
                                        expandedDate.value = false
                                        onEvent(CameraEvent.SelectPeriod(TypePeriodVideo.MonthAgo))
                                    })
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = TypePeriodVideo.CustomPeriod(
                                                from = state.value.from,
                                                to = state.value.to
                                            ).asUiTextTp()
                                                .asString(),
                                            style = Typography.labelSmall,
                                        )
                                    }, onClick = {
                                        expanded.value = false
                                        expandedDate.value = true
                                    })
                            }
                            IconButton(onClick = {
                                expanded.value = !expanded.value
                            }) {
                                Icon(
                                    imageVector = ImageVector.vectorResource(id = R.drawable.baseline_arrow_drop_down_24),
                                    contentDescription = "",
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                        Text(
                            modifier = modifier
                                .width(screenWidth / 2)
                                .basicMarquee(),
                            text = state.value.cameraName,
                            color = MaterialTheme.colorScheme.onSurface,
                            style = Typography.bodyLarge,
                            textAlign = TextAlign.Center
                        )
                        SettingsSizeScreen(
                            sizeScreen = state.value.sizeScreen,
                            onClick = {
                                onEvent(CameraEvent.SetScreenSize(it))
                            }
                        )
                    }
                    if (expandedDate.value) {
                        Spacer(modifier = modifier.height(2.dp))
                        Row(
                            modifier = modifier
                                .fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                modifier = modifier.clickable {
                                    beginDatePickerDialog.show()
                                },
                                text = "${stringResource(id = R.string.from)} ${
                                    uiDateTimeFormat(
                                        state.value.from
                                    )
                                }",
                                style = Typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                modifier = modifier.clickable {
                                    endDatePickerDialog.show()
                                },
                                text = "${stringResource(id = R.string.to)} ${uiDateTimeFormat(state.value.to)}",
                                style = Typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Spacer(modifier = modifier.height(2.dp))
                        Button(
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                            onClick = {
                                onEvent(
                                    CameraEvent.SelectPeriod(
                                        TypePeriodVideo.CustomPeriod(
                                            from = state.value.from,
                                            to = state.value.to
                                        )
                                    )
                                )
                            }) {
                            Text(
                                text = stringResource(id = R.string.applay),
                                style = Typography.bodyLarge,
                            )
                        }
                    }
                }

            }
        },

        content = { paddings ->
            val innerModifier = if (state.value.isEnableGoogleServices) modifier
                .padding(paddings)
            else modifier
            val offsetBottomBar =
                if (state.value.isEnableGoogleServices) 0.dp else screenWidth * 0.04f
            Column(
                modifier = innerModifier
                    .fillMaxWidth()
            ) {
                val playerModifier = when (state.value.sizeScreen) {
                    SizeScreen.FULL -> if (configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) modifier.fillMaxSize() else modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.3f)

                    SizeScreen.ASPECT43 -> if (configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) modifier
                        .fillMaxHeight()
                        .aspectRatio(4f / 3)
                        .offset(x = (screenWidth - screenHeight * 4 / 3) / 2 - offsetBottomBar)
                    else modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.3f)

                    SizeScreen.ASPECT169 -> if (configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) modifier
                        .fillMaxHeight()
                        .aspectRatio(16f / 9)
                        .offset(x = (screenWidth - screenHeight * 16 / 9) / 2 - offsetBottomBar)
                    else modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.3f)
                }
                Box(
                    modifier = modifier,
                    contentAlignment = Alignment.Center
                ) {
                    AndroidView(
                        factory = { context ->
                            val ratio =
                                if (configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) AspectRatioFrameLayout.RESIZE_MODE_FILL else AspectRatioFrameLayout.RESIZE_MODE_FIXED_WIDTH
                            PlayerView(context).apply {
                                player = viewModel.player
                                setResizeMode(ratio)
                                useController = true
                                findViewById<ImageView>(androidx.media3.ui.R.id.exo_settings).visibility =
                                    View.GONE
                                setControllerVisibilityListener(controllerVisibilityLisneter)
                            }
                        },
                        update = {
                            when (lifecycle.value) {
                                Lifecycle.Event.ON_PAUSE -> {
                                    it.player?.pause()
                                }

                                Lifecycle.Event.ON_RESUME -> {
                                    it.player?.play()
                                }

                                else -> Unit
                            }
                        },
                        modifier = playerModifier
                    )
                    Row(
                        modifier = modifier
                            .align(alignment = Alignment.BottomCenter)
                            .clip(shape = RoundedCornerShape(10.dp))
                            .padding(
                                //end = if (state.value.typePlayerState == TypePlayerState.EXO) 0.dp else 55.dp,
                            )
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (state.value.typePlayerState == TypePlayerState.HISTORY) {
                            UiIconButton(
                                icon = ImageVector.vectorResource(R.drawable.archive_video),
                                enabled = !state.value.isDownloadingFile,
                                onClick = {
                                    if (permissionState.allPermissionsGranted || permissions.isEmpty()) {
                                        onEvent(
                                            CameraEvent.SaveVideo(
                                                url = playedUrl.value,
                                                fileName = fileName.value
                                            )
                                        )
                                    } else {
                                        isShowAccessDialog.value = true
                                    }
                                },
                                color = if (state.value.isDownloadingFile) Color.Gray else Color.White
                            )
                            Spacer(modifier = modifier.width(10.dp))
                        }
                        if (state.value.typePlayerState == TypePlayerState.HISTORY) {
                            UiIconButton(
                                icon = ImageVector.vectorResource(id = R.drawable.live_streaming),
                                onClick = {
                                    onEvent(CameraEvent.WatchLiveStream)
                                },
                                color = Color.White
                            )
                            Spacer(modifier = modifier.width(10.dp))
                        }
                    }
                    if (visibilityIconSettings.value
                        || expandedSettingMenu.value
                        || expandedSpeedMenu.value
                    ) {
                        Column(
                            modifier = modifier
                                .align(Alignment.BottomEnd),
                        ) {
                            val speeds = listOf(0.5f, 0.75f, 1f, 1.25f, 1.5f, 2f)
                            val clipboardManager =
                                context.getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
                            DropdownMenu(
                                expanded = expandedSettingMenu.value,
                                onDismissRequest = {
                                    expandedSettingMenu.value = false
                                }
                            ) {
                                TextButton(
                                    onClick = {
                                        expandedSpeedMenu.value = !expandedSpeedMenu.value
                                        expandedSettingMenu.value = false
                                    }
                                ) {
                                    Text(
                                        "${stringResource(R.string.speed)} ${playbackSpeed.floatValue}x",
                                        fontSize = 10.sp
                                    )
                                }
                                state.value.user?.let { user->
                                    if (user.isAdmin) {
                                        val url =
                                            "${state.value.cameraHost}:${state.value.cameraPort}${state.value.cameraPath}"
                                        TextButton(
                                            onClick = {
                                                val clipData = ClipData.newPlainText("url", url)
                                                clipboardManager.setPrimaryClip(clipData)
                                                Toast.makeText(
                                                    context,
                                                    context.resources.getString(R.string.url_copied),
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                        ) {
                                            Text(
                                                url,
                                                fontSize = 10.sp
                                            )
                                        }
                                    }
                                }

                            }
                            DropdownMenu(
                                expanded = expandedSpeedMenu.value,
                                onDismissRequest = {
                                    expandedSpeedMenu.value = false
                                }
                            ) {
                                speeds.forEach { speed ->
                                    FilterChip(
                                        selected = playbackSpeed.floatValue == speed,
                                        onClick = {
                                            playbackSpeed.floatValue = speed
                                            expandedSpeedMenu.value = false
                                            expandedSettingMenu.value = true
                                        },
                                        label = {
                                            Text(
                                                "${speed}x",
                                                fontSize = 10.sp
                                            )
                                        },
                                        leadingIcon = {
                                            if (playbackSpeed.floatValue == speed) {
                                                ImageVector.vectorResource(R.drawable.check_24dp)
                                            }
                                        },
                                        border = BorderStroke(
                                            width = 0.dp,
                                            color = Color.Transparent
                                        )
                                        //modifier = Modifier.padding(end = 8.dp)
                                    )
                                }
                            }
                            UiIconButton(
                                modifier = modifier.padding(bottom = 8.dp),
                                icon = ImageVector.vectorResource(R.drawable.settings_24dp),
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                onClick = {
                                    expandedSettingMenu.value = !expandedSettingMenu.value
                                }
                            )
                        }
                    }
                }
                if (configuration.orientation != Configuration.ORIENTATION_LANDSCAPE) {
                    Spacer(modifier = modifier.height(10.dp))
                    UiLazyContent(
                        values = state.value.monitorVideos,
                        content = { index, video ->
                            ItemVideo(
                                video = video,
                                onClick = {
                                    onEvent(
                                        CameraEvent.WatchVideo(
                                            index
                                        )
                                    )
                                    playedUrl.value = video.actionUrl
                                    fileName.value =
                                        "${video.mid}_${convertDateFileFormat(video.time)}_${
                                            convertDateFileFormat(video.end)
                                        }"
                                })
                        },
                        contentGrid = { index, item -> },
                        configuration = configuration,
                        isLoading = state.value.isLoading,
                        onRefresh = { onEvent(CameraEvent.Refresh) })
                } else {
                    DisposableEffect(Unit) {
                        val window =
                            context.findActivity()?.window ?: return@DisposableEffect onDispose {}
                        val insetsController =
                            WindowCompat.getInsetsController(window, window.decorView)

                        insetsController.apply {
                            hide(WindowInsetsCompat.Type.statusBars())
                            hide(WindowInsetsCompat.Type.navigationBars())
                            systemBarsBehavior =
                                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                        }

                        onDispose {
                            insetsController.apply {
                                show(WindowInsetsCompat.Type.statusBars())
                                show(WindowInsetsCompat.Type.navigationBars())
                                systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_DEFAULT
                            }
                        }
                    }
                }
            }
        }
    )
}


private fun customDatePickerDialog(
    context: Context,
    dateTime: Long,
    onClick: (Long) -> Unit
): DatePickerDialog {
    val calendar = Calendar.getInstance()
    calendar.timeInMillis = dateTime
    return DatePickerDialog(
        context,
        { _, year, month, day ->
            TimePickerDialog(context, { _, hour, minute ->
                val pickedDateTime = Calendar.getInstance()
                pickedDateTime.set(year, month, day, hour, minute)
                //dateTime.value = pickedDateTime.timeInMillis
                onClick(pickedDateTime.timeInMillis)

            }, calendar.get(Calendar.HOUR), calendar.get(Calendar.MINUTE), true).show()
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )
}

fun Context.findActivity(): Activity? {
    var context = this
    while (context is ContextWrapper) {
        if (context is Activity) return context
        context = context.baseContext
    }
    return null
}

@OptIn(ExperimentalPermissionsApi::class)
private fun getTextToShowGivenPermissions(
    permissions: List<PermissionState>,
    shouldShowRationale: Boolean,
    context: Context,
    message: String
): String {
    val revokedPermissionsSize = permissions.size
    if (revokedPermissionsSize == 0) return ""

    val textToShow = StringBuilder().apply {
        append("")
    }

    textToShow.append(
        if (shouldShowRationale) {
            message
        } else {
            context.getString(R.string.important_access)
        }
    )
    return textToShow.toString()
}