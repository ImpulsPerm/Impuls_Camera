package com.edurda77.list_camers_screen

import android.content.res.Configuration
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.edurda77.domain.model.Monitor
import com.edurda77.domain.model.MonitorStatus
import com.edurda77.domain.utils.CLOSE_ALL
import com.edurda77.resources.R
import com.edurda77.resources.theme.ImpulsCameraTheme
import com.edurda77.resources.theme.Typography
import com.edurda77.resources.theme.orange
import com.edurda77.resources.uikit.ItemMonitor
import com.edurda77.resources.uikit.UiAlertDialog
import com.edurda77.resources.uikit.UiBaseScaffold
import com.edurda77.resources.uikit.UiIconButton
import com.edurda77.resources.uikit.UiTextField
import com.edurda77.resources.uikit.calculateCountCellsByOrientationAndSize
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MonitorsScreenRoot(
    onGoToLogin: () -> Unit,
    onGoToCamera: (String, String, String, Int, String) -> Unit,
    viewModel: MonitorsViewModel = koinViewModel(),
    configuration: Configuration
) {
    val state = viewModel.state.collectAsStateWithLifecycle()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    //Log.d("TEST SCREEN SIZE", "new width ${LocalWindowInfo.current.containerSize.width.dp}")
    // Log.d("TEST SCREEN SIZE", "old width ${configuration.screenWidthDp.dp}")
    MonitorsScreen(
        state = state.value,
        onEvent = viewModel::onEvent,
        onGoToLogin = onGoToLogin,
        onGoToCamera = onGoToCamera,
        orientation = configuration.orientation,
        drawerState = drawerState,
        screenWidth = configuration.screenWidthDp.dp
    )
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MonitorsScreen(
    modifier: Modifier = Modifier,
    state: MonitorsState,
    onEvent: (MonitorsEvent) -> Unit,
    onGoToLogin: () -> Unit,
    onGoToCamera: (String, String, String, Int, String) -> Unit,
    screenWidth: Dp,
    orientation: Int,
    drawerState: DrawerState,
) {
    val focusRequester = remember { FocusRequester() }
    var isVisibleDropDownMenu by remember { mutableStateOf(false) }
    val cellWidthDp =
        if (orientation == Configuration.ORIENTATION_LANDSCAPE) screenWidth / 5.6f else screenWidth / 3
    val pagerState =
        rememberPagerState(
            pageCount = { state.monitors.size },
            initialPage = 0,
        )
    val scope = rememberCoroutineScope()
    val isShowDialogLogOff = remember { mutableStateOf(false) }
    val isShowSearch = rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(isShowSearch.value) {
        if (isShowSearch.value) {
            focusRequester.requestFocus()
        }
    }

    LaunchedEffect(pagerState.currentPage) {
        if (state.monitors.isNotEmpty() && state.lastGroupName.isNotBlank()) {
            onEvent(MonitorsEvent.SelectGroup(state.monitors.keys.toList()[pagerState.currentPage]))
        }
    }

    LaunchedEffect(state.monitors.size) {
        if (state.monitors.isNotEmpty()) {
            if (state.monitors.size < 3) {
                pagerState.scrollToPage(1)
            } else {
                pagerState.scrollToPage(state.monitors.keys.toList().indexOf(state.lastGroupName))
            }
        }
    }
    BackHandler {}
    if (isShowDialogLogOff.value) {
        UiAlertDialog(
            title = stringResource(id = R.string.sure_exit),
            onClickConfirm = {
                isShowDialogLogOff.value = false
                onEvent(MonitorsEvent.Logoff)
                onGoToLogin()
            },
            onClickCancel = {
                isShowDialogLogOff.value = false
            }
        )
    }
    val scaffoldModifier = if (orientation == Configuration.ORIENTATION_LANDSCAPE) modifier
        .statusBarsPadding()
        .navigationBarsPadding()
    else modifier
        .statusBarsPadding()
    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            DrawerContent(
                email = state.user?.mail ?: "",
                enableUpdate = state.enableUpdate,
                currentVersion = state.currentVersion,
                releaseVersion = state.release?.lastVersion,
                isUpdating = state.isUpdating,
                percentUpdate = state.percentUpdate,
                isRowGroup = state.isRow,
                orientation = orientation,
                showDropDownGroup = {
                    if (state.isRow) {
                        onEvent(MonitorsEvent.SetIsRow)
                    }
                },
                showRowGroup = {
                    if (!state.isRow) {
                        onEvent(MonitorsEvent.SetIsRow)
                    }
                },
                updateApp = {
                    onEvent(MonitorsEvent.UpdateApp)
                },
                logout = {
                    isShowDialogLogOff.value = true
                },
                closeDrawer = {
                    scope.launch {
                        drawerState.close()
                    }
                }
            )
        }
    ) {
        UiBaseScaffold(
            message = state.message,
            topBarContent = {
                Column(
                    modifier = scaffoldModifier
                        .fillMaxWidth(),
                ) {
                    Row(
                        modifier = modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        UiIconButton(
                            icon = ImageVector.vectorResource(id = R.drawable.outline_menu_24),
                            onClick = {
                                scope.launch { drawerState.open() }
                            }
                        )
                        val searchModifier = if (orientation == Configuration.ORIENTATION_LANDSCAPE)
                            modifier.fillMaxWidth(0.6f)
                        else modifier
                            .weight(1f)
                        if (isShowSearch.value) {
                            UiTextField(
                                modifier = searchModifier
                                    .focusRequester(focusRequester),
                                content = state.query,
                                label = stringResource(id = R.string.search),
                                onClickContent = {
                                    onEvent(MonitorsEvent.OnSearch(it))
                                })
                        } else {
                            val localDensity = LocalDensity.current
                            var boxWidthDp by remember {
                                mutableStateOf(0.dp)
                            }
                            var menuWidthDp by remember {
                                mutableStateOf(0.dp)
                            }
                            if (state.isRow || state.monitors.size < 2)
                                Spacer(modifier = modifier.weight(1f))
                            else Box(
                                modifier = modifier
                                    .weight(1f)
                                    .onGloballyPositioned { coordinates ->
                                        boxWidthDp =
                                            with(localDensity) { coordinates.size.width.toDp() }
                                    },
                            ) {
                                Text(
                                    modifier = modifier
                                        .align(alignment = Alignment.Center)
                                        .clickable(
                                            onClick = {
                                                isVisibleDropDownMenu = !isVisibleDropDownMenu
                                            }
                                        ),
                                    text = state.lastGroupName.ifEmpty { stringResource(R.string.choose_group) },
                                    style = Typography.bodyLarge,
                                    textAlign = TextAlign.Center,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                val dropModifier =
                                    if (orientation == Configuration.ORIENTATION_LANDSCAPE) Modifier.fillMaxHeight(
                                        0.7f
                                    ) else modifier
                                DropdownMenu(
                                    modifier = dropModifier
                                        .onGloballyPositioned { coordinates ->
                                        menuWidthDp =
                                            with(localDensity) { coordinates.size.width.toDp() }
                                    },
                                    offset = if (orientation == Configuration.ORIENTATION_LANDSCAPE) DpOffset(
                                        (boxWidthDp + menuWidthDp) / 2,
                                        0.dp
                                    ) else DpOffset(
                                        (boxWidthDp - menuWidthDp) / 2,
                                        0.dp
                                    ),
                                    expanded = isVisibleDropDownMenu,
                                    onDismissRequest = {
                                        isVisibleDropDownMenu = false
                                    },
                                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(
                                        alpha = 0.5f
                                    ),
                                ) {
                                    state.monitors.keys.toList().sortedBy { it }.forEach { group ->
                                        val index = state.monitors.keys.toList().indexOf(group)
                                        DropdownMenuItem(
                                            modifier = modifier.sizeIn(
                                                maxHeight = 25.dp
                                            ),
                                            text = {
                                                Text(
                                                    modifier = modifier,
                                                    text = if (group == CLOSE_ALL) stringResource(R.string.choose_group) else group,
                                                    style = Typography.bodyLarge,
                                                    textAlign = TextAlign.Center,
                                                    color = if (group == state.lastGroupName) orange else MaterialTheme.colorScheme.onSecondaryContainer
                                                )
                                            },
                                            onClick = {
                                                onEvent(MonitorsEvent.SelectGroup(state.monitors.keys.toList()[pagerState.currentPage]))
                                                scope.launch {
                                                    pagerState.scrollToPage(index)
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        }
                        UiIconButton(
                            icon = if (isShowSearch.value) ImageVector.vectorResource(id = R.drawable.baseline_search_off_24) else ImageVector.vectorResource(
                                id = R.drawable.baseline_search_24
                            ),
                            onClick = {
                                isShowSearch.value = !isShowSearch.value
                                onEvent(MonitorsEvent.OnSearch(""))
                            }
                        )
                        if (state.monitors.size > 1) {
                            UiIconButton(
                                icon = ImageVector.vectorResource(
                                    id = R.drawable.outline_tab_close_24
                                ),
                                onClick = {
                                    onEvent(MonitorsEvent.CloseAllGroups)
                                }
                            )
                        }
                    }
                    Spacer(modifier = modifier.height(10.dp))
                    if (state.monitors.size > 1) {
                        if (state.isRow && !isShowSearch.value) {
                            GroupsTabTow(
                                groups = state.monitors.keys.toList(),
                                nameLastGroup = state.lastGroupName,
                                cellWidthDp = cellWidthDp,
                                scope = scope,
                                pagerState = pagerState,
                                onClickItem = {
                                    onEvent(MonitorsEvent.SelectGroup(state.monitors.keys.toList()[pagerState.currentPage]))
                                }
                            )
                        }
                    }
                }
            },
            content = { paddings ->
                PullToRefreshBox(
                    modifier = modifier
                        .padding(paddings),
                    isRefreshing = state.isLoading,
                    onRefresh = { onEvent(MonitorsEvent.Refresh) },
                    indicator = {
                        if (state.isLoading) {
                            Column(
                                modifier = modifier
                                    .fillMaxSize(),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                CircularProgressIndicator()
                                Spacer(modifier = modifier.height(10.dp))
                                Text(
                                    modifier = modifier
                                        .fillMaxWidth(),
                                    text = stringResource(R.string.loading),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    style = Typography.bodyLarge,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                ) {
                    Log.d("TEST SCROLL PAGER", "lastGroupName ${state.lastGroupName}")
                    if (state.lastGroupName.isBlank()) {
                        Box(
                            modifier = modifier
                                .fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                modifier = modifier
                                    .fillMaxWidth(),
                                text = stringResource(R.string.choose_group_for_see),
                                color = MaterialTheme.colorScheme.onSurface,
                                style = Typography.bodyLarge,
                                textAlign = TextAlign.Center,
                            )
                        }
                    } else {
                        if (state.monitors.isNotEmpty()) {
                            if (!isShowSearch.value || state.query.isBlank()) {
                                HorizontalPager(
                                    modifier = modifier
                                        .padding(top = 5.dp)
                                        .fillMaxSize(),
                                    state = pagerState,
                                    verticalAlignment = Alignment.Top
                                )
                                { page ->
                                    val currentMonitors = state.monitors.values.toList()[page]
                                    val cellsCount = calculateCountCellsByOrientationAndSize(
                                        orientation = orientation,
                                        size = currentMonitors.size
                                    )
                                    LazyVerticalGrid(
                                        modifier = Modifier
                                            .fillMaxWidth(),
                                        columns = GridCells.Fixed(cellsCount),
                                        verticalArrangement = Arrangement.spacedBy(2.dp),
                                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                                    ) {
                                        items(
                                            items = currentMonitors,
                                        ) { monitor ->
                                            ItemMonitor(
                                                modifier = modifier,
                                                monitor = monitor,
                                                cellsCount = cellsCount,
                                                orientation = orientation,
                                                authToken = state.user?.authToken ?: "",
                                                onClick = {
                                                    if (!isVisibleDropDownMenu) {
                                                        onGoToCamera(
                                                            monitor.mid,
                                                            monitor.host,
                                                            monitor.path,
                                                            monitor.port,
                                                            monitor.name
                                                        )
                                                    }
                                                }
                                            )
                                        }
                                    }
                                }
                            } else {
                                val currentMonitors = state.monitors.values.flatMap { it }
                                val cellsCount = calculateCountCellsByOrientationAndSize(
                                    orientation = orientation,
                                    size = currentMonitors.size
                                )
                                LazyVerticalGrid(
                                    modifier = Modifier
                                        .fillMaxWidth(),
                                    columns = GridCells.Fixed(cellsCount),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    items(
                                        items = currentMonitors,
                                    ) { monitor ->
                                        ItemMonitor(
                                            modifier = modifier,
                                            monitor = monitor,
                                            cellsCount = cellsCount,
                                            orientation = orientation,
                                            authToken = state.user?.authToken ?: "",
                                            onClick = {
                                                if (!isVisibleDropDownMenu) {
                                                    onGoToCamera(
                                                        monitor.mid,
                                                        monitor.host,
                                                        monitor.path,
                                                        monitor.port,
                                                        monitor.name
                                                    )
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        )
    }
}

@Preview(showSystemUi = true)
@Composable
private fun MonitorsScreenView1() {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    ImpulsCameraTheme {
        MonitorsScreen(
            state = MonitorsState(
                lastGroupName = ""
            ),
            onEvent = {},
            onGoToLogin = {},
            onGoToCamera = { _, _, _, _, _ -> },
            screenWidth = 1024.dp,
            orientation = 1,
            drawerState = drawerState
        )
    }
}

@Preview(showSystemUi = true)
@Composable
private fun MonitorsScreenView2() {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val monitorsYusva = (1..10).map {
        Monitor(
            code = "$it",
            ext = "mp4",
            fps = 1,
            height = 480,
            host = "10.200.5.${it}",
            ke = "kvadroks",
            mid = "yusva$it",
            mode = "record",
            name = "Юсьва $it",
            path = "",
            port = 554,
            status = MonitorStatus.RECORD,
            streams = emptyList(),
            tags = "Юсьва",
            type = "h264",
            width = 640
        )
    }
    ImpulsCameraTheme {
        MonitorsScreen(
            state = MonitorsState(
                baseMonitors = mapOf(
                    //CLOSE_ALL to emptyList(),
                    "Юсьва" to monitorsYusva
                ),
                lastGroupName = "Юсьва"
            ),
            onEvent = {},
            onGoToLogin = {},
            onGoToCamera = { _, _, _, _, _ -> },
            screenWidth = 1024.dp,
            orientation = 1,
            drawerState = drawerState
        )
    }
}

@Preview(showSystemUi = true)
@Composable
private fun MonitorsScreenView3() {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val monitorsYusva = (1..10).map {
        Monitor(
            code = "$it",
            ext = "mp4",
            fps = 1,
            height = 480,
            host = "10.200.5.${it}",
            ke = "kvadroks",
            mid = "yusva$it",
            mode = "record",
            name = "Юсьва $it",
            path = "",
            port = 554,
            status =  MonitorStatus.RECORD,
            streams = emptyList(),
            tags = "Юсьва",
            type = "h264",
            width = 640
        )
    }

    val monitorsKudymkar = (1..10).map {
        Monitor(
            code = "$it",
            ext = "mp4",
            fps = 1,
            height = 480,
            host = "10.200.5.${it}",
            ke = "kvadroks",
            mid = "kudymkar$it",
            mode = "record",
            name = "Кудымкар $it",
            path = "",
            port = 554,
            status =  MonitorStatus.RECORD,
            streams = emptyList(),
            tags = "Кудымкар",
            type = "h264",
            width = 640
        )
    }
    ImpulsCameraTheme {
        MonitorsScreen(
            state = MonitorsState(
                baseMonitors = mapOf(
                    "Юсьва" to monitorsYusva,
                    "Кудымкар" to monitorsKudymkar
                ),
                lastGroupName = "Кудымкар"
            ),
            onEvent = {},
            onGoToLogin = {},
            onGoToCamera = { _, _, _, _, _ -> },
            screenWidth = 400.dp,
            orientation = 1,
            drawerState = drawerState
        )
    }
}


@Preview(showSystemUi = true)
@Composable
private fun MonitorsScreenView4() {
    val drawerState = rememberDrawerState(DrawerValue.Open)
    ImpulsCameraTheme {
        MonitorsScreen(
            state = MonitorsState(),
            onEvent = {},
            onGoToLogin = {},
            onGoToCamera = { _, _, _, _, _ -> },
            screenWidth = 1024.dp,
            orientation = 1,
            drawerState = drawerState
        )
    }
}

@Preview(showSystemUi = true)
@Composable
private fun MonitorsScreenView5() {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val monitorsYusva = (1..10).map {
        Monitor(
            code = "$it",
            ext = "mp4",
            fps = 1,
            height = 480,
            host = "10.200.5.${it}",
            ke = "kvadroks",
            mid = "yusva$it",
            mode = "record",
            name = "Юсьва $it",
            path = "",
            port = 554,
            status =  MonitorStatus.RECORD,
            streams = emptyList(),
            tags = "Юсьва",
            type = "h264",
            width = 640
        )
    }
    val monitorsKudymkar = (1..10).map {
        Monitor(
            code = "$it",
            ext = "mp4",
            fps = 1,
            height = 480,
            host = "10.200.5.${it}",
            ke = "kvadroks",
            mid = "kudymkar$it",
            mode = "record",
            name = "Кудымкар $it",
            path = "",
            port = 554,
            status =  MonitorStatus.RECORD,
            streams = emptyList(),
            tags = "Кудымкар",
            type = "h264",
            width = 640
        )
    }
    ImpulsCameraTheme {
        MonitorsScreen(
            state = MonitorsState(
                baseMonitors = mapOf(
                    //CLOSE_ALL to emptyList(),
                    "Юсьва" to monitorsYusva,
                    "Кудымкар" to monitorsKudymkar
                ),
                lastGroupName = "Юсьва",
                isRow = false
            ),
            onEvent = {},
            onGoToLogin = {},
            onGoToCamera = { _, _, _, _, _ -> },
            screenWidth = 1024.dp,
            orientation = 1,
            drawerState = drawerState
        )
    }
}

@Preview(
    showSystemUi = true,
    device = "spec:width=1920dp,height=1024dp,dpi=420,isRound=false,chinSize=0dp,orientation=landscape"
)
@Composable
private fun MonitorsScreenLandscapeView() {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val monitorsYusva = (1..10).map {
        Monitor(
            code = "$it",
            ext = "mp4",
            fps = 1,
            height = 480,
            host = "10.200.5.${it}",
            ke = "kvadroks",
            mid = "yusva$it",
            mode = "record",
            name = "Юсьва $it",
            path = "",
            port = 554,
            status =  MonitorStatus.RECORD,
            streams = emptyList(),
            tags = "Юсьва",
            type = "h264",
            width = 640
        )
    }
    ImpulsCameraTheme {
        MonitorsScreen(
            state = MonitorsState(
                baseMonitors = mapOf(
                    "Юсьва" to monitorsYusva,
                ),
                lastGroupName = "Юсьва",
            ),
            onEvent = {},
            onGoToLogin = {},
            onGoToCamera = { _, _, _, _, _ -> },
            screenWidth = 1024.dp,
            orientation = 2,
            drawerState = drawerState
        )
    }
}

